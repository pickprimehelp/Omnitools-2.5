package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.RectF
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.view.Surface
import com.example.model.VideoClip
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import kotlin.coroutines.coroutineContext
import kotlin.math.max
import kotlin.math.min

/**
 * Real video reverse engine using SequentialVideoFrameReader -> disk-backed JPEG frame buffer
 * -> reversed H.264 encode via MediaCodec + EglBitmapBlitter + MediaMuxer.
 * Using temp JPEG files avoids OOM errors on budget devices.
 */
object VideoReverseEngine {

    private const val MAX_OUTPUT_DIM = 720
    private const val MAX_FRAMES = 320

    sealed class ReverseResult {
        data class Success(val reversedUriString: String, val durationMs: Long) : ReverseResult()
        data class Error(val message: String) : ReverseResult()
    }

    suspend fun reverseClip(
        context: Context,
        clip: VideoClip,
        onProgress: (progress: Float, stage: String) -> Unit
    ): ReverseResult = withContext(Dispatchers.IO) {
        val sourceUri = clip.originalUriString ?: clip.uriString
        val durationMs = clip.originalDurationMs.coerceAtLeast(300L)

        // Adaptive FPS so even longer clips stay crisp without blowing up disk/time
        val desiredFps = when {
            durationMs <= 10_000L -> 24
            durationMs <= 18_000L -> 18
            else -> 15
        }
        val frameCount = ((durationMs * desiredFps) / 1000L).toInt().coerceIn(2, MAX_FRAMES)
        val actualFps = (frameCount * 1000f / durationMs).toInt().coerceIn(10, 30)

        val tempDir = File(context.cacheDir, "rev_frames_${UUID.randomUUID()}").apply { mkdirs() }
        val outDir = File(context.filesDir, "imported_media").apply { mkdirs() }
        val outFile = File(outDir, "rev_${System.currentTimeMillis()}.mp4")

        var reader: SequentialVideoFrameReader? = null
        var encoder: MediaCodec? = null
        var inputSurface: Surface? = null
        var eglHelper: VideoExportEngine.EglBitmapBlitter? = null
        var muxer: MediaMuxer? = null
        var encodeBmp: Bitmap? = null

        try {
            onProgress(0.03f, "Reading video frames...")
            reader = SequentialVideoFrameReader(context, sourceUri, MAX_OUTPUT_DIM)

            val savedFrames = ArrayList<File>(frameCount)
            var encW = 0
            var encH = 0

            for (i in 0 until frameCount) {
                coroutineContext.ensureActive()
                val tMs = (i.toLong() * durationMs) / frameCount.coerceAtLeast(1)
                val bmp = reader.getFrameAt(tMs) ?: continue
                if (encW == 0 || encH == 0) {
                    val scale = min(1f, MAX_OUTPUT_DIM.toFloat() / max(bmp.width, bmp.height).coerceAtLeast(1))
                    encW = makeEven((bmp.width * scale).toInt().coerceAtLeast(128))
                    encH = makeEven((bmp.height * scale).toInt().coerceAtLeast(128))
                }
                val frameFile = File(tempDir, "f_%04d.jpg".format(i))
                frameFile.outputStream().use { out ->
                    bmp.compress(Bitmap.CompressFormat.JPEG, 86, out)
                }
                savedFrames.add(frameFile)

                if (i % 6 == 0 || i == frameCount - 1) {
                    val pct = 0.04f + (i.toFloat() / frameCount.toFloat()) * 0.44f
                    onProgress(pct, "Extracting frame ${i + 1} / $frameCount")
                }
            }

            reader.release()
            reader = null

            if (savedFrames.size < 2 || encW <= 0 || encH <= 0) {
                outFile.delete()
                return@withContext ReverseResult.Error("Could not decode frames from this video.")
            }

            onProgress(0.50f, "Encoding reversed video...")

            val bitrate = (encW * encH * actualFps * 0.14f).toInt().coerceIn(2_000_000, 8_000_000)
            val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, encW, encH).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
                setInteger(MediaFormat.KEY_FRAME_RATE, actualFps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 1)
            }

            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            inputSurface = encoder.createInputSurface()
            encoder.start()

            eglHelper = VideoExportEngine.EglBitmapBlitter(inputSurface, encW, encH)
            muxer = MediaMuxer(outFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            val info = MediaCodec.BufferInfo()
            var videoTrackIdx = -1
            var muxerStarted = false

            fun drain(endOfStream: Boolean) {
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
                            if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) info.size = 0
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

            encodeBmp = Bitmap.createBitmap(encW, encH, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(encodeBmp)
            val dstRect = RectF(0f, 0f, encW.toFloat(), encH.toFloat())
            val totalOut = savedFrames.size

            for (outIdx in 0 until totalOut) {
                coroutineContext.ensureActive()
                val srcFile = savedFrames[totalOut - 1 - outIdx]
                val decoded = BitmapFactory.decodeFile(srcFile.absolutePath)
                if (decoded != null) {
                    canvas.drawColor(Color.BLACK)
                    canvas.drawBitmap(decoded, null, dstRect, null)
                    decoded.recycle()
                    val ptsNs = (outIdx.toLong() * 1_000_000_000L) / actualFps
                    eglHelper.drawBitmap(encodeBmp, ptsNs)
                    drain(false)
                }

                if (outIdx % 6 == 0 || outIdx == totalOut - 1) {
                    val pct = 0.50f + (outIdx.toFloat() / totalOut.toFloat()) * 0.46f
                    onProgress(pct, "Reversing frame ${outIdx + 1} / $totalOut")
                }
            }

            drain(true)
            runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
            muxer = null

            onProgress(1f, "Reversed!")
            val finalDurMs = ((totalOut * 1000L) / actualFps).coerceAtLeast(300L)
            ReverseResult.Success(Uri.fromFile(outFile).toString(), finalDurMs)
        } catch (ce: kotlinx.coroutines.CancellationException) {
            outFile.delete()
            throw ce
        } catch (t: Throwable) {
            outFile.delete()
            ReverseResult.Error(t.message ?: "Failed to reverse video.")
        } finally {
            runCatching { reader?.release() }
            encodeBmp?.recycle()
            runCatching { eglHelper?.release() }
            runCatching { inputSurface?.release() }
            runCatching { encoder?.stop() }
            runCatching { encoder?.release() }
            runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
            runCatching { tempDir.deleteRecursively() }
        }
    }

    private fun makeEven(v: Int): Int = if (v % 2 == 0) v else v + 1
}
