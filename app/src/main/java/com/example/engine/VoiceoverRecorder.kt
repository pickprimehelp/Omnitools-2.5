package com.example.engine

import android.content.Context
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import java.io.File
import java.util.UUID

class VoiceoverRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null
    private var startTimeMs = 0L

    val isRecording: Boolean get() = recorder != null

    fun startRecording(): Boolean {
        if (recorder != null) return false
        val dir = File(context.filesDir, "voiceovers").apply { mkdirs() }
        val file = File(dir, "vo_${UUID.randomUUID()}.m4a")
        return try {
            val r = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            r.setAudioSource(MediaRecorder.AudioSource.MIC)
            r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            r.setAudioSamplingRate(44100)
            r.setAudioEncodingBitRate(96000)
            r.setOutputFile(file.absolutePath)
            r.prepare()
            r.start()
            recorder = r
            currentFile = file
            startTimeMs = System.currentTimeMillis()
            true
        } catch (_: Throwable) {
            runCatching { file.delete() }
            recorder = null
            currentFile = null
            false
        }
    }

    fun getAmplitudeNormalized(): Float {
        return try {
            val amp = recorder?.maxAmplitude ?: 0
            (amp / 22000f).coerceIn(0f, 1f)
        } catch (_: Throwable) {
            0f
        }
    }

    fun stopRecording(): Pair<String, Long>? {
        val r = recorder ?: return null
        val file = currentFile ?: return null
        val elapsed = (System.currentTimeMillis() - startTimeMs).coerceAtLeast(400L)
        recorder = null
        currentFile = null
        return try {
            r.stop()
            r.release()
            if (file.exists() && file.length() > 100L) {
                Uri.fromFile(file).toString() to elapsed
            } else {
                file.delete()
                null
            }
        } catch (_: Throwable) {
            runCatching { r.release() }
            runCatching { file.delete() }
            null
        }
    }

    fun cancel() {
        val r = recorder ?: return
        val file = currentFile
        recorder = null
        currentFile = null
        runCatching { r.stop() }
        runCatching { r.release() }
        runCatching { file?.delete() }
    }
}
