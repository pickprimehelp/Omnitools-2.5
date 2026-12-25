package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.opengl.GLUtils
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.view.Surface
import androidx.core.content.FileProvider
import com.example.model.ExportSettings
import com.example.model.ExportState
import com.example.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.coroutines.coroutineContext

/**
 * Real H.264 + AAC MP4 export engine powered by EGL14, OpenGL ES 2.0, MediaCodec, and MediaMuxer.
 * Saves exported videos cleanly to MediaStore (zero broad storage permissions needed on Android 10+).
 */
object VideoExportEngine {

    suspend fun exportProject(
        context: Context,
        project: VideoProject,
        settings: ExportSettings,
        onProgress: (Float, String, Int, Int) -> Unit // progress, stage, etaSeconds, elapsedSeconds
    ): ExportState = withContext(Dispatchers.IO) {
        val totalDurationMs = project.totalDurationMs.coerceAtLeast(1000L)
        if (project.mainClips.isEmpty()) {
            return@withContext ExportState.Error("Add at least one video or photo clip before exporting.")
        }

        val (width, height) = project.aspectRatio.exportDimensions(settings.resolution)
        val fps = settings.fps.coerceIn(24, 60)
        val bitrate = (settings.resolution.bitrateMbps * 1_000_000f * settings.quality.multiplier).toInt()
        val showWatermark = !settings.removeWatermark

        val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeTitle = project.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(24).ifBlank { "YT_Video_Editor" }
        val fileName = "${safeTitle}_${project.aspectRatio.widthRatio}x${project.aspectRatio.heightRatio}_${System.currentTimeMillis()}.mp4"
        val videoOnlyFile = File(exportsDir, "video_tmp_${System.currentTimeMillis()}.mp4")
        val audioFile = File(exportsDir, "audio_tmp_${System.currentTimeMillis()}.m4a")
        val finalTempFile = File(exportsDir, fileName)

        var compositor: FrameCompositor? = null
        var frameBmp: Bitmap? = null
        var encoder: MediaCodec? = null
        var inputSurface: Surface? = null
        var eglHelper: EglBitmapBlitter? = null
        var muxer: MediaMuxer? = null

        val exportStartWallMs = System.currentTimeMillis()
        try {
            onProgress(0.02f, "Preparing ${width}x${height} fast encoder...", -1, 0)
            coroutineContext.ensureActive()

            // 1. Mix audio tracks first so final muxing stays single-pass
            onProgress(0.06f, "Mixing audio & voiceover tracks...", -1, ((System.currentTimeMillis() - exportStartWallMs) / 1000L).toInt())
            val hasMixedAudio = AudioMixerEngine.renderMixedAudioM4a(context, project, totalDurationMs, audioFile)
            coroutineContext.ensureActive()

            // 2. Configure H.264 encoder using universally supported COLOR_FormatSurface
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, width, height).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }
            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            inputSurface = encoder.createInputSurface()
            encoder.start()

            eglHelper = EglBitmapBlitter(inputSurface, width, height)
            muxer = MediaMuxer(videoOnlyFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            compositor = FrameCompositor(context, isExport = true)
            frameBmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(frameBmp)

            val totalFrames = ((totalDurationMs * fps) / 1000L).toInt().coerceAtLeast(1)
            val info = MediaCodec.BufferInfo()
            var videoTrackIdx = -1
            var muxerStarted = false

            fun drainEncoder(endOfStream: Boolean) {
                if (endOfStream) encoder?.signalEndOfInputStream()
                while (true) {
                    val enc = encoder ?: break
                    val idx = enc.dequeueOutputBuffer(info, if (endOfStream) 15_000L else 0L)
                    when {
                        idx == MediaCodec.INFO_TRY_AGAIN_LATER -> if (!endOfStream) break
                        idx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            videoTrackIdx = muxer!!.addTrack(enc.outputFormat)
                            muxer!!.start()
                            muxerStarted = true
                        }
                        idx >= 0 -> {
                            val encoded = enc.getOutputBuffer(idx)
                            if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                                info.size = 0
                            }
                            if (encoded != null && info.size > 0 && muxerStarted) {
                                encoded.position(info.offset)
                                encoded.limit(info.offset + info.size)
                                muxer!!.writeSampleData(videoTrackIdx, encoded, info)
                            }
                            enc.releaseOutputBuffer(idx, false)
                            if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) break
                        }
                    }
                }
            }

            // 3. Render & encode frame by frame (sequential decoder + cached layers)
            val renderStartMs = System.currentTimeMillis()
            for (frameIndex in 0 until totalFrames) {
                coroutineContext.ensureActive()
                val timeMs = (frameIndex * 1000L) / fps
                val ptsNs = (frameIndex * 1_000_000_000L) / fps

                compositor.renderFrame(
                    canvas = canvas,
                    width = width,
                    height = height,
                    project = project,
                    timeMs = timeMs,
                    showWatermark = showWatermark,
                    backingBitmap = frameBmp
                )
                eglHelper.drawBitmap(frameBmp, ptsNs)
                drainEncoder(false)

                if (frameIndex % 4 == 0 || frameIndex == totalFrames - 1) {
                    val now = System.currentTimeMillis()
                    val elapsedSec = ((now - exportStartWallMs) / 1000L).toInt()
                    val doneFrames = frameIndex + 1
                    val renderElapsedMs = (now - renderStartMs).coerceAtLeast(1L)
                    val etaSec = if (doneFrames >= 4) {
                        val msPerFrame = renderElapsedMs.toFloat() / doneFrames.toFloat()
                        ((totalFrames - doneFrames) * msPerFrame / 1000f).toInt().coerceAtLeast(1)
                    } else -1
                    val pct = 0.12f + (frameIndex.toFloat() / totalFrames.toFloat()) * 0.78f
                    val etaLabel = if (etaSec > 0) " • ~${etaSec}s left" else ""
                    onProgress(pct, "Rendering $doneFrames / $totalFrames$etaLabel", etaSec, elapsedSec)
                }
            }

            drainEncoder(true)
            runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
            muxer = null

            // 4. Mux video + mixed AAC audio into final MP4
            val elapsedMux = ((System.currentTimeMillis() - exportStartWallMs) / 1000L).toInt()
            onProgress(0.92f, "Finalizing MP4 container...", 2, elapsedMux)
            if (hasMixedAudio && audioFile.exists() && audioFile.length() > 100L) {
                muxVideoAndAudio(videoOnlyFile, audioFile, finalTempFile)
            } else {
                videoOnlyFile.copyTo(finalTempFile, overwrite = true)
            }

            // 5. Save cleanly to Gallery via MediaStore (Android 10+) or FileProvider (API 24-28)
            val elapsedSave = ((System.currentTimeMillis() - exportStartWallMs) / 1000L).toInt()
            onProgress(0.97f, "Saving video to Gallery...", 1, elapsedSave)
            val outputUri = saveToGalleryOrCache(context, finalTempFile, fileName)
            val sizeBytes = finalTempFile.length()

            videoOnlyFile.delete()
            audioFile.delete()

            onProgress(1f, "Done!", 0, ((System.currentTimeMillis() - exportStartWallMs) / 1000L).toInt())
            ExportState.Success(
                outputUriString = outputUri.toString(),
                fileName = fileName,
                sizeBytes = sizeBytes,
                durationMs = totalDurationMs,
                watermarkRemoved = settings.removeWatermark
            )
        } catch (ce: kotlinx.coroutines.CancellationException) {
            videoOnlyFile.delete()
            audioFile.delete()
            finalTempFile.delete()
            throw ce
        } catch (t: Throwable) {
            videoOnlyFile.delete()
            audioFile.delete()
            finalTempFile.delete()
            ExportState.Error("Export failed: ${t.message ?: "Unknown encoder error"}")
        } finally {
            compositor?.release()
            frameBmp?.recycle()
            runCatching { eglHelper?.release() }
            runCatching { inputSurface?.release() }
            runCatching { encoder?.stop() }
            runCatching { encoder?.release() }
            runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
        }
    }

    private fun muxVideoAndAudio(videoFile: File, audioFile: File, outFile: File) {
        val vExt = MediaExtractor()
        val aExt = MediaExtractor()
        val muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        try {
            vExt.setDataSource(videoFile.absolutePath)
            aExt.setDataSource(audioFile.absolutePath)

            val vSrcIdx = (0 until vExt.trackCount).firstOrNull {
                vExt.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/") == true
            } ?: return
            val aSrcIdx = (0 until aExt.trackCount).firstOrNull {
                aExt.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("audio/") == true
            }

            vExt.selectTrack(vSrcIdx)
            val vOutIdx = muxer.addTrack(vExt.getTrackFormat(vSrcIdx))
            val aOutIdx = if (aSrcIdx != null) {
                aExt.selectTrack(aSrcIdx)
                muxer.addTrack(aExt.getTrackFormat(aSrcIdx))
            } else -1

            muxer.start()
            val buf = ByteBuffer.allocate(512 * 1024)
            val info = MediaCodec.BufferInfo()

            // Copy video samples
            while (true) {
                info.size = vExt.readSampleData(buf, 0)
                if (info.size < 0) break
                info.offset = 0
                info.presentationTimeUs = vExt.sampleTime
                info.flags = vExt.sampleFlags
                muxer.writeSampleData(vOutIdx, buf, info)
                vExt.advance()
            }

            // Copy audio samples
            if (aOutIdx >= 0) {
                while (true) {
                    info.size = aExt.readSampleData(buf, 0)
                    if (info.size < 0) break
                    info.offset = 0
                    info.presentationTimeUs = aExt.sampleTime
                    info.flags = aExt.sampleFlags
                    muxer.writeSampleData(aOutIdx, buf, info)
                    aExt.advance()
                }
            }
        } finally {
            runCatching { vExt.release() }
            runCatching { aExt.release() }
            runCatching { muxer.stop() }
            runCatching { muxer.release() }
        }
    }

    private fun saveToGalleryOrCache(context: Context, tempFile: File, fileName: String): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/YTVideoEditor")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        tempFile.inputStream().use { input -> input.copyTo(out) }
                    }
                    values.clear()
                    values.put(MediaStore.Video.Media.IS_PENDING, 0)
                    resolver.update(uri, values, null, null)
                    return uri
                } catch (_: Throwable) {
                    resolver.delete(uri, null, null)
                }
            }
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
    }

    /**
     * Minimal EGL14 + GLES20 quad blitter that uploads RGBA Bitmaps cleanly to MediaCodec's InputSurface.
     */
    internal class EglBitmapBlitter(surface: Surface, private val width: Int, private val height: Int) {
        private var eglDisplay: EGLDisplay = EGL14.EGL_NO_DISPLAY
        private var eglContext: EGLContext = EGL14.EGL_NO_CONTEXT
        private var eglSurface: EGLSurface = EGL14.EGL_NO_SURFACE
        private var programId = 0
        private var textureId = 0
        private var posLoc = -1
        private var texLoc = -1
        private var textureInitialized = false
        private var texWidth = 0
        private var texHeight = 0
        private val vertexBuffer: FloatBuffer
        private val texBuffer: FloatBuffer

        init {
            val vertices = floatArrayOf(-1f, -1f, 1f, -1f, -1f, 1f, 1f, 1f)
            // Flip V so Android Bitmap top-left aligns upright in GL
            val texCoords = floatArrayOf(0f, 1f, 1f, 1f, 0f, 0f, 1f, 0f)
            vertexBuffer = ByteBuffer.allocateDirect(vertices.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(vertices); position(0)
            }
            texBuffer = ByteBuffer.allocateDirect(texCoords.size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer().apply {
                put(texCoords); position(0)
            }

            eglDisplay = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
            val version = IntArray(2)
            EGL14.eglInitialize(eglDisplay, version, 0, version, 1)

            val attribList = intArrayOf(
                EGL14.EGL_RED_SIZE, 8,
                EGL14.EGL_GREEN_SIZE, 8,
                EGL14.EGL_BLUE_SIZE, 8,
                EGL14.EGL_ALPHA_SIZE, 8,
                EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                0x3142, 1, // EGL_RECORDABLE_ANDROID
                EGL14.EGL_NONE
            )
            val configs = arrayOfNulls<EGLConfig>(1)
            val numConfigs = IntArray(1)
            EGL14.eglChooseConfig(eglDisplay, attribList, 0, configs, 0, 1, numConfigs, 0)

            val ctxAttribs = intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION, 2, EGL14.EGL_NONE)
            eglContext = EGL14.eglCreateContext(eglDisplay, configs[0], EGL14.EGL_NO_CONTEXT, ctxAttribs, 0)

            val surfAttribs = intArrayOf(EGL14.EGL_NONE)
            eglSurface = EGL14.eglCreateWindowSurface(eglDisplay, configs[0], surface, surfAttribs, 0)
            EGL14.eglMakeCurrent(eglDisplay, eglSurface, eglSurface, eglContext)

            val vs = compileShader(
                GLES20.GL_VERTEX_SHADER,
                "attribute vec4 aPos; attribute vec2 aTex; varying vec2 vTex; void main(){ gl_Position=aPos; vTex=aTex; }"
            )
            val fs = compileShader(
                GLES20.GL_FRAGMENT_SHADER,
                "precision mediump float; varying vec2 vTex; uniform sampler2D uTex; void main(){ gl_FragColor=texture2D(uTex, vTex); }"
            )
            programId = GLES20.glCreateProgram().also {
                GLES20.glAttachShader(it, vs)
                GLES20.glAttachShader(it, fs)
                GLES20.glLinkProgram(it)
            }
            posLoc = GLES20.glGetAttribLocation(programId, "aPos")
            texLoc = GLES20.glGetAttribLocation(programId, "aTex")

            val texIds = IntArray(1)
            GLES20.glGenTextures(1, texIds, 0)
            textureId = texIds[0]
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
            GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

            GLES20.glViewport(0, 0, width, height)
            GLES20.glUseProgram(programId)
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
            GLES20.glEnableVertexAttribArray(posLoc)
            GLES20.glVertexAttribPointer(posLoc, 2, GLES20.GL_FLOAT, false, 0, vertexBuffer)
            GLES20.glEnableVertexAttribArray(texLoc)
            GLES20.glVertexAttribPointer(texLoc, 2, GLES20.GL_FLOAT, false, 0, texBuffer)
        }

        private fun compileShader(type: Int, src: String): Int {
            return GLES20.glCreateShader(type).also {
                GLES20.glShaderSource(it, src)
                GLES20.glCompileShader(it)
            }
        }

        fun drawBitmap(bmp: Bitmap, presentationTimeNs: Long) {
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId)
            if (!textureInitialized || texWidth != bmp.width || texHeight != bmp.height) {
                GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bmp, 0)
                texWidth = bmp.width
                texHeight = bmp.height
                textureInitialized = true
            } else {
                // Fast in-place texture upload avoids GPU memory reallocation every frame
                GLUtils.texSubImage2D(GLES20.GL_TEXTURE_2D, 0, 0, 0, bmp)
            }

            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)

            EGLExt.eglPresentationTimeANDROID(eglDisplay, eglSurface, presentationTimeNs)
            EGL14.eglSwapBuffers(eglDisplay, eglSurface)
        }

        fun release() {
            if (textureId != 0) GLES20.glDeleteTextures(1, intArrayOf(textureId), 0)
            if (programId != 0) GLES20.glDeleteProgram(programId)
            if (eglDisplay != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(eglDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT)
                EGL14.eglDestroySurface(eglDisplay, eglSurface)
                EGL14.eglDestroyContext(eglDisplay, eglContext)
                EGL14.eglReleaseThread()
                EGL14.eglTerminate(eglDisplay)
            }
            eglDisplay = EGL14.EGL_NO_DISPLAY
            eglContext = EGL14.EGL_NO_CONTEXT
            eglSurface = EGL14.EGL_NO_SURFACE
        }
    }
}
