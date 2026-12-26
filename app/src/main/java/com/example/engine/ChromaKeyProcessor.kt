package com.example.engine

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.ColorMatrix
import com.example.model.ChromaKeySettings
import com.example.model.VideoFilterPreset
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

object ChromaKeyProcessor {

    val PRESET_COLORS = listOf(
        0xFF00D100.toInt() to "Green",
        0xFF00FF00.toInt() to "Neon",
        0xFF0055FF.toInt() to "Blue",
        0xFF00D4FF.toInt() to "Cyan",
        0xFFFF0033.toInt() to "Red",
        0xFF101010.toInt() to "Black",
        0xFFFFFFFF.toInt() to "White"
    )

    private val bufferLock = Any()
    private var reusablePixels: IntArray? = null
    private var reusableOut: Bitmap? = null

    /**
     * Studio-grade YCbCr chroma key removal with feathered alpha and spill suppression.
     * Reuses pixel/bitmap buffers safely under lock when requested to avoid GC churn and races.
     */
    fun applyChromaKey(src: Bitmap, settings: ChromaKeySettings, useReusableBuffer: Boolean = false): Bitmap {
        if (!settings.enabled || src.isRecycled) return src

        val w = src.width
        val h = src.height
        if (w <= 0 || h <= 0) return src
        val count = w * h

        val safeSrc = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
            src.config == Bitmap.Config.HARDWARE
        ) {
            runCatching { src.copy(Bitmap.Config.ARGB_8888, false) }.getOrNull() ?: return src
        } else src

        return try {
            if (useReusableBuffer) {
                synchronized(bufferLock) {
                    if (safeSrc.isRecycled) return src
                    val pixels = reusablePixels?.takeIf { it.size == count }
                        ?: IntArray(count).also { reusablePixels = it }
                    processPixels(safeSrc, pixels, w, h, count, settings)
                    val out = reusableOut?.takeIf { !it.isRecycled && it.width == w && it.height == h }
                        ?: Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { reusableOut = it }
                    out.setPixels(pixels, 0, w, 0, 0, w, h)
                    out
                }
            } else {
                val pixels = IntArray(count)
                processPixels(safeSrc, pixels, w, h, count, settings)
                val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                out.setPixels(pixels, 0, w, 0, 0, w, h)
                out
            }
        } catch (_: Throwable) {
            src
        } finally {
            if (safeSrc !== src && !safeSrc.isRecycled) safeSrc.recycle()
        }
    }

    private fun processPixels(
        src: Bitmap,
        pixels: IntArray,
        w: Int,
        h: Int,
        count: Int,
        settings: ChromaKeySettings
    ) {
        src.getPixels(pixels, 0, w, 0, 0, w, h)

        val keyR = Color.red(settings.keyColorHex)
        val keyG = Color.green(settings.keyColorHex)
        val keyB = Color.blue(settings.keyColorHex)

        val keyY = 0.299f * keyR + 0.587f * keyG + 0.114f * keyB
        val keyCb = 128f - 0.168736f * keyR - 0.331264f * keyG + 0.5f * keyB
        val keyCr = 128f + 0.5f * keyR - 0.418688f * keyG - 0.081312f * keyB

        val keySat = (max(keyR, max(keyG, keyB)) - min(keyR, min(keyG, keyB))) / 255f
        val useLuma = keySat < 0.2f

        val sim = settings.similarity.coerceIn(0.04f, 0.95f) * (if (useLuma) 130f else 95f)
        val smooth = (settings.smoothness.coerceIn(0.01f, 0.6f) * 85f).coerceAtLeast(1f)
        val invSmooth = 1f / smooth
        val spill = settings.spillSuppression.coerceIn(0f, 1f)
        val greenDominant = keyG >= keyR && keyG >= keyB && !useLuma
        val blueDominant = keyB >= keyR && keyB >= keyG && !useLuma
        val yWeight = if (useLuma) 0.85f else 0.16f
        val showMask = settings.showMask

        for (i in 0 until count) {
            val px = pixels[i]
            val a = (px ushr 24) and 0xFF
            if (a == 0) continue

            var r = (px ushr 16) and 0xFF
            var g = (px ushr 8) and 0xFF
            var b = px and 0xFF

            val y = 0.299f * r + 0.587f * g + 0.114f * b
            val cb = 128f - 0.168736f * r - 0.331264f * g + 0.5f * b
            val cr = 128f + 0.5f * r - 0.418688f * g - 0.081312f * b

            val dCb = cb - keyCb
            val dCr = cr - keyCr
            val dY = abs(y - keyY) * yWeight
            val dist = sqrt(dCb * dCb + dCr * dCr + dY * dY)

            val edge = ((dist - sim) * invSmooth).coerceIn(0f, 1f)
            val mask = edge * edge * (3f - 2f * edge)
            val newA = (a * mask).toInt().coerceIn(0, 255)

            if (newA > 0 && spill > 0f && mask < 0.99f && !showMask) {
                val strength = spill * (1f - mask * 0.7f)
                if (greenDominant) {
                    val maxRB = max(r, b)
                    if (g > maxRB) {
                        g = (g - (g - maxRB) * strength).toInt().coerceIn(0, 255)
                    }
                } else if (blueDominant) {
                    val maxRG = max(r, g)
                    if (b > maxRG) {
                        b = (b - (b - maxRG) * strength).toInt().coerceIn(0, 255)
                    }
                }
            }

            pixels[i] = if (showMask) {
                (0xFF shl 24) or (newA shl 16) or (newA shl 8) or newA
            } else {
                (newA shl 24) or (r shl 16) or (g shl 8) or b
            }
        }
    }

    /**
     * Generates a unified ColorMatrix combining filter preset + brightness, contrast, and saturation.
     */
    fun buildColorMatrix(
        filter: VideoFilterPreset,
        brightness: Float,
        contrast: Float,
        saturation: Float
    ): ColorMatrix {
        val result = ColorMatrix()

        // Base preset transform
        val presetMatrix = when (filter) {
            VideoFilterPreset.NONE -> ColorMatrix()
            VideoFilterPreset.VIVID -> ColorMatrix().apply {
                setSaturation(1.42f)
                postConcat(contrastBrightnessMatrix(1.08f, 4f))
            }
            VideoFilterPreset.CINEMA -> ColorMatrix(
                floatArrayOf(
                    1.08f, 0.02f, -0.05f, 0f, -6f,
                    0.02f, 1.00f, 0.02f, 0f, -4f,
                    -0.06f, 0.05f, 1.12f, 0f, 8f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VideoFilterPreset.WARM -> ColorMatrix(
                floatArrayOf(
                    1.12f, 0f, 0f, 0f, 14f,
                    0f, 1.02f, 0f, 0f, 4f,
                    0f, 0f, 0.86f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VideoFilterPreset.COOL -> ColorMatrix(
                floatArrayOf(
                    0.88f, 0f, 0f, 0f, -8f,
                    0f, 1.01f, 0f, 0f, 4f,
                    0f, 0f, 1.16f, 0f, 16f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VideoFilterPreset.VINTAGE -> ColorMatrix(
                floatArrayOf(
                    0.90f, 0.16f, 0.08f, 0f, 18f,
                    0.06f, 0.86f, 0.06f, 0f, 10f,
                    0.04f, 0.10f, 0.70f, 0f, -6f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VideoFilterPreset.BW -> ColorMatrix().apply {
                setSaturation(0f)
                postConcat(contrastBrightnessMatrix(1.12f, 0f))
            }
            VideoFilterPreset.MOODY -> ColorMatrix().apply {
                setSaturation(0.75f)
                postConcat(contrastBrightnessMatrix(1.22f, -16f))
            }
            VideoFilterPreset.MATTE -> ColorMatrix(
                floatArrayOf(
                    0.92f, 0.04f, 0.02f, 0f, 22f,
                    0.02f, 0.92f, 0.02f, 0f, 20f,
                    0.02f, 0.02f, 0.90f, 0f, 24f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VideoFilterPreset.GOLDEN -> ColorMatrix(
                floatArrayOf(
                    1.18f, 0.06f, 0f, 0f, 18f,
                    0.02f, 1.06f, 0f, 0f, 8f,
                    0f, 0f, 0.78f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VideoFilterPreset.CYBER -> ColorMatrix(
                floatArrayOf(
                    0.86f, 0.05f, 0.16f, 0f, -6f,
                    0f, 1.06f, 0.12f, 0f, 6f,
                    0.18f, 0.04f, 1.24f, 0f, 18f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            VideoFilterPreset.DRAMATIC -> ColorMatrix().apply {
                setSaturation(0.68f)
                postConcat(contrastBrightnessMatrix(1.38f, -20f))
            }
            VideoFilterPreset.SEPIA -> ColorMatrix(
                floatArrayOf(
                    0.393f, 0.769f, 0.189f, 0f, 0f,
                    0.349f, 0.686f, 0.168f, 0f, 0f,
                    0.272f, 0.534f, 0.131f, 0f, 0f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        }

        result.postConcat(presetMatrix)

        val satMatrix = ColorMatrix().apply { setSaturation(saturation.coerceIn(0f, 2f)) }
        result.postConcat(satMatrix)

        val c = contrast.coerceIn(0.5f, 1.8f)
        val b = (brightness.coerceIn(-0.5f, 0.5f) * 255f)
        result.postConcat(contrastBrightnessMatrix(c, b))

        return result
    }

    private fun contrastBrightnessMatrix(contrast: Float, brightnessOffset: Float): ColorMatrix {
        val translate = (-0.5f * contrast + 0.5f) * 255f + brightnessOffset
        return ColorMatrix(
            floatArrayOf(
                contrast, 0f, 0f, 0f, translate,
                0f, contrast, 0f, 0f, translate,
                0f, 0f, contrast, 0f, translate,
                0f, 0f, 0f, 1f, 0f
            )
        )
    }
}
