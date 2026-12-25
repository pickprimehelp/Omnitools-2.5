package com.example.engine

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

data class RoyaltyFreeTrack(
    val id: String,
    val title: String,
    val mood: String,
    val durationSec: Int,
    val isSfx: Boolean = false,
    val bpm: Int = 110,
    val accentColorHex: Long = 0xFF34D399
)

/**
 * Offline, 100% copyright-free synthesized stereo WAV music & SFX library.
 * Generates pleasant, genuinely musical chord/melody/drum loops and crisp SFX
 * directly into app-private storage (zero network calls, instant replay & export).
 */
object RoyaltyFreeMusicLibrary {

    private const val SAMPLE_RATE = 44100

    val MUSIC_TRACKS = listOf(
        RoyaltyFreeTrack("sunny_vlog", "Sunny Vlog", "Upbeat Pop • 116 BPM", 16, false, 116, 0xFFFFD600),
        RoyaltyFreeTrack("lofi_chill", "Lo-Fi Chill", "Study & Aesthetic • 78 BPM", 16, false, 78, 0xFF00E5B8),
        RoyaltyFreeTrack("epic_cinema", "Epic Cinema", "Trailer Build • 92 BPM", 16, false, 92, 0xFFFF403A),
        RoyaltyFreeTrack("neon_synth", "Neon Synth", "Retro Wave • 112 BPM", 16, false, 112, 0xFFA78BFA),
        RoyaltyFreeTrack("acoustic_breeze", "Acoustic Breeze", "Warm Plucks • 98 BPM", 16, false, 98, 0xFFFF8A65),
        RoyaltyFreeTrack("trap_reels", "Trap Beat", "Reels & Shorts • 128 BPM", 14, false, 128, 0xFF38BDF8),
        RoyaltyFreeTrack("happy_travel", "Happy Travel", "Fun & Bright • 122 BPM", 15, false, 122, 0xFF4ADE80),
        RoyaltyFreeTrack("ambient_dream", "Ambient Dream", "Calm Pad • 68 BPM", 16, false, 68, 0xFF818CF8)
    )

    val SFX_TRACKS = listOf(
        RoyaltyFreeTrack("sfx_pop", "Bubble Pop", "Clean UI / Sticker", 1, true, 0, 0xFFFFD600),
        RoyaltyFreeTrack("sfx_whoosh", "Air Whoosh", "Transition Swipe", 1, true, 0, 0xFF00E5B8),
        RoyaltyFreeTrack("sfx_ding", "Sparkle Ding", "Highlight / Bell", 2, true, 0, 0xFF4ADE80),
        RoyaltyFreeTrack("sfx_boom", "Cinema Boom", "Dramatic Drop", 2, true, 0, 0xFFFF403A),
        RoyaltyFreeTrack("sfx_click", "Shutter Click", "Photo / Cut", 1, true, 0, 0xFF38BDF8)
    )

    suspend fun getOrGenerateTrackFile(context: Context, track: RoyaltyFreeTrack): File =
        withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "royalty_free_music").apply { mkdirs() }
            val file = File(dir, "${track.id}_v1.wav")
            if (file.exists() && file.length() > 1000L) return@withContext file

            val pcm = if (track.isSfx) generateSfx(track.id) else generateMusicLoop(track)
            writeWav(file, pcm)
            file
        }

    fun uriForFile(file: File): String = Uri.fromFile(file).toString()

    private fun generateMusicLoop(track: RoyaltyFreeTrack): ShortArray {
        val totalSamples = SAMPLE_RATE * track.durationSec
        val left = FloatArray(totalSamples)
        val right = FloatArray(totalSamples)

        val bpm = track.bpm.coerceAtLeast(60)
        val beatDur = 60.0 / bpm
        val samplesPerBeat = (SAMPLE_RATE * beatDur).toInt().coerceAtLeast(1)

        // Musical chord progressions in Hz (4 bars)
        val chords: Array<DoubleArray> = when (track.id) {
            "sunny_vlog" -> arrayOf(
                doubleArrayOf(261.63, 329.63, 392.00), // C
                doubleArrayOf(196.00, 246.94, 293.66), // G
                doubleArrayOf(220.00, 261.63, 329.63), // Am
                doubleArrayOf(174.61, 220.00, 261.63)  // F
            )
            "lofi_chill" -> arrayOf(
                doubleArrayOf(220.00, 261.63, 329.63, 392.00), // Am7
                doubleArrayOf(174.61, 220.00, 261.63, 329.63), // Fmaj7
                doubleArrayOf(196.00, 246.94, 293.66, 349.23), // G7
                doubleArrayOf(164.81, 196.00, 246.94, 293.66)  // Em7
            )
            "epic_cinema" -> arrayOf(
                doubleArrayOf(146.83, 220.00, 293.66), // Dm
                doubleArrayOf(116.54, 174.61, 233.08), // Bb
                doubleArrayOf(130.81, 196.00, 261.63), // C
                doubleArrayOf(146.83, 220.00, 293.66)  // Dm
            )
            "neon_synth" -> arrayOf(
                doubleArrayOf(130.81, 196.00, 233.08, 311.13), // Cm7
                doubleArrayOf(103.83, 155.56, 207.65, 261.63), // Ab
                doubleArrayOf(116.54, 174.61, 233.08, 293.66), // Bb
                doubleArrayOf(98.00, 146.83, 196.00, 246.94)   // G
            )
            "acoustic_breeze" -> arrayOf(
                doubleArrayOf(196.00, 246.94, 293.66, 392.00), // G
                doubleArrayOf(164.81, 196.00, 246.94, 329.63), // Em
                doubleArrayOf(130.81, 196.00, 261.63, 329.63), // C
                doubleArrayOf(146.83, 220.00, 293.66, 369.99)  // D
            )
            "trap_reels" -> arrayOf(
                doubleArrayOf(110.00, 164.81, 220.00), // Am
                doubleArrayOf(130.81, 196.00, 261.63), // C
                doubleArrayOf(98.00, 146.83, 196.00),  // G
                doubleArrayOf(87.31, 130.81, 174.61)   // F
            )
            "happy_travel" -> arrayOf(
                doubleArrayOf(293.66, 369.99, 440.00), // D
                doubleArrayOf(220.00, 277.18, 329.63), // A
                doubleArrayOf(246.94, 293.66, 369.99), // Bm
                doubleArrayOf(196.00, 246.94, 293.66)  // G
            )
            else -> arrayOf(
                doubleArrayOf(196.00, 246.94, 293.66, 369.99), // Gmaj7
                doubleArrayOf(164.81, 196.00, 246.94, 293.66), // Em7
                doubleArrayOf(130.81, 196.00, 246.94, 329.63), // Cmaj7
                doubleArrayOf(146.83, 220.00, 261.63, 329.63)  // D9
            )
        }

        val rand = Random(track.id.hashCode())
        val isChill = track.id == "lofi_chill" || track.id == "ambient_dream"
        val isTrap = track.id == "trap_reels"
        val isEpic = track.id == "epic_cinema"

        var phasePad = 0.0
        val padPhases = DoubleArray(4)

        for (i in 0 until totalSamples) {
            val t = i.toDouble() / SAMPLE_RATE
            val beatPos = t / beatDur
            val beatIdx = beatPos.toInt()
            val barIdx = (beatIdx / 4) % chords.size
            val beatInBar = beatIdx % 4
            val beatFrac = beatPos - beatIdx
            val chord = chords[barIdx]

            // 1. Warm Stereo Pad / Chords
            var padL = 0.0
            var padR = 0.0
            val barFrac = ((t / (beatDur * 4.0)) % 1.0)
            val padEnv = if (isChill) {
                0.28 + 0.12 * sin(barFrac * PI)
            } else {
                0.18 + 0.14 * sin(beatFrac * PI)
            }
            for (n in chord.indices) {
                padPhases[n] += (2.0 * PI * chord[n]) / SAMPLE_RATE
                val detune = 2.0 * PI * (chord[n] * 1.003) * t
                val waveL = sin(padPhases[n]) * 0.7 + sin(padPhases[n] * 2.0) * (if (isChill) 0.1 else 0.2)
                val waveR = sin(detune) * 0.7 + sin(detune * 2.0) * (if (isChill) 0.1 else 0.2)
                val pan = (n.toDouble() / (chord.size - 1).coerceAtLeast(1))
                padL += waveL * (1.0 - pan * 0.4)
                padR += waveR * (0.6 + pan * 0.4)
            }
            padL = (padL / chord.size) * padEnv
            padR = (padR / chord.size) * padEnv

            // 2. Deep Bassline
            val rootFreq = chord[0] * 0.5
            phasePad += (2.0 * PI * rootFreq) / SAMPLE_RATE
            val bassEnv = when {
                isTrap -> exp(-beatFrac * 4.2) * 0.48
                isEpic -> (0.35 + 0.15 * sin(t * 2.0 * PI * 0.5))
                else -> exp(-beatFrac * 2.4) * 0.34
            }
            val bass = (sin(phasePad) + sin(phasePad * 2.0) * 0.25) * bassEnv

            // 3. Arpeggio / Pluck Melody
            val stepPerBeat = if (isChill) 2 else if (isTrap) 4 else 2
            val stepPos = beatPos * stepPerBeat
            val stepIdx = stepPos.toInt()
            val stepFrac = stepPos - stepIdx
            val arpNote = chord[stepIdx % chord.size] * (if ((stepIdx / chord.size) % 2 == 1) 2.0 else 1.0)
            val arpEnv = if (isChill) {
                exp(-stepFrac * 5.0) * 0.18
            } else {
                exp(-stepFrac * 6.5) * 0.22
            }
            val arpFreq = arpNote * (if (track.id == "happy_travel") 2.0 else 1.0)
            val arp = (sin(2.0 * PI * arpFreq * t) + 0.3 * sin(4.0 * PI * arpFreq * t)) * arpEnv
            val arpPan = if (stepIdx % 2 == 0) 0.35 else 0.65

            // 4. Crisp Drums (Kick, Snare, Hi-Hat)
            var drum = 0.0
            if (track.id != "ambient_dream") {
                // Kick
                val kickTrigger = when {
                    isTrap -> (beatInBar == 0 || (beatInBar == 2 && beatFrac < 0.35))
                    isEpic -> (beatInBar == 0 || beatInBar == 2)
                    else -> (beatInBar == 0 || beatInBar == 2)
                }
                if (kickTrigger && beatFrac < 0.45) {
                    val kt = beatFrac * beatDur
                    val pitch = 135.0 * exp(-kt * 28.0) + 46.0
                    drum += sin(2.0 * PI * pitch * kt) * exp(-kt * 11.0) * (if (isTrap) 0.65 else 0.50)
                }
                // Snare / Clap on 2 & 4
                if ((beatInBar == 1 || beatInBar == 3) && beatFrac < 0.30) {
                    val st = beatFrac * beatDur
                    val noise = (rand.nextDouble() * 2.0 - 1.0) * exp(-st * 24.0) * (if (isChill) 0.14 else 0.26)
                    val tone = sin(2.0 * PI * 190.0 * st) * exp(-st * 30.0) * 0.12
                    drum += noise + tone
                }
                // Hi-hat ticks
                val hatSub = if (isTrap) 4 else 2
                val hatFrac = (beatPos * hatSub) % 1.0
                if (hatFrac < 0.2) {
                    val ht = hatFrac * (beatDur / hatSub)
                    drum += (rand.nextDouble() * 2.0 - 1.0) * exp(-ht * 85.0) * (if (isTrap) 0.11 else 0.07)
                }
            }

            var mixL = padL + bass + arp * (1.0 - arpPan) + drum
            var mixR = padR + bass + arp * arpPan + drum

            // Smooth fade-in (0.3s) & fade-out (0.8s)
            val fadeIn = (t / 0.3).coerceIn(0.0, 1.0)
            val fadeOut = ((track.durationSec - t) / 0.8).coerceIn(0.0, 1.0)
            val env = fadeIn * fadeOut * 0.82

            // Soft limiter
            mixL = tanhApprox(mixL * env)
            mixR = tanhApprox(mixR * env)

            left[i] = mixL.toFloat()
            right[i] = mixR.toFloat()
        }

        // Gentle one-pole low-pass filter on Lo-Fi & Ambient for cozy warmth
        if (isChill) {
            var prevL = 0f
            var prevR = 0f
            val alpha = 0.22f
            for (i in 0 until totalSamples) {
                prevL += alpha * (left[i] - prevL)
                prevR += alpha * (right[i] - prevR)
                left[i] = prevL
                right[i] = prevR
            }
        }

        return interleaveStereo(left, right)
    }

    private fun generateSfx(id: String): ShortArray {
        val durSec = when (id) {
            "sfx_ding", "sfx_boom" -> 1.6
            "sfx_whoosh" -> 0.85
            "sfx_click" -> 0.28
            else -> 0.45
        }
        val n = (SAMPLE_RATE * durSec).toInt()
        val left = FloatArray(n)
        val right = FloatArray(n)
        val rand = Random(id.hashCode())

        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val v = when (id) {
                "sfx_pop" -> {
                    val f = 220.0 + 780.0 * (1.0 - exp(-t * 45.0))
                    sin(2.0 * PI * f * t) * exp(-t * 20.0) * 0.85
                }
                "sfx_whoosh" -> {
                    val env = sin((t / durSec).coerceIn(0.0, 1.0) * PI)
                    val noise = rand.nextDouble() * 2.0 - 1.0
                    val mod = 0.5 + 0.5 * sin(2.0 * PI * 3.0 * t)
                    noise * env * env * 0.65 * (0.6 + 0.4 * mod)
                }
                "sfx_ding" -> {
                    (sin(2.0 * PI * 1046.5 * t) * 0.55 +
                        sin(2.0 * PI * 1567.98 * t) * 0.30 +
                        sin(2.0 * PI * 2093.0 * t) * 0.20) * exp(-t * 3.8) * 0.85
                }
                "sfx_boom" -> {
                    val pitch = 120.0 * exp(-t * 5.0) + 34.0
                    val sub = sin(2.0 * PI * pitch * t) * exp(-t * 2.2) * 0.9
                    val grit = (rand.nextDouble() * 2.0 - 1.0) * exp(-t * 7.5) * 0.25
                    sub + grit
                }
                else -> { // shutter click
                    val burst1 = if (t < 0.04) (rand.nextDouble() * 2.0 - 1.0) * exp(-t * 140.0) else 0.0
                    val burst2 = if (t in 0.06..0.14) (rand.nextDouble() * 2.0 - 1.0) * exp(-(t - 0.06) * 110.0) else 0.0
                    (burst1 + burst2) * 0.85
                }
            }
            val sample = tanhApprox(v).toFloat()
            left[i] = sample
            right[i] = sample
        }
        return interleaveStereo(left, right)
    }

    private fun interleaveStereo(left: FloatArray, right: FloatArray): ShortArray {
        val out = ShortArray(left.size * 2)
        for (i in left.indices) {
            out[i * 2] = (left[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
            out[i * 2 + 1] = (right[i].coerceIn(-1f, 1f) * 32767f).toInt().toShort()
        }
        return out
    }

    private fun tanhApprox(x: Double): Double {
        val c = x.coerceIn(-3.0, 3.0)
        return c * (27.0 + c * c) / (27.0 + 9.0 * c * c)
    }

    private fun writeWav(file: File, pcmInterleavedStereo: ShortArray) {
        val channels = 2
        val bitsPerSample = 16
        val byteRate = SAMPLE_RATE * channels * bitsPerSample / 8
        val dataBytes = pcmInterleavedStereo.size * 2
        val totalSize = 36 + dataBytes

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(totalSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort()) // PCM
            putShort(channels.toShort())
            putInt(SAMPLE_RATE)
            putInt(byteRate)
            putShort((channels * bitsPerSample / 8).toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray())
            putInt(dataBytes)
        }.array()

        val pcmBytes = ByteBuffer.allocate(dataBytes).order(ByteOrder.LITTLE_ENDIAN).apply {
            pcmInterleavedStereo.forEach { putShort(it) }
        }.array()

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    }
}
