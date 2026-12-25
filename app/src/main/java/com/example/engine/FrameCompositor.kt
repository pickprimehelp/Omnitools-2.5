package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.MediaKind
import com.example.model.OverlayLayer
import com.example.model.StickerLayer
import com.example.model.TextAnimation
import com.example.model.TextFontStyle
import com.example.model.TextLayer
import com.example.model.TransitionType
import com.example.model.VideoClip
import com.example.model.VideoProject
import kotlin.math.max
import kotlin.math.min

/**
 * Deterministic multi-track compositor used for BOTH Export MP4 rendering
 * and thumbnail / frame-accurate scrubbing previews.
 */
class FrameCompositor(
    private val context: Context,
    private val isExport: Boolean = false
) {
    private val retrievers = HashMap<String, MediaMetadataRetriever>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val watermarkBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(145, 10, 12, 16)
    }
    private val watermarkBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.argb(120, 255, 255, 255)
    }
    private val watermarkTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(235, 255, 255, 255)
        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
    }

    private fun retrieverFor(uriString: String): MediaMetadataRetriever? {
        retrievers[uriString]?.let { return it }
        val r = MediaInspector.openRetriever(context, uriString) ?: return null
        retrievers[uriString] = r
        return r
    }

    fun release() {
        retrievers.values.forEach { runCatching { it.release() } }
        retrievers.clear()
    }

    fun findActiveClip(project: VideoProject, timeMs: Long): Triple<VideoClip, Long, VideoClip?>? {
        var cursor = 0L
        var prevClip: VideoClip? = null
        for (clip in project.mainClips) {
            val end = cursor + clip.outputDurationMs
            if (timeMs in cursor until end || (clip == project.mainClips.last() && timeMs >= cursor && timeMs <= end)) {
                val localOutMs = (timeMs - cursor).coerceIn(0L, clip.outputDurationMs)
                return Triple(clip, localOutMs, prevClip)
            }
            prevClip = clip
            cursor = end
        }
        return null
    }

    fun renderFrame(
        canvas: Canvas,
        width: Int,
        height: Int,
        project: VideoProject,
        timeMs: Long,
        showWatermark: Boolean
    ) {
        // Cinema studio background
        canvas.drawColor(Color.rgb(10, 12, 16))
        val maxFrameDim = if (isExport) max(width, height) else 640

        // 1. Main Video Track with Transitions
        val active = findActiveClip(project, timeMs)
        if (active != null) {
            val (clip, localOutMs, prevClip) = active
            val sourceMs = (clip.trimStartMs + (localOutMs * clip.speed).toLong())
                .coerceIn(clip.trimStartMs, clip.trimEndMs)

            val transDur = clip.transitionDurationMs.coerceIn(150L, clip.outputDurationMs / 2L)
            val transProgress = if (clip.transitionIn != TransitionType.NONE && localOutMs < transDur) {
                (localOutMs.toFloat() / transDur.toFloat()).coerceIn(0f, 1f)
            } else 1f

            // If dissolve/slide from previous clip, render previous clip tail behind
            if (transProgress < 1f && prevClip != null &&
                (clip.transitionIn == TransitionType.DISSOLVE || clip.transitionIn == TransitionType.SLIDE_LEFT)
            ) {
                val prevBmp = fetchFrame(prevClip.uriString, prevClip.kind, prevClip.trimEndMs, maxFrameDim)
                if (prevBmp != null) {
                    drawMainClip(canvas, width, height, prevBmp, prevClip, alpha = 1f, txOffset = 0f, extraScale = 1f)
                }
            }

            val bmp = fetchFrame(clip.uriString, clip.kind, sourceMs, maxFrameDim)
            if (bmp != null) {
                when {
                    transProgress >= 1f -> drawMainClip(canvas, width, height, bmp, clip, 1f, 0f, 1f)
                    clip.transitionIn == TransitionType.FADE -> {
                        drawMainClip(canvas, width, height, bmp, clip, transProgress, 0f, 1f)
                    }
                    clip.transitionIn == TransitionType.DISSOLVE -> {
                        drawMainClip(canvas, width, height, bmp, clip, transProgress, 0f, 1f)
                    }
                    clip.transitionIn == TransitionType.SLIDE_LEFT -> {
                        val ease = 1f - (1f - transProgress) * (1f - transProgress)
                        drawMainClip(canvas, width, height, bmp, clip, 1f, (1f - ease) * width, 1f)
                    }
                    clip.transitionIn == TransitionType.ZOOM_IN -> {
                        val s = 1.25f - 0.25f * transProgress
                        drawMainClip(canvas, width, height, bmp, clip, transProgress.coerceAtLeast(0.2f), 0f, s)
                    }
                    else -> drawMainClip(canvas, width, height, bmp, clip, 1f, 0f, 1f)
                }
            }
        }

        // 2. Overlay Layers (with real YCbCr Chroma Key!)
        val overlayMaxDim = if (isExport) max(width, height).coerceAtMost(960) else 480
        project.overlays.forEach { layer ->
            if (timeMs in layer.startMs..layer.endMs) {
                val localMs = (timeMs - layer.startMs).coerceAtLeast(0L)
                val srcMs = if (layer.sourceDurationMs > 0L) {
                    layer.sourceTrimStartMs + (localMs % layer.sourceDurationMs.coerceAtLeast(1L))
                } else 0L
                val rawBmp = fetchFrame(layer.uriString, layer.kind, srcMs, overlayMaxDim)
                if (rawBmp != null) {
                    val processed = if (layer.chromaKey.enabled) {
                        val effectiveKey = if (isExport) layer.chromaKey.copy(showMask = false) else layer.chromaKey
                        ChromaKeyProcessor.applyChromaKey(rawBmp, effectiveKey)
                    } else rawBmp
                    drawOverlayLayer(canvas, width, height, processed, layer)
                    if (processed !== rawBmp) processed.recycle()
                }
            }
        }

        // 3. Sticker Layers
        project.stickers.forEach { sticker ->
            if (timeMs in sticker.startMs..sticker.endMs) {
                drawStickerLayer(canvas, width, height, sticker, timeMs)
            }
        }

        // 4. Text Layers
        project.textLayers.forEach { text ->
            if (timeMs in text.startMs..text.endMs) {
                drawTextLayer(canvas, width, height, text, timeMs)
            }
        }

        // 5. Watermark (removed ONLY after Rewarded Ad unlock!)
        if (showWatermark) {
            drawWatermark(canvas, width, height)
        }
    }

    private fun fetchFrame(uriString: String, kind: MediaKind, timeMs: Long, maxDim: Int): Bitmap? {
        if (kind == MediaKind.IMAGE) {
            return MediaInspector.loadImageScaled(context, uriString, maxDim)
        }
        val r = retrieverFor(uriString) ?: return null
        return MediaInspector.getVideoFrame(r, timeMs, maxDim, exact = isExport)
    }

    private fun drawMainClip(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        bmp: Bitmap,
        clip: VideoClip,
        alpha: Float,
        txOffset: Float,
        extraScale: Float
    ) {
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val swapped = (clip.rotationDeg % 180) != 0
        val effW = if (swapped) bh else bw
        val effH = if (swapped) bw else bh

        val baseScale = if (clip.fitModeFill) {
            max(cw / effW, ch / effH)
        } else {
            min(cw / effW, ch / effH)
        }
        val finalScale = baseScale * clip.scale.coerceIn(0.5f, 3f) * extraScale

        val matrix = Matrix().apply {
            postTranslate(-bw / 2f, -bh / 2f)
            postRotate(clip.rotationDeg.toFloat())
            val sx = finalScale * (if (clip.flipH) -1f else 1f)
            val sy = finalScale * (if (clip.flipV) -1f else 1f)
            postScale(sx, sy)
            postTranslate(
                cw / 2f + clip.offsetX * cw * 0.5f + txOffset,
                ch / 2f + clip.offsetY * ch * 0.5f
            )
        }

        paint.reset()
        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        paint.alpha = (alpha.coerceIn(0f, 1f) * 255).toInt()
        paint.colorFilter = ColorMatrixColorFilter(
            ChromaKeyProcessor.buildColorMatrix(clip.filter, clip.brightness, clip.contrast, clip.saturation)
        )
        canvas.drawBitmap(bmp, matrix, paint)
        paint.colorFilter = null
        paint.alpha = 255
    }

    private fun drawOverlayLayer(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        bmp: Bitmap,
        layer: OverlayLayer
    ) {
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val targetW = cw * layer.scale.coerceIn(0.15f, 1.5f)
        val s = targetW / bw

        val matrix = Matrix().apply {
            postTranslate(-bw / 2f, -bh / 2f)
            postScale(if (layer.flipH) -s else s, s)
            postRotate(layer.rotationDeg)
            postTranslate(cw * layer.x, ch * layer.y)
        }

        paint.reset()
        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        paint.alpha = (layer.opacity.coerceIn(0f, 1f) * 255).toInt()
        canvas.drawBitmap(bmp, matrix, paint)
        paint.alpha = 255
    }

    private fun computeAnimValues(
        animation: TextAnimation,
        localMs: Long,
        durationMs: Long
    ): Triple<Float, Float, Float> { // alpha, scaleMul, translateYFraction
        val inDur = min(350L, durationMs / 3L).coerceAtLeast(1L)
        val outDur = min(280L, durationMs / 4L).coerceAtLeast(1L)
        val inP = (localMs.toFloat() / inDur).coerceIn(0f, 1f)
        val outP = ((durationMs - localMs).toFloat() / outDur).coerceIn(0f, 1f)
        return when (animation) {
            TextAnimation.NONE -> Triple(1f, 1f, 0f)
            TextAnimation.FADE -> Triple(min(inP, outP), 1f, 0f)
            TextAnimation.POP -> {
                val popScale = if (inP < 0.7f) {
                    0.4f + (inP / 0.7f) * 0.72f
                } else {
                    1.12f - ((inP - 0.7f) / 0.3f) * 0.12f
                }
                Triple(min(inP * 2f, outP).coerceIn(0f, 1f), popScale, 0f)
            }
            TextAnimation.SLIDE_UP -> {
                val ease = 1f - (1f - inP) * (1f - inP)
                Triple(min(inP, outP), 1f, (1f - ease) * 0.08f)
            }
        }
    }

    private fun drawStickerLayer(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        sticker: StickerLayer,
        timeMs: Long
    ) {
        val (animAlpha, animScale, animTy) = computeAnimValues(
            sticker.animation,
            (timeMs - sticker.startMs).coerceAtLeast(0L),
            sticker.durationMs
        )
        val baseSize = min(cw, ch) * 0.14f * sticker.scale.coerceIn(0.4f, 3f) * animScale
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = baseSize
            textAlign = Paint.Align.CENTER
            alpha = (sticker.opacity.coerceIn(0f, 1f) * animAlpha * 255).toInt()
        }
        val fm = p.fontMetrics
        val baseline = -(fm.ascent + fm.descent) / 2f
        canvas.save()
        canvas.translate(cw * sticker.x, ch * (sticker.y + animTy))
        canvas.rotate(sticker.rotationDeg)
        canvas.drawText(sticker.emoji, 0f, baseline, p)
        canvas.restore()
    }

    private fun drawTextLayer(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        layer: TextLayer,
        timeMs: Long
    ) {
        if (layer.text.isBlank()) return
        val (animAlpha, animScale, animTy) = computeAnimValues(
            layer.animation,
            (timeMs - layer.startMs).coerceAtLeast(0L),
            layer.durationMs
        )
        val basePx = min(cw, ch) * 0.068f * layer.scale.coerceIn(0.4f, 3f) * animScale
        val typeface = when (layer.fontStyle) {
            TextFontStyle.MODERN -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            TextFontStyle.BOLD -> Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            TextFontStyle.SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
            TextFontStyle.MONO -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val maxTextW = (cw * 0.86f).toInt().coerceAtLeast(60)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = basePx
            this.typeface = typeface
            color = layer.textColorHex
            alpha = (Color.alpha(layer.textColorHex) * animAlpha).toInt().coerceIn(0, 255)
        }
        val layout = StaticLayout.Builder.obtain(layer.text, 0, layer.text.length, tp, maxTextW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()

        var textW = 0f
        for (i in 0 until layout.lineCount) {
            textW = max(textW, layout.getLineWidth(i))
        }
        val textH = layout.height.toFloat()

        canvas.save()
        canvas.translate(cw * layer.x, ch * (layer.y + animTy))
        canvas.rotate(layer.rotationDeg)

        if (Color.alpha(layer.bgColorHex) > 0) {
            val padX = basePx * 0.45f
            val padY = basePx * 0.25f
            val rect = RectF(-textW / 2f - padX, -textH / 2f - padY, textW / 2f + padX, textH / 2f + padY)
            bgPaint.color = layer.bgColorHex
            bgPaint.alpha = (Color.alpha(layer.bgColorHex) * animAlpha).toInt().coerceIn(0, 255)
            canvas.drawRoundRect(rect, basePx * 0.25f, basePx * 0.25f, bgPaint)
        }

        canvas.translate(-maxTextW / 2f, -textH / 2f)

        // Stroke outline
        if (layer.strokeWidth > 0f) {
            val strokeTp = TextPaint(tp).apply {
                style = Paint.Style.STROKE
                strokeWidth = layer.strokeWidth * (basePx / 48f).coerceAtLeast(1.5f)
                strokeJoin = Paint.Join.ROUND
                color = layer.strokeColorHex
                alpha = (255 * animAlpha).toInt().coerceIn(0, 255)
            }
            val strokeLayout = StaticLayout.Builder.obtain(layer.text, 0, layer.text.length, strokeTp, maxTextW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setIncludePad(false)
                .build()
            strokeLayout.draw(canvas)
        }

        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawWatermark(canvas: Canvas, cw: Int, ch: Int) {
        val label = "OmniTools Studio"
        val unit = min(cw, ch)
        val textSize = (unit * 0.032f).coerceAtLeast(12f)
        watermarkTextPaint.textSize = textSize
        val padH = textSize * 0.65f
        val padV = textSize * 0.35f
        val dotR = textSize * 0.22f
        val textW = watermarkTextPaint.measureText(label)
        val boxW = textW + padH * 2f + dotR * 3.2f
        val boxH = textSize + padV * 2f
        val margin = unit * 0.032f

        val rect = RectF(cw - margin - boxW, ch - margin - boxH, cw - margin, ch - margin)
        watermarkBorderPaint.strokeWidth = (unit * 0.002f).coerceAtLeast(1f)
        canvas.drawRoundRect(rect, boxH / 2f, boxH / 2f, watermarkBgPaint)
        canvas.drawRoundRect(rect, boxH / 2f, boxH / 2f, watermarkBorderPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.left + dotR * 2f, rect.bottom,
                Color.rgb(255, 59, 92), Color.rgb(0, 212, 180), Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(rect.left + padH + dotR, rect.centerY(), dotR, dotPaint)

        val fm = watermarkTextPaint.fontMetrics
        val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label, rect.left + padH + dotR * 3.2f, baseline, watermarkTextPaint)
    }
}
