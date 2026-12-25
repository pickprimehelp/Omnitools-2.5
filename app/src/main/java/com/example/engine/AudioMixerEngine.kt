package com.example.engine

import android.content.Context
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMuxer
import android.net.Uri
import android.util.Log
import com.example.model.MediaKind
import com.example.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.min

/**
 * Decodes active audio streams (main video audio, overlay video audio, background music, voiceovers),
 * mixes them in 16-bit PCM with volume, fade-in/out, and soft limiter, and encodes to an AAC .m4a file
 * ready for muxing into the final MP4.
 */
object AudioMixerEngine {
    private const val TAG = "AudioMixerEngine"
    private const val SAMPLE_RATE = 44100
    private const val CHANNELS = 2
    private const val AAC_BITRATE = 128_000

    private data class AudioSegment(
        val uriString: String,
        val startMs: Long,
        val durationMs: Long,
        val sourceStartMs: Long,
        val volume: Float,
        val fadeInMs: Long,
        val fadeOutMs: Long
    )

    suspend fun renderMixedAudioM4a(
        context: Context,
        project: VideoProject,
        totalDurationMs: Long,
        outputFile: File
    ): Boolean = withContext(Dispatchers.IO) {
        val segments = collectSegments(project)
        if (segments.isEmpty() || totalDurationMs <= 0L) return@withContext false

        // Only allocate up to the actual end of active audio segments (capped at 4 min)
        val activeEndMs = segments.maxOfOrNull { it.startMs + it.durationMs }?.coerceAtMost(totalDurationMs) ?: 0L
        if (activeEndMs <= 100L) return@withContext false
        val totalFrames = ((activeEndMs.coerceAtMost(240_000L) * SAMPLE_RATE) / 1000L).toInt()
        val totalSamples = totalFrames * CHANNELS
        if (totalSamples <= 0) return@withContext false

        val mixBuffer = FloatArray(totalSamples)
        var anyAudioDecoded = false

        for (seg in segments) {
            if (seg.volume <= 0.01f || seg.durationMs <= 100L) continue
            val decoded = decodeSegmentIntoMix(context, seg, mixBuffer, totalFrames)
            if (decoded) anyAudioDecoded = true
        }

        if (!anyAudioDecoded) return@withContext false

        // Convert float mix buffer with soft limiting to 16-bit PCM
        val pcmBytes = ByteArray(totalSamples * 2)
        val shortBuf = ByteBuffer.wrap(pcmBytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
        for (i in 0 until totalSamples) {
            val v = mixBuffer[i]
            val limited = when {
                v > 1f -> 1f - 1f / (1f + (v - 1f)) * 0.1f
                v < -1f -> -1f + 1f / (1f + (-v - 1f)) * 0.1f
                else -> v
            }.coerceIn(-1f, 1f)
            shortBuf.put((limited * 32767f).toInt().toShort())
        }

        encodePcmToM4a(pcmBytes, outputFile)
    }

    private fun collectSegments(project: VideoProject): List<AudioSegment> {
        val list = mutableListOf<AudioSegment>()
        var cursor = 0L
        for (clip in project.mainClips) {
            if (clip.kind == MediaKind.VIDEO && !clip.isMuted && clip.volume > 0.01f) {
                list += AudioSegment(
                    uriString = clip.uriString,
                    startMs = cursor,
                    durationMs = clip.outputDurationMs,
                    sourceStartMs = clip.trimStartMs,
                    volume = clip.volume,
                    fadeInMs = 40L,
                    fadeOutMs = 40L
                )
            }
            cursor += clip.outputDurationMs
        }
        for (overlay in project.overlays) {
            if (overlay.kind == MediaKind.VIDEO && !overlay.isMuted && overlay.volume > 0.01f) {
                list += AudioSegment(
                    uriString = overlay.uriString,
                    startMs = overlay.startMs,
                    durationMs = overlay.durationMs,
                    sourceStartMs = overlay.sourceTrimStartMs,
                    volume = overlay.volume,
                    fadeInMs = 60L,
                    fadeOutMs = 60L
                )
            }
        }
        for (track in project.audioTracks) {
            if (!track.isMuted && track.volume > 0.01f) {
                list += AudioSegment(
                    uriString = track.uriString,
                    startMs = track.startMs,
                    durationMs = track.durationMs,
                    sourceStartMs = track.sourceStartMs,
                    volume = track.volume,
                    fadeInMs = track.fadeInMs,
                    fadeOutMs = track.fadeOutMs
                )
            }
        }
        return list
    }

    private fun decodeSegmentIntoMix(
        context: Context,
        seg: AudioSegment,
        mixBuffer: FloatArray,
        totalFrames: Int
    ): Boolean {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return try {
            MediaInspector.setExtractorSourceSafe(context, extractor, Uri.parse(seg.uriString))
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return false

            extractor.selectTrack(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return false
            val srcRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE).coerceAtLeast(8000)
            val srcCh = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)
            val targetStartFrame = ((seg.startMs * SAMPLE_RATE) / 1000L).toInt().coerceAtLeast(0)
            val targetMaxFrames = ((seg.durationMs * SAMPLE_RATE) / 1000L).toInt()
            val fadeInFrames = ((seg.fadeInMs * SAMPLE_RATE) / 1000L).toInt().coerceAtLeast(0)
            val fadeOutFrames = ((seg.fadeOutMs * SAMPLE_RATE) / 1000L).toInt().coerceAtLeast(0)

            if (seg.sourceStartMs > 0L) {
                extractor.seekTo(seg.sourceStartMs * 1000L, MediaExtractor.SEEK_TO_CLOSEST_SYNC)
            }

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val info = MediaCodec.BufferInfo()
            var sawInputEOS = false
            var sawOutputEOS = false
            var outFramesWritten = 0
            var srcFrameCursor = 0.0
            val resampleRatio = srcRate.toDouble() / SAMPLE_RATE.toDouble()
            val timeoutUs = 10_000L
            var decodedAny = false

            var pcmScratch = ShortArray(4096)
            val isSameRate = srcRate == SAMPLE_RATE
            val invScale = 1f / 32768f

            while (!sawOutputEOS && outFramesWritten < targetMaxFrames && (targetStartFrame + outFramesWritten) < totalFrames) {
                if (!sawInputEOS) {
                    val inIdx = codec.dequeueInputBuffer(timeoutUs)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx) ?: continue
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            sawInputEOS = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, timeoutUs)
                if (outIdx >= 0) {
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        sawOutputEOS = true
                    }
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        val srcShorts = shortBuf.remaining()
                        val srcFrames = srcShorts / srcCh
                        if (srcFrames > 0) {
                            decodedAny = true
                            if (pcmScratch.size < srcShorts) pcmScratch = ShortArray(srcShorts)
                            shortBuf.get(pcmScratch, 0, srcShorts)

                            if (isSameRate) {
                                val framesToCopy = min(
                                    srcFrames,
                                    min(targetMaxFrames - outFramesWritten, totalFrames - (targetStartFrame + outFramesWritten))
                                )
                                for (fi in 0 until framesToCopy) {
                                    val left = pcmScratch[fi * srcCh] * invScale
                                    val right = if (srcCh >= 2) pcmScratch[fi * srcCh + 1] * invScale else left
                                    val env = when {
                                        fadeInFrames > 0 && outFramesWritten < fadeInFrames ->
                                            outFramesWritten.toFloat() / fadeInFrames
                                        fadeOutFrames > 0 && outFramesWritten > targetMaxFrames - fadeOutFrames ->
                                            ((targetMaxFrames - outFramesWritten).toFloat() / fadeOutFrames).coerceIn(0f, 1f)
                                        else -> 1f
                                    }
                                    val g = seg.volume * env
                                    val dstIdx = (targetStartFrame + outFramesWritten) * CHANNELS
                                    mixBuffer[dstIdx] += left * g
                                    mixBuffer[dstIdx + 1] += right * g
                                    outFramesWritten++
                                }
                            } else {
                                var pos = srcFrameCursor
                                while (pos < srcFrames && outFramesWritten < targetMaxFrames && (targetStartFrame + outFramesWritten) < totalFrames) {
                                    val fi = pos.toInt().coerceIn(0, srcFrames - 1)
                                    val left = pcmScratch[fi * srcCh] * invScale
                                    val right = if (srcCh >= 2) pcmScratch[fi * srcCh + 1] * invScale else left

                                    val env = when {
                                        fadeInFrames > 0 && outFramesWritten < fadeInFrames ->
                                            outFramesWritten.toFloat() / fadeInFrames
                                        fadeOutFrames > 0 && outFramesWritten > targetMaxFrames - fadeOutFrames ->
                                            ((targetMaxFrames - outFramesWritten).toFloat() / fadeOutFrames).coerceIn(0f, 1f)
                                        else -> 1f
                                    }
                                    val g = seg.volume * env
                                    val dstIdx = (targetStartFrame + outFramesWritten) * CHANNELS
                                    mixBuffer[dstIdx] += left * g
                                    mixBuffer[dstIdx + 1] += right * g

                                    outFramesWritten++
                                    pos += resampleRatio
                                }
                                srcFrameCursor = pos - srcFrames
                            }
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                }
            }
            decodedAny
        } catch (t: Throwable) {
            Log.w(TAG, "Skipping audio segment due to decode error: ${t.message}")
            false
        } finally {
            runCatching { codec?.stop() }
            runCatching { codec?.release() }
            runCatching { extractor.release() }
        }
    }

    private fun encodePcmToM4a(pcmBytes: ByteArray, outputFile: File): Boolean {
        var encoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        return try {
            val format = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, SAMPLE_RATE, CHANNELS).apply {
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                setInteger(MediaFormat.KEY_BIT_RATE, AAC_BITRATE)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
            }
            encoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            encoder.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            encoder.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            var trackIdx = -1
            var muxerStarted = false

            val info = MediaCodec.BufferInfo()
            var offset = 0
            var inputDone = false
            var outputDone = false
            val bytesPerFrame = CHANNELS * 2
            val chunkSize = 4096

            while (!outputDone) {
                if (!inputDone) {
                    val inIdx = encoder.dequeueInputBuffer(10_000L)
                    if (inIdx >= 0) {
                        val inBuf = encoder.getInputBuffer(inIdx) ?: continue
                        inBuf.clear()
                        if (offset >= pcmBytes.size) {
                            encoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            val toCopy = min(chunkSize, min(inBuf.remaining(), pcmBytes.size - offset))
                            val ptsUs = (offset.toLong() / bytesPerFrame) * 1_000_000L / SAMPLE_RATE
                            inBuf.put(pcmBytes, offset, toCopy)
                            encoder.queueInputBuffer(inIdx, 0, toCopy, ptsUs, 0)
                            offset += toCopy
                        }
                    }
                }

                val outIdx = encoder.dequeueOutputBuffer(info, 10_000L)
                when {
                    outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                        trackIdx = muxer.addTrack(encoder.outputFormat)
                        muxer.start()
                        muxerStarted = true
                    }
                    outIdx >= 0 -> {
                        val outBuf = encoder.getOutputBuffer(outIdx)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) != 0) {
                            info.size = 0
                        }
                        if (outBuf != null && info.size > 0 && muxerStarted) {
                            outBuf.position(info.offset)
                            outBuf.limit(info.offset + info.size)
                            muxer.writeSampleData(trackIdx, outBuf, info)
                        }
                        encoder.releaseOutputBuffer(outIdx, false)
                        if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                            outputDone = true
                        }
                    }
                }
            }
            outputFile.exists() && outputFile.length() > 100L
        } catch (t: Throwable) {
            Log.w(TAG, "AAC encode failed: ${t.message}")
            false
        } finally {
            runCatching { encoder?.stop() }
            runCatching { encoder?.release() }
            runCatching { muxer?.stop() }
            runCatching { muxer?.release() }
        }
    }
}
