package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.MediaMetadataRetriever
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.model.ChromaKeySettings
import com.example.model.EffectLayer
import com.example.model.EffectType
import com.example.model.HandwritingStroke
import com.example.model.LayerKeyframe
import com.example.model.MediaKind
import com.example.model.OverlayBlendMode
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
import kotlin.math.roundToInt

/**
 * Deterministic multi-track compositor used for BOTH Export MP4 rendering
 * and thumbnail / frame-accurate scrubbing previews.
 *
 * During export (`isExport = true`), it uses:
 * - SequentialVideoFrameReader (MediaCodec YUV420) instead of random-access GOP re-seeking
 * - Cached static image bitmaps & pre-keyed PNG overlays
 * - Cached watermark bitmap & TextLayer StaticLayouts
 * - Reusable buffers/paints/matrices to minimize GC churn
 */
class FrameCompositor(
    private val context: Context,
    private val isExport: Boolean = false
) {
    private val retrievers = HashMap<String, MediaMetadataRetriever>()
    private val sequentialReaders = HashMap<String, SequentialVideoFrameReader>()
    private val imageCache = HashMap<String, Bitmap>()
    private val keyedImageOverlayCache = HashMap<String, Pair<ChromaKeySettings, Bitmap>>()

    // Reusable drawing primitives
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val stickerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
    }
    private val fxPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val drawMatrix = Matrix()
    private val tempRectF = RectF()
    private val tempSrcRect = Rect()
    private val tempDstRect = Rect()
    private val strokePath = Path()

    // Cached watermark bitmap per canvas size
    private var watermarkBitmap: Bitmap? = null
    private var watermarkKey: Long = -1L

    // Cached text layout objects keyed by stable text properties
    private data class TextLayoutKey(
        val id: String,
        val text: String,
        val fontStyle: TextFontStyle,
        val textColorHex: Int,
        val strokeColorHex: Int,
        val strokeWidth: Float,
        val basePxBucket: Int,
        val maxTextW: Int
    )

    private data class CachedTextLayout(
        val layout: StaticLayout,
        val strokeLayout: StaticLayout?,
        val textWidth: Float,
        val textHeight: Float
    )

    private val textLayoutCache = HashMap<TextLayoutKey, CachedTextLayout>()

    private fun retrieverFor(uriString: String): MediaMetadataRetriever? {
        retrievers[uriString]?.let { return it }
        val r = MediaInspector.openRetriever(context, uriString) ?: return null
        retrievers[uriString] = r
        return r
    }

    private fun sequentialReaderFor(uriString: String, maxDim: Int): SequentialVideoFrameReader {
        val key = "$uriString@$maxDim"
        sequentialReaders[key]?.let { return it }
        return SequentialVideoFrameReader(context, uriString, maxDim).also {
            sequentialReaders[key] = it
        }
    }

    fun release() {
        sequentialReaders.values.forEach { runCatching { it.release() } }
        sequentialReaders.clear()
        retrievers.values.forEach { runCatching { it.release() } }
        retrievers.clear()
        // Do NOT recycle imageCache values here — they are owned and evicted by MediaInspector.imageCache (global LruCache).
        imageCache.clear()
        keyedImageOverlayCache.values.forEach { (_, bmp) -> runCatching { if (!bmp.isRecycled) bmp.recycle() } }
        keyedImageOverlayCache.clear()
        watermarkBitmap?.let { runCatching { if (!it.isRecycled) it.recycle() } }
        watermarkBitmap = null
        watermarkKey = -1L
        textLayoutCache.clear()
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
        showWatermark: Boolean,
        backingBitmap: Bitmap? = null,
        hiddenStickerId: String? = null
    ) {
        // Cinema studio background
        canvas.drawColor(Color.rgb(10, 12, 16))
        val maxFrameDim = if (isExport) max(width, height) else 640

        // 1. Main Video Track with Transitions
        runCatching {
            val active = findActiveClip(project, timeMs)
            if (active != null) {
                val (clip, localOutMs, prevClip) = active
                val sourceMs = (clip.trimStartMs + (localOutMs * clip.speed).toLong())
                    .coerceIn(clip.trimStartMs, clip.trimEndMs)

                val transDur = clip.transitionDurationMs.coerceIn(150L, (clip.outputDurationMs / 2L).coerceAtLeast(150L))
                val transProgress = if (clip.transitionIn != TransitionType.NONE && localOutMs < transDur) {
                    (localOutMs.toFloat() / transDur.toFloat()).coerceIn(0f, 1f)
                } else 1f

                // If dissolve/slide from previous clip, render previous clip tail behind
                if (transProgress < 1f && prevClip != null &&
                    (clip.transitionIn == TransitionType.DISSOLVE || clip.transitionIn == TransitionType.SLIDE_LEFT)
                ) {
                    val prevBmp = fetchFrame(prevClip.uriString, prevClip.kind, prevClip.trimEndMs, maxFrameDim)
                    if (prevBmp != null && !prevBmp.isRecycled) {
                        drawMainClip(canvas, width, height, prevBmp, prevClip, alpha = 1f, txOffset = 0f, extraScale = 1f)
                    }
                }

                val clipProg = (localOutMs.toFloat() / clip.outputDurationMs.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                val rawBmp = fetchFrame(clip.uriString, clip.kind, sourceMs, maxFrameDim)
                if (rawBmp != null && !rawBmp.isRecycled) {
                    val effectiveMainKey = if (isExport) clip.chromaKey.copy(showMask = false) else clip.chromaKey
                    if (effectiveMainKey.enabled && !effectiveMainKey.showMask) {
                        drawClipChromaBackground(canvas, width, height, clip, maxFrameDim)
                    } else if (clip.blurBackground && !clip.fitModeFill && !effectiveMainKey.enabled) {
                        drawBlurredVideoBackground(canvas, width, height, rawBmp)
                    }
                    val bmp = if (effectiveMainKey.enabled) {
                        ChromaKeyProcessor.applyChromaKey(rawBmp, effectiveMainKey, useReusableBuffer = isExport)
                    } else rawBmp

                    if (!bmp.isRecycled) {
                        when {
                            transProgress >= 1f -> drawMainClip(canvas, width, height, bmp, clip, 1f, 0f, 1f, clipProg)
                            clip.transitionIn == TransitionType.FADE -> {
                                drawMainClip(canvas, width, height, bmp, clip, transProgress, 0f, 1f, clipProg)
                            }
                            clip.transitionIn == TransitionType.DISSOLVE -> {
                                drawMainClip(canvas, width, height, bmp, clip, transProgress, 0f, 1f, clipProg)
                            }
                            clip.transitionIn == TransitionType.SLIDE_LEFT -> {
                                val ease = 1f - (1f - transProgress) * (1f - transProgress)
                                drawMainClip(canvas, width, height, bmp, clip, 1f, (1f - ease) * width, 1f, clipProg)
                            }
                            clip.transitionIn == TransitionType.ZOOM_IN -> {
                                val s = 1.25f - 0.25f * transProgress
                                drawMainClip(canvas, width, height, bmp, clip, transProgress.coerceAtLeast(0.2f), 0f, s, clipProg)
                            }
                            clip.transitionIn == TransitionType.WIPE_UP -> {
                                val ease = 1f - (1f - transProgress) * (1f - transProgress)
                                canvas.save()
                                canvas.clipRect(0f, height * (1f - ease), width.toFloat(), height.toFloat())
                                drawMainClip(canvas, width, height, bmp, clip, 1f, 0f, 1f, clipProg)
                                canvas.restore()
                            }
                            clip.transitionIn == TransitionType.FLASH_WHITE -> {
                                drawMainClip(canvas, width, height, bmp, clip, 1f, 0f, 1f, clipProg)
                                val flashAlpha = ((1f - transProgress) * 210f).toInt().coerceIn(0, 210)
                                if (flashAlpha > 0) {
                                    paint.reset()
                                    paint.color = Color.argb(flashAlpha, 255, 255, 255)
                                    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), paint)
                                }
                            }
                            clip.transitionIn == TransitionType.GLITCH_ZOOM -> {
                                val punch = 1f + (1f - transProgress) * (1f - transProgress) * 0.45f
                                drawMainClip(canvas, width, height, bmp, clip, 1f, 0f, punch, clipProg)
                            }
                            else -> drawMainClip(canvas, width, height, bmp, clip, 1f, 0f, 1f, clipProg)
                        }
                    }
                    if (!isExport && bmp !== rawBmp && !bmp.isRecycled) bmp.recycle()
                }
            }
        }

        // 2. Overlay Layers (with real YCbCr Chroma Key + Blending + Keyframes + static image caching!)
        val overlayMaxDim = if (isExport) max(width, height).coerceAtMost(960) else 480
        project.overlays.forEach { layer ->
            if (layer.endMs >= layer.startMs && timeMs in layer.startMs..layer.endMs) {
                runCatching {
                    val localMs = (timeMs - layer.startMs).coerceAtLeast(0L)
                    val effectiveKey = if (isExport) layer.chromaKey.copy(showMask = false) else layer.chromaKey
                    if (layer.kind == MediaKind.IMAGE && effectiveKey.enabled) {
                        val cached = keyedImageOverlayCache[layer.id]
                        val processed = if (cached != null && cached.first == effectiveKey && !cached.second.isRecycled) {
                            cached.second
                        } else {
                            val raw = fetchFrame(layer.uriString, MediaKind.IMAGE, 0L, overlayMaxDim)
                            if (raw != null && !raw.isRecycled) {
                                val keyed = ChromaKeyProcessor.applyChromaKey(raw, effectiveKey, useReusableBuffer = false)
                                cached?.second?.let { old -> if (!old.isRecycled && old !== keyed) old.recycle() }
                                keyedImageOverlayCache[layer.id] = effectiveKey to keyed
                                keyed
                            } else null
                        }
                        if (processed != null && !processed.isRecycled) {
                            drawOverlayLayer(canvas, width, height, processed, layer, localMs)
                        }
                    } else {
                        val srcMs = if (layer.sourceDurationMs > 0L) {
                            layer.sourceTrimStartMs + (localMs % layer.sourceDurationMs.coerceAtLeast(1L))
                        } else 0L
                        val rawBmp = fetchFrame(layer.uriString, layer.kind, srcMs, overlayMaxDim)
                        if (rawBmp != null && !rawBmp.isRecycled) {
                            val processed = if (effectiveKey.enabled) {
                                ChromaKeyProcessor.applyChromaKey(rawBmp, effectiveKey, useReusableBuffer = isExport)
                            } else rawBmp
                            if (!processed.isRecycled) {
                                drawOverlayLayer(canvas, width, height, processed, layer, localMs)
                            }
                            if (!isExport && processed !== rawBmp && !processed.isRecycled) processed.recycle()
                        }
                    }
                }
            }
        }

        // 3. FX Effect Layers (Mosaic Blur, Pixelate, Vignette, Warm Glow)
        if (project.effects.isNotEmpty()) {
            project.effects.forEach { fx ->
                if (timeMs in fx.startMs..fx.endMs) {
                    runCatching { drawEffectLayer(canvas, width, height, fx, backingBitmap) }
                }
            }
        }

        // 4. Handwriting Brush Strokes
        if (project.handwriting.isNotEmpty()) {
            project.handwriting.forEach { stroke ->
                if (timeMs in stroke.startMs..stroke.endMs && stroke.points.size >= 2) {
                    runCatching { drawHandwritingStroke(canvas, width, height, stroke) }
                }
            }
        }

        // 5. Sticker Layers (skip actively edited sticker so Compose renders it smoothly at 60fps)
        project.stickers.forEach { sticker ->
            if (sticker.id != hiddenStickerId && timeMs in sticker.startMs..sticker.endMs) {
                runCatching { drawStickerLayer(canvas, width, height, sticker, timeMs) }
            }
        }

        // 6. Text Layers
        project.textLayers.forEach { text ->
            if (timeMs in text.startMs..text.endMs) {
                runCatching { drawTextLayer(canvas, width, height, text, timeMs) }
            }
        }

        // 7. Watermark (removed ONLY after Rewarded Ad unlock!)
        if (showWatermark) {
            runCatching { drawWatermarkCached(canvas, width, height) }
        }
    }

    private fun fetchFrame(uriString: String, kind: MediaKind, timeMs: Long, maxDim: Int): Bitmap? {
        if (kind == MediaKind.IMAGE) {
            val key = "$uriString@$maxDim"
            imageCache[key]?.takeIf { !it.isRecycled }?.let { return it }
            return MediaInspector.loadImageScaled(context, uriString, maxDim)
                ?.takeIf { !it.isRecycled }
                ?.also { imageCache[key] = it }
        }
        return if (isExport) {
            sequentialReaderFor(uriString, maxDim).getFrameAt(timeMs)
        } else {
            val r = retrieverFor(uriString) ?: return null
            MediaInspector.getVideoFrame(r, timeMs, maxDim, exact = false)
        }
    }

    private fun drawClipChromaBackground(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        clip: VideoClip,
        maxDim: Int
    ) {
        val bgUri = clip.chromaBgImageUri
        if (!bgUri.isNullOrBlank()) {
            val bgBmp = fetchFrame(bgUri, MediaKind.IMAGE, 0L, maxDim)
            if (bgBmp != null) {
                val bw = bgBmp.width.toFloat().coerceAtLeast(1f)
                val bh = bgBmp.height.toFloat().coerceAtLeast(1f)
                val coverScale = max(cw / bw, ch / bh)
                drawMatrix.reset()
                drawMatrix.postTranslate(-bw / 2f, -bh / 2f)
                drawMatrix.postScale(coverScale, coverScale)
                drawMatrix.postTranslate(cw / 2f, ch / 2f)
                paint.reset()
                paint.isAntiAlias = true
                paint.isFilterBitmap = true
                canvas.drawBitmap(bgBmp, drawMatrix, paint)
                return
            }
        }
        canvas.drawColor(clip.chromaBgColorHex)
    }

    /**
     * Ultra-fast blurred video backdrop (fills letterbox bars in 9:16 Shorts or 16:9 YT).
     * Uses bilinear downscale -> cover upscale + dark veil for smooth real-time & export speed.
     */
    private fun drawBlurredVideoBackground(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        src: Bitmap
    ) {
        if (src.isRecycled) return
        val sw = 28
        val sh = (sw * (src.height.toFloat() / src.width.coerceAtLeast(1).toFloat())).roundToInt().coerceIn(16, 48)
        val tiny = runCatching { Bitmap.createScaledBitmap(src, sw, sh, true) }.getOrNull() ?: return
        try {
            val coverScale = max(cw.toFloat() / tiny.width.toFloat(), ch.toFloat() / tiny.height.toFloat())
            drawMatrix.reset()
            drawMatrix.postTranslate(-tiny.width / 2f, -tiny.height / 2f)
            drawMatrix.postScale(coverScale, coverScale)
            drawMatrix.postTranslate(cw / 2f, ch / 2f)
            paint.reset()
            paint.isAntiAlias = true
            paint.isFilterBitmap = true
            canvas.drawBitmap(tiny, drawMatrix, paint)
            paint.color = Color.argb(85, 0, 0, 0)
            canvas.drawRect(0f, 0f, cw.toFloat(), ch.toFloat(), paint)
        } finally {
            if (tiny !== src && !tiny.isRecycled) tiny.recycle()
        }
    }

    private fun drawMainClip(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        bmp: Bitmap,
        clip: VideoClip,
        alpha: Float,
        txOffset: Float,
        extraScale: Float,
        clipProgress: Float = 0f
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
        val p = clipProgress.coerceIn(0f, 1f)
        val dynScale = if (clip.panZoomEnabled) {
            clip.scale + (clip.endScale - clip.scale) * p
        } else clip.scale
        val dynOffX = if (clip.panZoomEnabled) {
            clip.offsetX + (clip.endOffsetX - clip.offsetX) * p
        } else clip.offsetX
        val dynOffY = if (clip.panZoomEnabled) {
            clip.offsetY + (clip.endOffsetY - clip.offsetY) * p
        } else clip.offsetY

        val finalScale = baseScale * dynScale.coerceIn(0.5f, 3f) * extraScale

        drawMatrix.reset()
        drawMatrix.postTranslate(-bw / 2f, -bh / 2f)
        drawMatrix.postRotate(clip.rotationDeg.toFloat())
        val sx = finalScale * (if (clip.flipH) -1f else 1f)
        val sy = finalScale * (if (clip.flipV) -1f else 1f)
        drawMatrix.postScale(sx, sy)
        drawMatrix.postTranslate(
            cw / 2f + dynOffX * cw * 0.5f + txOffset,
            ch / 2f + dynOffY * ch * 0.5f
        )

        paint.reset()
        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        paint.alpha = (alpha.coerceIn(0f, 1f) * 255).toInt()
        paint.colorFilter = ColorMatrixColorFilter(
            ChromaKeyProcessor.buildColorMatrix(clip.filter, clip.brightness, clip.contrast, clip.saturation)
        )
        canvas.drawBitmap(bmp, drawMatrix, paint)
        paint.colorFilter = null
        paint.alpha = 255
    }

    private fun interpolateKeyframes(
        keyframes: List<LayerKeyframe>,
        localMs: Long,
        defaultX: Float,
        defaultY: Float,
        defaultScale: Float,
        defaultRot: Float
    ): FloatArray {
        if (keyframes.isEmpty()) return floatArrayOf(defaultX, defaultY, defaultScale, defaultRot)
        val sorted = keyframes.sortedBy { it.offsetMs }
        if (localMs <= sorted.first().offsetMs) {
            val k = sorted.first()
            return floatArrayOf(k.x, k.y, k.scale, k.rotationDeg)
        }
        if (localMs >= sorted.last().offsetMs) {
            val k = sorted.last()
            return floatArrayOf(k.x, k.y, k.scale, k.rotationDeg)
        }
        for (i in 0 until sorted.size - 1) {
            val a = sorted[i]
            val b = sorted[i + 1]
            if (localMs in a.offsetMs..b.offsetMs) {
                val span = (b.offsetMs - a.offsetMs).coerceAtLeast(1L).toFloat()
                val t = ((localMs - a.offsetMs).toFloat() / span).coerceIn(0f, 1f)
                return floatArrayOf(
                    a.x + (b.x - a.x) * t,
                    a.y + (b.y - a.y) * t,
                    a.scale + (b.scale - a.scale) * t,
                    a.rotationDeg + (b.rotationDeg - a.rotationDeg) * t
                )
            }
        }
        return floatArrayOf(defaultX, defaultY, defaultScale, defaultRot)
    }

    private fun drawOverlayLayer(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        bmp: Bitmap,
        layer: OverlayLayer,
        localMs: Long = 0L
    ) {
        if (bmp.isRecycled) return
        val kf = interpolateKeyframes(layer.keyframes, localMs, layer.x, layer.y, layer.scale, layer.rotationDeg)
        val kx = kf[0].takeIf { it.isFinite() } ?: 0.5f
        val ky = kf[1].takeIf { it.isFinite() } ?: 0.5f
        val kScale = kf[2].takeIf { it.isFinite() }?.coerceIn(0.15f, 2.0f) ?: 0.55f
        val kRot = kf[3].takeIf { it.isFinite() } ?: 0f
        val bw = bmp.width.toFloat().coerceAtLeast(1f)
        val bh = bmp.height.toFloat().coerceAtLeast(1f)
        val targetW = cw * kScale
        val s = (targetW / bw).takeIf { it.isFinite() && it > 0f } ?: return

        drawMatrix.reset()
        drawMatrix.postTranslate(-bw / 2f, -bh / 2f)
        drawMatrix.postScale(if (layer.flipH) -s else s, s)
        drawMatrix.postRotate(kRot)
        drawMatrix.postTranslate(cw * kx, ch * ky)

        paint.reset()
        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        paint.alpha = ((layer.opacity.takeIf { it.isFinite() } ?: 1f).coerceIn(0f, 1f) * 255).toInt()
        paint.xfermode = when (layer.blendMode) {
            OverlayBlendMode.NORMAL -> null
            OverlayBlendMode.SCREEN -> PorterDuffXfermode(PorterDuff.Mode.SCREEN)
            OverlayBlendMode.MULTIPLY -> PorterDuffXfermode(PorterDuff.Mode.MULTIPLY)
            OverlayBlendMode.OVERLAY -> PorterDuffXfermode(PorterDuff.Mode.OVERLAY)
            OverlayBlendMode.DARKEN -> PorterDuffXfermode(PorterDuff.Mode.DARKEN)
            OverlayBlendMode.LIGHTEN -> PorterDuffXfermode(PorterDuff.Mode.LIGHTEN)
        }
        canvas.drawBitmap(bmp, drawMatrix, paint)
        paint.xfermode = null
        paint.alpha = 255
    }

    private fun drawEffectLayer(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        fx: EffectLayer,
        backingBitmap: Bitmap?
    ) {
        val intensity = fx.intensity.coerceIn(0.1f, 1f)
        val cx = cw * fx.x
        val cy = ch * fx.y
        val rw = cw * fx.widthFrac.coerceIn(0.15f, 1f)
        val rh = ch * fx.heightFrac.coerceIn(0.15f, 1f)
        val left = (cx - rw / 2f).roundToInt().coerceIn(0, cw - 2)
        val top = (cy - rh / 2f).roundToInt().coerceIn(0, ch - 2)
        val right = (cx + rw / 2f).roundToInt().coerceIn(left + 2, cw)
        val bottom = (cy + rh / 2f).roundToInt().coerceIn(top + 2, ch)

        when (fx.type) {
            EffectType.BLUR, EffectType.PIXELATE -> {
                if (backingBitmap != null && !backingBitmap.isRecycled) {
                    val regW = right - left
                    val regH = bottom - top
                    val factor = if (fx.type == EffectType.BLUR) {
                        (0.03f + (1f - intensity) * 0.14f)
                    } else {
                        (0.015f + (1f - intensity) * 0.06f)
                    }
                    val smallW = (regW * factor).toInt().coerceIn(3, 64)
                    val smallH = (regH * factor).toInt().coerceIn(3, 64)
                    val small = Bitmap.createBitmap(smallW, smallH, Bitmap.Config.ARGB_8888)
                    val smallCanvas = Canvas(small)
                    tempSrcRect.set(left, top, right, bottom)
                    tempDstRect.set(0, 0, smallW, smallH)
                    fxPaint.isFilterBitmap = fx.type == EffectType.BLUR
                    fxPaint.shader = null
                    fxPaint.alpha = 255
                    smallCanvas.drawBitmap(backingBitmap, tempSrcRect, tempDstRect, fxPaint)

                    // Re-draw downscaled region over the canvas (smooth blur or crisp pixelate blocks)
                    fxPaint.isFilterBitmap = fx.type == EffectType.BLUR
                    canvas.save()
                    tempRectF.set(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
                    val radius = if (fx.type == EffectType.BLUR) 16f else 4f
                    strokePath.reset()
                    strokePath.addRoundRect(tempRectF, radius, radius, Path.Direction.CW)
                    canvas.clipPath(strokePath)
                    canvas.drawBitmap(small, null, tempRectF, fxPaint)
                    canvas.restore()
                    small.recycle()
                }
            }
            EffectType.VIGNETTE -> {
                val radius = max(cw, ch) * (0.95f - intensity * 0.25f)
                fxPaint.shader = RadialGradient(
                    cw / 2f, ch / 2f, radius.coerceAtLeast(10f),
                    intArrayOf(Color.TRANSPARENT, Color.argb((intensity * 210).toInt(), 0, 0, 0)),
                    floatArrayOf(0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
                fxPaint.alpha = 255
                canvas.drawRect(0f, 0f, cw.toFloat(), ch.toFloat(), fxPaint)
                fxPaint.shader = null
            }
            EffectType.WARM_GLOW -> {
                val r = max(rw, rh) * 0.7f
                fxPaint.shader = RadialGradient(
                    cx, cy, r.coerceAtLeast(10f),
                    intArrayOf(
                        Color.argb((intensity * 115).toInt(), 255, 175, 80),
                        Color.TRANSPARENT
                    ),
                    floatArrayOf(0f, 1f),
                    Shader.TileMode.CLAMP
                )
                fxPaint.alpha = 255
                canvas.drawCircle(cx, cy, r, fxPaint)
                fxPaint.shader = null
            }
        }
    }

    private fun drawHandwritingStroke(
        canvas: Canvas,
        cw: Int,
        ch: Int,
        stroke: HandwritingStroke
    ) {
        strokePath.reset()
        val first = stroke.points[0]
        strokePath.moveTo(first.x * cw, first.y * ch)
        for (i in 1 until stroke.points.size) {
            val prev = stroke.points[i - 1]
            val cur = stroke.points[i]
            val midX = (prev.x + cur.x) * 0.5f * cw
            val midY = (prev.y + cur.y) * 0.5f * ch
            strokePath.quadTo(prev.x * cw, prev.y * ch, midX, midY)
        }
        val last = stroke.points.last()
        strokePath.lineTo(last.x * cw, last.y * ch)

        strokePaint.color = stroke.colorHex
        strokePaint.strokeWidth = (stroke.brushWidth * (min(cw, ch) / 480f)).coerceAtLeast(2f)
        canvas.drawPath(strokePath, strokePaint)
    }

    private data class AnimValues(
        val alpha: Float,
        val scaleMul: Float,
        val txFrac: Float = 0f,
        val tyFrac: Float = 0f,
        val rotOffset: Float = 0f
    )

    private fun computeAnimValues(
        animation: TextAnimation,
        localMs: Long,
        durationMs: Long
    ): AnimValues {
        val inDur = min(380L, durationMs / 3L).coerceAtLeast(1L)
        val outDur = min(280L, durationMs / 4L).coerceAtLeast(1L)
        val inP = (localMs.toFloat() / inDur).coerceIn(0f, 1f)
        val outP = ((durationMs - localMs).toFloat() / outDur).coerceIn(0f, 1f)
        return when (animation) {
            TextAnimation.NONE -> AnimValues(1f, 1f)
            TextAnimation.FADE -> AnimValues(min(inP, outP), 1f)
            TextAnimation.POP -> {
                val popScale = if (inP < 0.7f) {
                    0.4f + (inP / 0.7f) * 0.72f
                } else {
                    1.12f - ((inP - 0.7f) / 0.3f) * 0.12f
                }
                AnimValues(min(inP * 2f, outP).coerceIn(0f, 1f), popScale)
            }
            TextAnimation.SLIDE_UP -> {
                val ease = 1f - (1f - inP) * (1f - inP)
                AnimValues(min(inP, outP), 1f, tyFrac = (1f - ease) * 0.09f)
            }
            TextAnimation.SLIDE_LEFT -> {
                val ease = 1f - (1f - inP) * (1f - inP)
                AnimValues(min(inP, outP), 1f, txFrac = (1f - ease) * 0.18f)
            }
            TextAnimation.SPIN_IN -> {
                val ease = 1f - (1f - inP) * (1f - inP)
                AnimValues(min(inP * 1.5f, outP).coerceIn(0f, 1f), 0.35f + ease * 0.65f, rotOffset = (1f - ease) * -180f)
            }
            TextAnimation.PULSE -> {
                val wave = 1f + kotlin.math.sin((localMs / 240.0)).toFloat() * 0.07f
                AnimValues(min(inP, outP), wave)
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
        val localMs = (timeMs - sticker.startMs).coerceAtLeast(0L)
        val anim = computeAnimValues(sticker.animation, localMs, sticker.durationMs)
        val kf = interpolateKeyframes(sticker.keyframes, localMs, sticker.x, sticker.y, sticker.scale, sticker.rotationDeg)
        val baseSize = min(cw, ch) * 0.14f * kf[2].coerceIn(0.25f, 3.5f) * anim.scaleMul
        stickerPaint.textSize = baseSize
        stickerPaint.alpha = (sticker.opacity.coerceIn(0f, 1f) * anim.alpha * 255).toInt()
        val fm = stickerPaint.fontMetrics
        val baseline = -(fm.ascent + fm.descent) / 2f
        canvas.save()
        canvas.translate(cw * (kf[0] + anim.txFrac), ch * (kf[1] + anim.tyFrac))
        canvas.rotate(kf[3] + anim.rotOffset)
        if (sticker.flipH) canvas.scale(-1f, 1f)
        canvas.drawText(sticker.emoji, 0f, baseline, stickerPaint)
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
        val localMs = (timeMs - layer.startMs).coerceAtLeast(0L)
        val anim = computeAnimValues(layer.animation, localMs, layer.durationMs)
        val kf = interpolateKeyframes(layer.keyframes, localMs, layer.x, layer.y, layer.scale, layer.rotationDeg)
        val basePx = min(cw, ch) * 0.068f * kf[2].coerceIn(0.4f, 3f) * anim.scaleMul
        val maxTextW = (cw * 0.86f).toInt().coerceAtLeast(60)
        // Quantize font bucket slightly during animation so StaticLayouts are reused across frames
        val bucketPx = basePx.roundToInt().coerceAtLeast(8)
        val key = TextLayoutKey(
            id = layer.id,
            text = layer.text,
            fontStyle = layer.fontStyle,
            textColorHex = layer.textColorHex,
            strokeColorHex = layer.strokeColorHex,
            strokeWidth = layer.strokeWidth,
            basePxBucket = bucketPx,
            maxTextW = maxTextW
        )

        val cached = textLayoutCache[key] ?: buildTextLayout(layer, bucketPx.toFloat(), maxTextW).also {
            if (textLayoutCache.size > 48) textLayoutCache.clear()
            textLayoutCache[key] = it
        }

        val alphaInt = (anim.alpha * 255).toInt().coerceIn(0, 255)
        cached.layout.paint.alpha = (Color.alpha(layer.textColorHex) * alphaInt) / 255
        cached.strokeLayout?.paint?.alpha = alphaInt

        canvas.save()
        canvas.translate(cw * (kf[0] + anim.txFrac), ch * (kf[1] + anim.tyFrac))
        canvas.rotate(kf[3] + anim.rotOffset)

        if (Color.alpha(layer.bgColorHex) > 0) {
            val padX = basePx * 0.45f
            val padY = basePx * 0.25f
            tempRectF.set(
                -cached.textWidth / 2f - padX,
                -cached.textHeight / 2f - padY,
                cached.textWidth / 2f + padX,
                cached.textHeight / 2f + padY
            )
            bgPaint.color = layer.bgColorHex
            bgPaint.alpha = (Color.alpha(layer.bgColorHex) * anim.alpha).toInt().coerceIn(0, 255)
            canvas.drawRoundRect(tempRectF, basePx * 0.25f, basePx * 0.25f, bgPaint)
        }

        canvas.translate(-maxTextW / 2f, -cached.textHeight / 2f)
        cached.strokeLayout?.draw(canvas)
        cached.layout.draw(canvas)
        canvas.restore()
    }

    private fun buildTextLayout(layer: TextLayer, basePx: Float, maxTextW: Int): CachedTextLayout {
        val typeface = when (layer.fontStyle) {
            TextFontStyle.MODERN -> Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            TextFontStyle.BOLD -> Typeface.create(Typeface.DEFAULT_BOLD, Typeface.BOLD)
            TextFontStyle.SERIF -> Typeface.create(Typeface.SERIF, Typeface.BOLD)
            TextFontStyle.MONO -> Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = basePx
            this.typeface = typeface
            color = layer.textColorHex
        }
        val layout = StaticLayout.Builder.obtain(layer.text, 0, layer.text.length, tp, maxTextW)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setIncludePad(false)
            .build()

        var textW = 0f
        for (i in 0 until layout.lineCount) {
            textW = max(textW, layout.getLineWidth(i))
        }
        val strokeLayout = if (layer.strokeWidth > 0f) {
            val strokeTp = TextPaint(tp).apply {
                style = Paint.Style.STROKE
                strokeWidth = layer.strokeWidth * (basePx / 48f).coerceAtLeast(1.5f)
                strokeJoin = Paint.Join.ROUND
                color = layer.strokeColorHex
            }
            StaticLayout.Builder.obtain(layer.text, 0, layer.text.length, strokeTp, maxTextW)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setIncludePad(false)
                .build()
        } else null

        return CachedTextLayout(layout, strokeLayout, textW, layout.height.toFloat())
    }

    private fun drawWatermarkCached(canvas: Canvas, cw: Int, ch: Int) {
        val sizeKey = (cw.toLong() shl 32) or (ch.toLong() and 0xFFFFFFFFL)
        val unit = min(cw, ch)
        val margin = unit * 0.032f

        val bmp = watermarkBitmap?.takeIf { !it.isRecycled && watermarkKey == sizeKey } ?: run {
            val label = "YT Video Editor"
            val textSize = (unit * 0.032f).coerceAtLeast(12f)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(235, 255, 255, 255)
                this.textSize = textSize
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val padH = textSize * 0.65f
            val padV = textSize * 0.35f
            val dotR = textSize * 0.22f
            val textW = textPaint.measureText(label)
            val boxW = (textW + padH * 2f + dotR * 3.2f).roundToInt().coerceAtLeast(40)
            val boxH = (textSize + padV * 2f).roundToInt().coerceAtLeast(16)
            val borderW = (unit * 0.002f).coerceAtLeast(1f)

            val created = Bitmap.createBitmap(boxW + 4, boxH + 4, Bitmap.Config.ARGB_8888)
            val c = Canvas(created)
            val rect = RectF(2f, 2f, boxW + 2f, boxH + 2f)

            val wmBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(145, 10, 12, 16) }
            val wmBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = borderW
                color = Color.argb(120, 255, 255, 255)
            }
            c.drawRoundRect(rect, boxH / 2f, boxH / 2f, wmBg)
            c.drawRoundRect(rect, boxH / 2f, boxH / 2f, wmBorder)

            val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    rect.left, rect.top, rect.left + dotR * 2f, rect.bottom,
                    Color.rgb(255, 64, 58), Color.rgb(0, 229, 184), Shader.TileMode.CLAMP
                )
            }
            c.drawCircle(rect.left + padH + dotR, rect.centerY(), dotR, dotPaint)

            val fm = textPaint.fontMetrics
            val baseline = rect.centerY() - (fm.ascent + fm.descent) / 2f
            c.drawText(label, rect.left + padH + dotR * 3.2f, baseline, textPaint)

            watermarkBitmap?.let { old -> if (!old.isRecycled) old.recycle() }
            watermarkBitmap = created
            watermarkKey = sizeKey
            created
        }

        paint.reset()
        paint.isAntiAlias = true
        paint.isFilterBitmap = true
        canvas.drawBitmap(bmp, cw - margin - bmp.width, ch - margin - bmp.height, paint)
    }
}
