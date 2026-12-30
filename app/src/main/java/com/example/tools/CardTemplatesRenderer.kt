package com.example.tools

import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

data class RichWeddingCardData(
    val title: String,
    val brideName: String,
    val groomName: String,
    val dateText: String,
    val timeText: String,
    val venue: String,
    val message: String,
    val eventsText: String,
    val hostFamily: String,
    val rsvpContact: String,
    val themeIndex: Int, // 0..5
    val photoMode: Int = 0, // 0=Separate Bride & Groom, 1=Single Couple Photo
    val bridePhoto: Bitmap? = null,
    val groomPhoto: Bitmap? = null,
    val couplePhoto: Bitmap? = null
)

data class RichResumeData(
    val fullName: String,
    val role: String,
    val phone: String,
    val email: String,
    val address: String,
    val summary: String,
    val education: String,
    val experience: String,
    val skills: String,
    val languages: String,
    val accentColor: Int,
    val templateIndex: Int = 0, // 0=Modern Sidebar, 1=Executive Band, 2=Minimal Clean
    val photo: Bitmap? = null
)

data class RichInvoiceData(
    val heading: String,
    val businessName: String,
    val businessAddress: String,
    val gstin: String,
    val invoiceNo: String,
    val dateStr: String,
    val customerName: String,
    val customerPhone: String,
    val items: List<InvoiceLineItem>,
    val gstPct: Double,
    val discountPct: Double,
    val splitCgstSgst: Boolean,
    val currencySymbol: String,
    val statusLabel: String, // PAID / PENDING / ESTIMATE / NONE
    val upiOrBank: String,
    val notes: String,
    val logo: Bitmap? = null
)

data class RichIdCardData(
    val orgName: String,
    val fullName: String,
    val role: String,
    val idNumber: String,
    val dept: String,
    val bloodGroup: String,
    val phone: String,
    val validThru: String,
    val footerNote: String,
    val themeIndex: Int,
    val photo: Bitmap? = null,
    val logo: Bitmap? = null
)

data class RichBioData(
    val heading: String,
    val fullName: String,
    val subtitle: String,
    val personalLines: String,
    val educationLines: String,
    val familyLines: String,
    val contactLines: String,
    val themeIndex: Int,
    val photo: Bitmap? = null
)

data class RichCertificateData(
    val heading: String,
    val subtitleLabel: String,
    val recipientName: String,
    val reasonBody: String,
    val dateText: String,
    val issuerName: String,
    val issuerTitle: String,
    val themeIndex: Int,
    val logo: Bitmap? = null
)

data class RichBusinessCardData(
    val fullName: String,
    val role: String,
    val companyName: String,
    val phone: String,
    val email: String,
    val website: String,
    val address: String,
    val themeIndex: Int,
    val logo: Bitmap? = null
)

data class RichSalarySlipData(
    val companyName: String,
    val companyAddress: String,
    val monthYear: String,
    val empName: String,
    val empId: String,
    val designation: String,
    val department: String,
    val basicPay: Double,
    val hra: Double,
    val allowance: Double,
    val bonus: Double,
    val pfDeduction: Double,
    val taxDeduction: Double,
    val otherDeduction: Double,
    val logo: Bitmap? = null
)

data class RichRentReceiptData(
    val receiptNo: String,
    val dateText: String,
    val amount: Double,
    val tenantName: String,
    val landlordName: String,
    val landlordPan: String,
    val periodText: String,
    val propertyAddress: String,
    val paymentMode: String
)

data class RichOccasionCardData(
    val heading: String,
    val mainTitle: String,
    val subtitle: String,
    val details: String,
    val footer: String,
    val themeIndex: Int,
    val isInvitation: Boolean,
    val photo: Bitmap? = null
)

/**
 * High-craft canonical-space Canvas renderers.
 *
 * Every renderer draws onto a fixed virtual coordinate space (e.g. 1080x1520) scaled uniformly
 * into the requested output Bitmap size. This guarantees pixel-identical WYSIWYG previews and
 * HD exports with zero overflow, clipping, or overlapping text.
 */
object CardTemplatesRenderer {

    private const val WATERMARK_TEXT = "Made with YT Video Editor"

    private fun isUsable(bmp: Bitmap?): Boolean =
        bmp != null && !bmp.isRecycled && bmp.width > 0 && bmp.height > 0

    private fun createScaledCanvas(outW: Int, outH: Int, refW: Float, refH: Float): Pair<Bitmap, Canvas> {
        val safeW = outW.coerceAtLeast(160)
        val safeH = outH.coerceAtLeast(160)
        val bmp = Bitmap.createBitmap(safeW, safeH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.scale(safeW / refW, safeH / refH)
        return bmp to canvas
    }

    private fun fitTextSize(
        paint: Paint,
        text: String,
        maxWidth: Float,
        preferredSize: Float,
        minSize: Float
    ): Float {
        if (text.isEmpty()) return preferredSize
        var size = preferredSize
        paint.textSize = size
        while (size > minSize && paint.measureText(text) > maxWidth) {
            size -= 1.5f
            paint.textSize = size
        }
        return size
    }

    private fun drawFittedSingleLine(
        canvas: Canvas,
        text: String,
        x: Float,
        baselineY: Float,
        maxWidth: Float,
        paint: Paint,
        preferredSize: Float,
        minSize: Float = 16f
    ) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val oldAlign = paint.textAlign
        fitTextSize(paint, clean, maxWidth, preferredSize, minSize)
        var drawText = clean
        if (paint.measureText(drawText) > maxWidth) {
            while (drawText.length > 3 && paint.measureText("$drawText…") > maxWidth) {
                drawText = drawText.dropLast(1)
            }
            drawText = "$drawText…"
        }
        canvas.drawText(drawText, x, baselineY, paint)
        paint.textAlign = oldAlign
    }

    private fun drawWrappedCentered(
        canvas: Canvas,
        text: String,
        cx: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineMult: Float = 1.18f,
        maxLines: Int = 8
    ): Float {
        val clean = text.trim()
        if (clean.isEmpty()) return 0f
        val tp = TextPaint(paint).apply { textAlign = Paint.Align.LEFT }
        val w = maxWidth.toInt().coerceAtLeast(80)
        val layout = StaticLayout.Builder.obtain(clean, 0, clean.length, tp, w)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(2f, lineMult)
            .setMaxLines(maxLines)
            .build()
        canvas.save()
        canvas.translate(cx - w / 2f, startY)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    private fun drawWrappedLeft(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint,
        lineMult: Float = 1.18f,
        maxLines: Int = 20
    ): Float {
        val clean = text.trim()
        if (clean.isEmpty()) return 0f
        val tp = TextPaint(paint).apply { textAlign = Paint.Align.LEFT }
        val w = maxWidth.toInt().coerceAtLeast(80)
        val layout = StaticLayout.Builder.obtain(clean, 0, clean.length, tp, w)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, lineMult)
            .setMaxLines(maxLines)
            .build()
        canvas.save()
        canvas.translate(x, startY)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    private fun drawBitmapCoverInPath(canvas: Canvas, bmp: Bitmap, path: Path, dst: RectF) {
        if (!isUsable(bmp)) return
        val shader = BitmapShader(bmp, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
        val scale = max(dst.width() / bmp.width.toFloat(), dst.height() / bmp.height.toFloat())
        val dx = dst.left + (dst.width() - bmp.width * scale) / 2f
        val dy = dst.top + (dst.height() - bmp.height * scale) / 2f
        val m = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        shader.setLocalMatrix(m)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply { this.shader = shader }
        canvas.drawPath(path, paint)
    }

    private fun drawCircularPhoto(
        canvas: Canvas,
        bmp: Bitmap?,
        cx: Float,
        cy: Float,
        radius: Float,
        ringColor: Int,
        ringWidth: Float,
        placeholderBg: Int,
        placeholderLabel: String = ""
    ) {
        val dst = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        val circlePath = Path().apply { addCircle(cx, cy, radius, Path.Direction.CW) }
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = placeholderBg }
        canvas.drawCircle(cx, cy, radius, bgPaint)

        if (isUsable(bmp)) {
            drawBitmapCoverInPath(canvas, bmp!!, circlePath, dst)
        } else if (placeholderLabel.isNotEmpty()) {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ringColor
                alpha = 215
                textAlign = Paint.Align.CENTER
                textSize = radius * 0.28f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            canvas.drawText(placeholderLabel, cx, cy + radius * 0.1f, tp)
        }

        val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = ringColor
            strokeWidth = ringWidth
        }
        canvas.drawCircle(cx, cy, radius, ring)
        ring.strokeWidth = (ringWidth * 0.35f).coerceAtLeast(1.5f)
        ring.alpha = 180
        canvas.drawCircle(cx, cy, radius + ringWidth * 0.9f, ring)
    }

    private fun drawRoundedPhoto(
        canvas: Canvas,
        bmp: Bitmap?,
        rect: RectF,
        cornerRadius: Float,
        ringColor: Int,
        ringWidth: Float,
        placeholderBg: Int,
        placeholderLabel: String = "PHOTO"
    ) {
        val path = Path().apply { addRoundRect(rect, cornerRadius, cornerRadius, Path.Direction.CW) }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = placeholderBg })
        if (isUsable(bmp)) {
            drawBitmapCoverInPath(canvas, bmp!!, path, rect)
        } else {
            val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ringColor
                alpha = 190
                textAlign = Paint.Align.CENTER
                textSize = min(rect.width(), rect.height()) * 0.14f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            canvas.drawText(placeholderLabel, rect.centerX(), rect.centerY() + tp.textSize * 0.32f, tp)
        }
        canvas.drawPath(
            path,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = ringColor
                strokeWidth = ringWidth
            }
        )
    }

    private fun drawArchPhoto(
        canvas: Canvas,
        bmp: Bitmap?,
        cx: Float,
        top: Float,
        width: Float,
        height: Float,
        ringColor: Int,
        placeholderBg: Int
    ) {
        val left = cx - width / 2f
        val right = cx + width / 2f
        val bottom = top + height
        val archRadius = width / 2f
        val path = Path().apply {
            moveTo(left, bottom)
            lineTo(left, top + archRadius)
            arcTo(RectF(left, top, right, top + width), 180f, 180f, false)
            lineTo(right, bottom)
            close()
        }
        canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = placeholderBg })
        if (isUsable(bmp)) {
            drawBitmapCoverInPath(canvas, bmp!!, path, RectF(left, top, right, bottom))
        }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = ringColor
            strokeWidth = 7f
        }
        canvas.drawPath(path, stroke)
        stroke.strokeWidth = 2.5f
        stroke.alpha = 175
        val outer = Path().apply {
            val pad = 12f
            moveTo(left - pad, bottom + pad)
            lineTo(left - pad, top + archRadius)
            arcTo(RectF(left - pad, top - pad, right + pad, top + width + pad), 180f, 180f, false)
            lineTo(right + pad, bottom + pad)
            close()
        }
        canvas.drawPath(outer, stroke)
    }

    private fun drawMandala(canvas: Canvas, cx: Float, cy: Float, radius: Float, color: Int, alpha: Int, petals: Int = 12) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.alpha = alpha
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
        }
        canvas.drawCircle(cx, cy, radius, p)
        canvas.drawCircle(cx, cy, radius * 0.72f, p)
        canvas.drawCircle(cx, cy, radius * 0.42f, p)
        val petalPath = Path()
        for (i in 0 until petals) {
            val a = i * (2.0 * PI / petals)
            val x1 = cx + (cos(a) * radius * 0.42f).toFloat()
            val y1 = cy + (sin(a) * radius * 0.42f).toFloat()
            val xTip = cx + (cos(a) * radius * 0.98f).toFloat()
            val yTip = cy + (sin(a) * radius * 0.98f).toFloat()
            val aL = a - (PI / petals) * 0.6
            val aR = a + (PI / petals) * 0.6
            val xL = cx + (cos(aL) * radius * 0.72f).toFloat()
            val yL = cy + (sin(aL) * radius * 0.72f).toFloat()
            val xR = cx + (cos(aR) * radius * 0.72f).toFloat()
            val yR = cy + (sin(aR) * radius * 0.72f).toFloat()
            petalPath.reset()
            petalPath.moveTo(x1, y1)
            petalPath.quadTo(xL, yL, xTip, yTip)
            petalPath.quadTo(xR, yR, x1, y1)
            canvas.drawPath(petalPath, p)
        }
    }

    private fun drawCornerFlourish(canvas: Canvas, x: Float, y: Float, scaleX: Float, scaleY: Float, color: Int) {
        canvas.save()
        canvas.translate(x, y)
        canvas.scale(scaleX, scaleY)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
            strokeCap = Paint.Cap.ROUND
        }
        val path = Path().apply {
            moveTo(0f, 88f)
            lineTo(0f, 18f)
            quadTo(0f, 0f, 18f, 0f)
            lineTo(88f, 0f)
        }
        canvas.drawPath(path, p)
        p.strokeWidth = 2.5f
        val swirl = Path().apply {
            moveTo(14f, 64f)
            cubicTo(14f, 26f, 26f, 14f, 64f, 14f)
        }
        canvas.drawPath(swirl, p)
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        canvas.drawCircle(18f, 18f, 6.5f, fill)
        // Small corner petal diamond
        val dPath = Path().apply {
            moveTo(34f, 34f)
            lineTo(44f, 26f)
            lineTo(54f, 34f)
            lineTo(44f, 42f)
            close()
        }
        fill.alpha = 200
        canvas.drawPath(dPath, fill)
        canvas.restore()
    }

    private fun drawGoldDivider(canvas: Canvas, cx: Float, y: Float, halfW: Float, color: Int) {
        val line = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = 2.5f
            alpha = 210
        }
        canvas.drawLine(cx - halfW, y, cx - 22f, y, line)
        canvas.drawLine(cx + 22f, y, cx + halfW, y, line)
        val diamond = Path().apply {
            moveTo(cx, y - 9f)
            lineTo(cx + 10f, y)
            lineTo(cx, y + 9f)
            lineTo(cx - 10f, y)
            close()
        }
        canvas.drawPath(diamond, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun drawInterlockingRings(canvas: Canvas, cx: Float, cy: Float, color: Int) {
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 5.5f
        }
        canvas.drawCircle(cx - 24f, cy, 32f, p)
        canvas.drawCircle(cx + 24f, cy, 32f, p)
        val gem = Path().apply {
            moveTo(cx, cy - 42f)
            lineTo(cx + 11f, cy - 28f)
            lineTo(cx, cy - 16f)
            lineTo(cx - 11f, cy - 28f)
            close()
        }
        canvas.drawPath(gem, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun drawWatermarkBadge(canvas: Canvas, refW: Float, refH: Float, showWatermark: Boolean) {
        if (!showWatermark) return
        val fontSize = (min(refW, refH) * 0.025f).coerceIn(18f, 26f)
        val tp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = fontSize
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val tw = tp.measureText(WATERMARK_TEXT)
        val padH = fontSize * 0.9f
        val padV = fontSize * 0.45f
        val pillW = tw + padH * 2f
        val pillH = fontSize + padV * 2f
        val right = refW - 28f
        val bottom = refH - 22f
        val rect = RectF(right - pillW, bottom - pillH, right, bottom)
        canvas.drawRoundRect(
            rect,
            pillH / 2f,
            pillH / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(175, 14, 16, 22) }
        )
        canvas.drawRoundRect(
            rect,
            pillH / 2f,
            pillH / 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 2f
                color = Color.argb(150, 255, 214, 0)
            }
        )
        val baseline = rect.centerY() - (tp.descent() + tp.ascent()) / 2f
        canvas.drawText(WATERMARK_TEXT, rect.centerX(), baseline, tp)
    }

    // ==================== 1. ORNATE WEDDING CARD (1080 × 1520) ====================

    private data class WeddingPalette(
        val bgTop: Int, val bgBot: Int, val accent: Int, val accentSoft: Int,
        val textMain: Int, val textSub: Int, val panelBg: Int, val isLight: Boolean
    )

    private fun weddingPalette(idx: Int): WeddingPalette = when (idx.coerceIn(0, 5)) {
        1 -> WeddingPalette(0xFF6B0F1A.toInt(), 0xFF28030A.toInt(), 0xFFFFD56B.toInt(), 0xFFF3B88C.toInt(), 0xFFFFF8EE.toInt(), 0xFFF5D4B8.toInt(), Color.argb(100, 120, 20, 35), false)
        2 -> WeddingPalette(0xFF0A4234.toInt(), 0xFF031B15.toInt(), 0xFFF2C94C.toInt(), 0xFFAEE2CE.toInt(), 0xFFF5FFF9.toInt(), 0xFFCBECE0.toInt(), Color.argb(110, 8, 82, 62), false)
        3 -> WeddingPalette(0xFFFFFCF3.toInt(), 0xFFF4E6CC.toInt(), 0xFFA67222.toInt(), 0xFFC99A49.toInt(), 0xFF3A2311.toInt(), 0xFF6A4A29.toInt(), Color.argb(145, 255, 255, 255), true)
        4 -> WeddingPalette(0xFF0D1B3E.toInt(), 0xFF050B1C.toInt(), 0xFFF5C97B.toInt(), 0xFF9FB9E8.toInt(), 0xFFF8FAFF.toInt(), 0xFFD5E1F8.toInt(), Color.argb(105, 18, 38, 84), false)
        5 -> WeddingPalette(0xFFFFF0EB.toInt(), 0xFFFAD8CD.toInt(), 0xFFB84C5B.toInt(), 0xFFD98476.toInt(), 0xFF471C24.toInt(), 0xFF7B3D47.toInt(), Color.argb(150, 255, 252, 249), true)
        else -> WeddingPalette(0xFF241336.toInt(), 0xFF0C0716.toInt(), 0xFFF5C84C.toInt(), 0xFFE8C88A.toInt(), 0xFFFFFAEE.toInt(), 0xFFE9D8B4.toInt(), Color.argb(105, 48, 28, 72), false)
    }

    fun renderWeddingCard(
        data: RichWeddingCardData,
        outW: Int = 1080,
        outH: Int = 1520,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 1520f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        val pal = weddingPalette(data.themeIndex)

        // Rich gradient + soft radial glow background
        c.drawRect(0f, 0f, refW, refH, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, refH, pal.bgTop, pal.bgBot, Shader.TileMode.CLAMP)
        })
        c.drawCircle(refW / 2f, refH * 0.36f, 520f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                refW / 2f, refH * 0.36f, 520f,
                Color.argb(if (pal.isLight) 45 else 38, Color.red(pal.accent), Color.green(pal.accent), Color.blue(pal.accent)),
                Color.TRANSPARENT, Shader.TileMode.CLAMP
            )
        })

        // Subtle watermarked mandala behind top crest & bottom
        drawMandala(c, refW / 2f, 225f, 200f, pal.accent, if (pal.isLight) 38 else 28, petals = 16)
        drawMandala(c, refW / 2f, refH - 190f, 160f, pal.accent, if (pal.isLight) 32 else 22, petals = 12)

        // Delicate bokeh dots
        val dotP = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.accent }
        listOf(
            Triple(140f, 220f, 6f), Triple(940f, 240f, 8f), Triple(190f, 520f, 5f),
            Triple(910f, 580f, 6f), Triple(160f, 920f, 7f), Triple(920f, 960f, 5f),
            Triple(210f, 1280f, 6f), Triple(890f, 1260f, 7f)
        ).forEachIndexed { i, (dx, dy, r) ->
            dotP.alpha = if (i % 2 == 0) 95 else 55
            c.drawCircle(dx, dy, r, dotP)
        }

        // Outer ornate double borders + corner flourishes
        val borderP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = pal.accent
            strokeWidth = 7f
        }
        c.drawRoundRect(RectF(36f, 36f, refW - 36f, refH - 36f), 42f, 42f, borderP)
        borderP.strokeWidth = 2.5f
        borderP.alpha = 210
        c.drawRoundRect(RectF(56f, 56f, refW - 56f, refH - 56f), 32f, 32f, borderP)

        drawCornerFlourish(c, 68f, 68f, 1f, 1f, pal.accent)
        drawCornerFlourish(c, refW - 68f, 68f, -1f, 1f, pal.accent)
        drawCornerFlourish(c, 68f, refH - 68f, 1f, -1f, pal.accent)
        drawCornerFlourish(c, refW - 68f, refH - 68f, -1f, -1f, pal.accent)

        // Dynamic vertical cursor — GUARANTEED zero overlap!
        val safeW = refW - 180f
        var y = 138f

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }

        // Auspicious top header
        p.color = pal.accent
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        p.textSize = 28f
        c.drawText("✦  SHUBH VIVAH  ✦", refW / 2f, y, p)
        y += 52f

        // Card Heading
        p.color = pal.accent
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.title.ifBlank { "WEDDING INVITATION" }.uppercase(Locale.US), refW / 2f, y, safeW, p, 44f, 24f)
        y += 28f
        drawGoldDivider(c, refW / 2f, y, 240f, pal.accent)
        y += 38f

        // Photos Section (Couple Arch OR Bride + Groom Circles OR Interlocking Rings!)
        val hasCouple = data.photoMode == 1 && isUsable(data.couplePhoto)
        val hasAnySingle = isUsable(data.bridePhoto) || isUsable(data.groomPhoto)
        when {
            hasCouple -> {
                drawArchPhoto(c, data.couplePhoto, refW / 2f, y, 300f, 340f, pal.accent, pal.panelBg)
                y += 374f
            }
            hasAnySingle || data.photoMode == 0 -> {
                val r = 104f
                val gap = 165f
                drawCircularPhoto(c, data.bridePhoto, refW / 2f - gap, y + r + 8f, r, pal.accent, 6f, pal.panelBg, "BRIDE")
                drawCircularPhoto(c, data.groomPhoto, refW / 2f + gap, y + r + 8f, r, pal.accent, 6f, pal.panelBg, "GROOM")
                // Little golden heart / & medallion in between
                c.drawCircle(refW / 2f, y + r + 8f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.bgTop })
                c.drawCircle(refW / 2f, y + r + 8f, 36f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = pal.accent })
                p.color = pal.accent
                p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
                p.textSize = 42f
                c.drawText("&", refW / 2f, y + r + 22f, p)
                y += r * 2f + 46f
            }
            else -> {
                drawInterlockingRings(c, refW / 2f, y + 48f, pal.accent)
                y += 120f
            }
        }

        // Invitation Message
        p.color = pal.textSub
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        p.textSize = 30f
        y += drawWrappedCentered(c, data.message.ifBlank { "Together with their families, joyfully invite you to celebrate their wedding." }, refW / 2f, y, safeW - 40f, p, 1.2f, 3)
        y += 66f

        // Bride & Groom Names (auto-fitted strictly inside borders!)
        p.color = pal.textMain
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.brideName.ifBlank { "Priya Sharma" }, refW / 2f, y, safeW, p, 78f, 36f)
        y += 56f

        p.color = pal.accent
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        p.textSize = 48f
        c.drawText("&", refW / 2f, y, p)
        y += 72f

        p.color = pal.textMain
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.groomName.ifBlank { "Rahul Verma" }, refW / 2f, y, safeW, p, 78f, 36f)
        y += 38f

        drawGoldDivider(c, refW / 2f, y, 270f, pal.accent)
        y += 34f

        // Save The Date Highlight Box
        val dateBoxTop = y
        val dateBoxRect = RectF(130f, dateBoxTop, refW - 130f, dateBoxTop + 148f)
        c.drawRoundRect(dateBoxRect, 22f, 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = pal.panelBg })
        c.drawRoundRect(dateBoxRect, 22f, 22f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 2.5f; color = pal.accent; alpha = 190
        })
        p.color = pal.accent
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textSize = 24f
        c.drawText("SAVE THE DATE", refW / 2f, dateBoxTop + 40f, p)

        p.color = pal.textMain
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.dateText.ifBlank { "14 February 2027" }, refW / 2f, dateBoxTop + 88f, dateBoxRect.width() - 48f, p, 42f, 22f)

        p.color = pal.textSub
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        drawFittedSingleLine(c, data.timeText.ifBlank { "7:00 PM Onwards" }, refW / 2f, dateBoxTop + 128f, dateBoxRect.width() - 48f, p, 28f, 18f)
        y = dateBoxRect.bottom + 36f

        // Optional Events Schedule
        if (data.eventsText.isNotBlank() && y < 1180f) {
            p.color = pal.accentSoft
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textSize = 24f
            y += drawWrappedCentered(c, data.eventsText, refW / 2f, y, safeW - 20f, p, 1.25f, 2) + 26f
        }

        // Venue
        p.color = pal.accent
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textSize = 24f
        c.drawText("VENUE", refW / 2f, y, p)
        y += 20f
        p.color = pal.textMain
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        p.textSize = 31f
        y += drawWrappedCentered(c, data.venue.ifBlank { "Royal Palace Banquet Hall, New Delhi" }, refW / 2f, y, safeW - 30f, p, 1.2f, 3)

        // Host & RSVP anchored safely inside bottom border above watermark
        val footerY = min(max(y + 42f, 1300f), 1370f)
        p.color = pal.accentSoft
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        drawFittedSingleLine(c, "With Blessings: ${data.hostFamily.ifBlank { "Sharma & Verma Family" }}", refW / 2f, footerY, safeW, p, 28f, 18f)
        if (data.rsvpContact.isNotBlank()) {
            p.color = pal.textSub
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            drawFittedSingleLine(c, "RSVP: ${data.rsvpContact}", refW / 2f, footerY + 38f, safeW, p, 24f, 16f)
        }

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 2. RESUME / CV (1080 × 1520 A4) ====================

    fun renderResume(
        data: RichResumeData,
        outW: Int = 1080,
        outH: Int = 1520,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 1520f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        c.drawColor(Color.WHITE)

        when (data.templateIndex.coerceIn(0, 2)) {
            1 -> drawResumeExecutive(c, refW, refH, data)
            2 -> drawResumeMinimal(c, refW, refH, data)
            else -> drawResumeSidebar(c, refW, refH, data)
        }

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    private fun drawResumeSidebar(c: Canvas, w: Float, h: Float, data: RichResumeData) {
        val sideW = 355f
        c.drawRect(0f, 0f, sideW, h, Paint().apply { color = data.accentColor })

        // Circular Profile Photo
        drawCircularPhoto(
            c, data.photo, sideW / 2f, 165f, 108f, Color.WHITE, 6f,
            Color.argb(65, 255, 255, 255), "PHOTO"
        )

        var sy = 325f
        val sp = Paint(Paint.ANTI_ALIAS_FLAG)
        fun sideHeading(label: String) {
            sp.color = Color.argb(230, 255, 214, 0)
            sp.textSize = 23f
            sp.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(label.uppercase(Locale.US), 36f, sy, sp)
            c.drawLine(36f, sy + 10f, sideW - 36f, sy + 10f, Paint().apply { color = Color.argb(90, 255, 255, 255); strokeWidth = 2f })
            sy += 34f
        }
        fun sideText(text: String) {
            if (text.isBlank()) return
            sp.color = Color.argb(240, 255, 255, 255)
            sp.textSize = 21f
            sp.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            sy += drawWrappedLeft(c, text, 36f, sy, sideW - 72f, sp, 1.25f, 6) + 26f
        }

        sideHeading("Contact")
        val contact = listOf(data.phone, data.email, data.address).filter { it.isNotBlank() }.joinToString("\n")
        sideText(contact.ifBlank { "+91 9876543210\nemail@example.com" })

        if (data.skills.isNotBlank()) {
            sideHeading("Key Skills")
            val chips = data.skills.split(Regex("[,;\n]+")).map { it.trim() }.filter { it.isNotBlank() }.take(12)
            var cx = 36f
            sp.textSize = 19f
            sp.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            chips.forEach { skill ->
                val text = skill.take(22)
                val chipW = min(sp.measureText(text) + 28f, sideW - 72f)
                if (cx + chipW > sideW - 32f) {
                    cx = 36f
                    sy += 46f
                }
                if (sy > h - 180f) return@forEach
                c.drawRoundRect(RectF(cx, sy - 24f, cx + chipW, sy + 12f), 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(55, 255, 255, 255) })
                sp.color = Color.WHITE
                c.drawText(text, cx + 14f, sy, sp)
                cx += chipW + 10f
            }
            sy += 60f
        }

        if (data.languages.isNotBlank() && sy < h - 120f) {
            sideHeading("Languages")
            sideText(data.languages)
        }

        // Right Column
        val rx = sideW + 48f
        val rw = w - rx - 46f
        var ry = 105f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.rgb(18, 22, 32)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.fullName.ifBlank { "Your Full Name" }, rx, ry, rw, p, 56f, 28f)
        ry += 44f
        p.color = data.accentColor
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.role.ifBlank { "Professional Title" }, rx, ry, rw, p, 28f, 18f)
        ry += 22f
        c.drawLine(rx, ry, w - 46f, ry, Paint().apply { color = data.accentColor; strokeWidth = 4f })
        ry += 50f

        fun mainSection(title: String, body: String) {
            if (body.isBlank() || ry > h - 130f) return
            p.color = data.accentColor
            p.textSize = 26f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(title.uppercase(Locale.US), rx, ry, p)
            c.drawLine(rx, ry + 10f, w - 46f, ry + 10f, Paint().apply { color = Color.rgb(220, 226, 236); strokeWidth = 2f })
            ry += 32f
            p.color = Color.rgb(40, 46, 58)
            p.textSize = 23f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            ry += drawWrappedLeft(c, body, rx, ry, rw, p, 1.32f, 14) + 42f
        }

        mainSection("Profile Summary", data.summary)
        mainSection("Work Experience", data.experience)
        mainSection("Education", data.education)
    }

    private fun drawResumeExecutive(c: Canvas, w: Float, h: Float, data: RichResumeData) {
        c.drawRect(0f, 0f, w, 250f, Paint().apply { color = data.accentColor })
        drawCircularPhoto(c, data.photo, w - 140f, 125f, 88f, Color.WHITE, 5f, Color.argb(65, 255, 255, 255), "PHOTO")

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val textMaxW = w - 310f
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.fullName.ifBlank { "Your Full Name" }, 58f, 102f, textMaxW, p, 58f, 28f)
        p.color = Color.rgb(255, 224, 130)
        drawFittedSingleLine(c, data.role.ifBlank { "Professional Title" }, 58f, 152f, textMaxW, p, 28f, 18f)
        p.color = Color.argb(230, 255, 255, 255)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val contact = listOf(data.phone, data.email, data.address).filter { it.isNotBlank() }.joinToString("  •  ")
        drawFittedSingleLine(c, contact, 58f, 200f, textMaxW, p, 22f, 15f)

        var y = 310f
        val leftX = 58f
        val bodyW = w - 116f
        fun sec(title: String, body: String) {
            if (body.isBlank() || y > h - 120f) return
            c.drawRect(leftX, y - 24f, leftX + 8f, y + 6f, Paint().apply { color = data.accentColor })
            p.color = data.accentColor
            p.textSize = 27f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(title.uppercase(Locale.US), leftX + 20f, y, p)
            c.drawLine(leftX, y + 14f, w - 58f, y + 14f, Paint().apply { color = Color.rgb(225, 230, 238); strokeWidth = 2f })
            y += 38f
            p.color = Color.rgb(36, 42, 54)
            p.textSize = 23.5f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            y += drawWrappedLeft(c, body, leftX, y, bodyW, p, 1.3f, 12) + 42f
        }
        sec("Professional Summary", data.summary)
        sec("Work Experience", data.experience)
        sec("Education", data.education)
        sec("Key Skills", data.skills)
        sec("Languages", data.languages)
    }

    private fun drawResumeMinimal(c: Canvas, w: Float, h: Float, data: RichResumeData) {
        c.drawRect(0f, 0f, w, 18f, Paint().apply { color = data.accentColor })
        drawCircularPhoto(c, data.photo, 148f, 148f, 84f, data.accentColor, 4.5f, Color.rgb(240, 243, 248), "PHOTO")

        val tx = 266f
        val tw = w - tx - 56f
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.rgb(20, 24, 34)
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.fullName.ifBlank { "Your Full Name" }, tx, 122f, tw, p, 54f, 28f)
        p.color = data.accentColor
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.role.ifBlank { "Professional Title" }, tx, 166f, tw, p, 26f, 17f)
        p.color = Color.rgb(92, 102, 118)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        val contact = listOf(data.phone, data.email, data.address).filter { it.isNotBlank() }.joinToString("  |  ")
        drawFittedSingleLine(c, contact, tx, 206f, tw, p, 21f, 14f)

        c.drawLine(56f, 264f, w - 56f, 264f, Paint().apply { color = Color.rgb(220, 224, 232); strokeWidth = 2.5f })

        var y = 326f
        fun sec(title: String, body: String) {
            if (body.isBlank() || y > h - 120f) return
            p.color = data.accentColor
            p.textSize = 24f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(title.uppercase(Locale.US), 56f, y, p)
            y += 22f
            p.color = Color.rgb(34, 38, 48)
            p.textSize = 23.5f
            p.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            y += drawWrappedLeft(c, body, 56f, y, w - 112f, p, 1.3f, 12) + 46f
        }
        sec("Summary", data.summary)
        sec("Experience", data.experience)
        sec("Education", data.education)
        sec("Skills", data.skills)
        sec("Languages", data.languages)
    }

    // ==================== 3. INVOICE / QUOTATION (1080 × 1520) ====================

    fun renderInvoice(
        data: RichInvoiceData,
        outW: Int = 1080,
        outH: Int = 1520,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 1520f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        c.drawColor(Color.WHITE)

        // Header Banner
        c.drawRect(0f, 0f, refW, 220f, Paint().apply { color = Color.rgb(20, 28, 44) })
        c.drawRect(0f, 220f, refW, 230f, Paint().apply { color = Color.rgb(245, 190, 20) })

        var bizX = 56f
        if (isUsable(data.logo)) {
            drawRoundedPhoto(c, data.logo, RectF(56f, 44f, 176f, 164f), 18f, Color.rgb(255, 214, 0), 3f, Color.WHITE, "")
            bizX = 200f
        }

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.businessName.ifBlank { "Your Business Name" }, bizX, 94f, 460f, p, 42f, 22f)
        p.color = Color.rgb(205, 216, 232)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textSize = 21f
        drawWrappedLeft(c, data.businessAddress.ifBlank { "Business Address • Phone" }, bizX, 118f, 460f, p, 1.2f, 2)
        if (data.gstin.isNotBlank()) {
            p.color = Color.rgb(255, 214, 0)
            p.textSize = 20f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            drawFittedSingleLine(c, "GSTIN: ${data.gstin}", bizX, 194f, 460f, p, 20f, 14f)
        }

        p.textAlign = Paint.Align.RIGHT
        p.color = Color.rgb(255, 214, 0)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.heading.uppercase(Locale.US), refW - 56f, 92f, 320f, p, 44f, 24f)
        p.color = Color.WHITE
        p.textSize = 23f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("#${data.invoiceNo}", refW - 56f, 134f, p)
        c.drawText("Date: ${data.dateStr}", refW - 56f, 168f, p)

        // Status Pill
        if (data.statusLabel != "NONE" && data.statusLabel.isNotBlank()) {
            val badgeColor = when (data.statusLabel) {
                "PAID" -> Color.rgb(22, 163, 74)
                "PENDING" -> Color.rgb(220, 38, 38)
                else -> Color.rgb(37, 99, 235)
            }
            val br = RectF(refW - 210f, 256f, refW - 56f, 304f)
            c.drawRoundRect(br, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeColor })
            p.textAlign = Paint.Align.CENTER
            p.color = Color.WHITE
            p.textSize = 22f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(data.statusLabel, br.centerX(), br.centerY() + 8f, p)
        }

        // Bill To
        p.textAlign = Paint.Align.LEFT
        p.color = Color.rgb(110, 120, 135)
        p.textSize = 20f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("BILL TO", 56f, 282f, p)
        p.color = Color.rgb(20, 26, 38)
        drawFittedSingleLine(c, data.customerName.ifBlank { "Walk-in Customer" }, 56f, 322f, 650f, p, 32f, 20f)
        p.color = Color.rgb(75, 85, 100)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        drawFittedSingleLine(c, data.customerPhone, 56f, 358f, 650f, p, 23f, 16f)

        // Table Header
        var y = 410f
        c.drawRoundRect(RectF(52f, y - 34f, refW - 52f, y + 20f), 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(232, 238, 248) })
        p.color = Color.rgb(20, 28, 44)
        p.textSize = 22f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText("ITEM / DESCRIPTION", 72f, y, p)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("QTY", 660f, y, p)
        c.drawText("RATE", 820f, y, p)
        c.drawText("AMOUNT", refW - 72f, y, p)
        y += 28f

        val cur = data.currencySymbol
        var subtotal = 0.0
        val stripeP = Paint().apply { color = Color.rgb(248, 250, 253) }
        val lineP = Paint().apply { color = Color.rgb(222, 228, 238); strokeWidth = 1.8f }
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textSize = 23f
        data.items.take(11).forEachIndexed { idx, item ->
            subtotal += item.total
            if (idx % 2 == 1) c.drawRect(52f, y, refW - 52f, y + 54f, stripeP)
            val rowBase = y + 34f
            p.color = Color.rgb(26, 30, 40)
            p.textAlign = Paint.Align.LEFT
            drawFittedSingleLine(c, item.name, 72f, rowBase, 515f, p, 23f, 16f)
            p.textAlign = Paint.Align.RIGHT
            c.drawText(UtilityToolsEngine.formatNumber(item.qty), 660f, rowBase, p)
            c.drawText("$cur${UtilityToolsEngine.formatMoney(item.price)}", 820f, rowBase, p)
            c.drawText("$cur${UtilityToolsEngine.formatMoney(item.total)}", refW - 72f, rowBase, p)
            y += 54f
            c.drawLine(52f, y, refW - 52f, y, lineP)
        }

        val discAmt = subtotal * (data.discountPct.coerceIn(0.0, 100.0) / 100.0)
        val taxable = (subtotal - discAmt).coerceAtLeast(0.0)
        val gstAmt = taxable * (data.gstPct.coerceIn(0.0, 100.0) / 100.0)
        val grandTotal = taxable + gstAmt

        y = max(y + 42f, 840f)
        fun sumRow(label: String, value: String, color: Int = Color.rgb(40, 48, 62)) {
            p.textAlign = Paint.Align.RIGHT
            p.color = color
            p.textSize = 24f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            c.drawText(label, 815f, y, p)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(value, refW - 72f, y, p)
            y += 40f
        }
        sumRow("Subtotal:", "$cur${UtilityToolsEngine.formatMoney(subtotal)}")
        if (data.discountPct > 0.0) {
            sumRow("Discount (${UtilityToolsEngine.formatNumber(data.discountPct)}%):", "- $cur${UtilityToolsEngine.formatMoney(discAmt)}", Color.rgb(22, 145, 72))
        }
        if (data.gstPct > 0.0) {
            if (data.splitCgstSgst) {
                val half = UtilityToolsEngine.formatNumber(data.gstPct / 2.0)
                sumRow("CGST ($half%):", "$cur${UtilityToolsEngine.formatMoney(gstAmt / 2.0)}")
                sumRow("SGST ($half%):", "$cur${UtilityToolsEngine.formatMoney(gstAmt / 2.0)}")
            } else {
                sumRow("IGST / GST (${UtilityToolsEngine.formatNumber(data.gstPct)}%):", "$cur${UtilityToolsEngine.formatMoney(gstAmt)}")
            }
        }
        val totBox = RectF(560f, y - 10f, refW - 52f, y + 58f)
        c.drawRoundRect(totBox, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(20, 28, 44) })
        p.textAlign = Paint.Align.LEFT
        p.color = Color.rgb(255, 214, 0)
        p.textSize = 26f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("TOTAL", totBox.left + 24f, totBox.centerY() + 9f, p)
        p.textAlign = Paint.Align.RIGHT
        drawFittedSingleLine(c, "$cur${UtilityToolsEngine.formatMoney(grandTotal)}", totBox.right - 22f, totBox.centerY() + 10f, 300f, p, 32f, 20f)
        y = totBox.bottom + 36f

        // Amount in Words
        val words = ExtendedToolsEngine.numberToIndianWords(grandTotal.toLong())
        p.textAlign = Paint.Align.LEFT
        p.color = Color.rgb(55, 65, 82)
        p.textSize = 21f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD_ITALIC)
        y += drawWrappedLeft(c, "Amount in Words: $words Only", 56f, y, refW - 112f, p, 1.25f, 2) + 34f

        // Bank / Notes + Signature
        val noteY = max(y, 1180f)
        if (data.upiOrBank.isNotBlank()) {
            p.color = Color.rgb(20, 28, 44)
            p.textSize = 21f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText("PAYMENT / UPI DETAILS", 56f, noteY, p)
            p.color = Color.rgb(72, 82, 96)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            drawWrappedLeft(c, data.upiOrBank, 56f, noteY + 20f, 580f, p, 1.25f, 3)
        }
        if (data.notes.isNotBlank()) {
            p.color = Color.rgb(96, 106, 120)
            p.textSize = 20f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            drawWrappedLeft(c, "Terms: ${data.notes}", 56f, 1340f, 580f, p, 1.2f, 3)
        }

        // Signature Line on right
        c.drawLine(710f, 1365f, refW - 56f, 1365f, Paint().apply { color = Color.rgb(80, 90, 105); strokeWidth = 2.5f })
        p.textAlign = Paint.Align.CENTER
        p.color = Color.rgb(50, 58, 72)
        p.textSize = 20f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("Authorized Signature", (710f + refW - 56f) / 2f, 1396f, p)

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 4. ID CARD (720 × 1080 VERTICAL BADGE) ====================

    fun renderIdCard(
        data: RichIdCardData,
        outW: Int = 720,
        outH: Int = 1080,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 720f
        val refH = 1080f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        val (hdrTop, hdrBot, accent) = when (data.themeIndex.coerceIn(0, 3)) {
            1 -> Triple(0xFF991B1B.toInt(), 0xFF450A0A.toInt(), 0xFFFBBF24.toInt())
            2 -> Triple(0xFF065F46.toInt(), 0xFF022C22.toInt(), 0xFF34D399.toInt())
            3 -> Triple(0xFF312E81.toInt(), 0xFF0F172A.toInt(), 0xFFA78BFA.toInt())
            else -> Triple(0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt())
        }

        c.drawColor(Color.WHITE)

        // Header wave band
        val hdrPath = Path().apply {
            moveTo(0f, 0f)
            lineTo(refW, 0f)
            lineTo(refW, 330f)
            quadTo(refW / 2f, 410f, 0f, 330f)
            close()
        }
        c.drawPath(hdrPath, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, refW, 380f, hdrTop, hdrBot, Shader.TileMode.CLAMP)
        })

        // Lanyard slot cutout
        c.drawRoundRect(RectF(refW / 2f - 54f, 26f, refW / 2f + 54f, 48f), 11f, 11f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(228, 232, 240) })

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        var orgY = 112f
        if (isUsable(data.logo)) {
            drawCircularPhoto(c, data.logo, 102f, 110f, 38f, accent, 3f, Color.WHITE, "")
        }
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.orgName.ifBlank { "YT VIDEO EDITOR STUDIO" }.uppercase(Locale.US), refW / 2f, orgY, 470f, p, 30f, 18f)
        p.color = accent
        p.textSize = 20f
        c.drawText("IDENTITY CARD", refW / 2f, orgY + 34f, p)

        // Circular Portrait Photo
        drawCircularPhoto(c, data.photo, refW / 2f, 340f, 116f, Color.WHITE, 9f, Color.rgb(226, 232, 240), "PHOTO")
        c.drawCircle(refW / 2f, 340f, 122f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 4f; color = hdrTop })

        // Name, Role & ID Badge Pill
        p.color = Color.rgb(18, 24, 38)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.fullName.ifBlank { "Priya Singh" }, refW / 2f, 526f, refW - 88f, p, 46f, 24f)

        p.color = hdrTop
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.role.ifBlank { "Senior Video Editor" }, refW / 2f, 568f, refW - 96f, p, 26f, 18f)

        val pillRect = RectF(refW / 2f - 140f, 592f, refW / 2f + 140f, 640f)
        c.drawRoundRect(pillRect, 24f, 24f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = hdrTop })
        p.color = Color.WHITE
        p.textSize = 23f
        drawFittedSingleLine(c, "ID: ${data.idNumber.ifBlank { "EMP-2048" }}", refW / 2f, 624f, 250f, p, 23f, 16f)

        // Structured Info Box (NO collision possible!)
        val infoRect = RectF(56f, 676f, refW - 56f, 902f)
        c.drawRoundRect(infoRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 247, 252) })
        c.drawRoundRect(infoRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = Color.rgb(220, 226, 238) })

        val rows = listOf(
            "Department" to data.dept.ifBlank { "Production" },
            "Blood Group" to data.bloodGroup.ifBlank { "O+" },
            "Phone" to data.phone.ifBlank { "+91 9876543210" },
            "Valid Thru" to data.validThru.ifBlank { "Dec 2028" }
        )
        var ry = 724f
        rows.forEachIndexed { idx, (k, v) ->
            p.textAlign = Paint.Align.LEFT
            p.color = Color.rgb(100, 112, 128)
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            p.textSize = 22f
            c.drawText(k, 86f, ry, p)
            p.textAlign = Paint.Align.RIGHT
            p.color = Color.rgb(18, 24, 38)
            drawFittedSingleLine(c, v, refW - 86f, ry, 340f, p, 23f, 16f)
            if (idx < rows.lastIndex) {
                c.drawLine(82f, ry + 16f, refW - 82f, ry + 16f, Paint().apply { color = Color.rgb(226, 232, 240); strokeWidth = 1.5f })
            }
            ry += 52f
        }

        // Vector Faux Barcode Strip
        var bx = 135f
        val barPattern = intArrayOf(4, 2, 6, 3, 2, 5, 4, 2, 3, 6, 2, 4, 3, 5, 2, 3, 6, 2, 4, 3, 2, 5, 4, 2, 6, 3, 2, 4, 3, 5, 2, 4)
        val barP = Paint().apply { color = Color.rgb(24, 28, 38) }
        barPattern.forEachIndexed { i, w ->
            if (i % 2 == 0) c.drawRect(bx, 930f, bx + w * 4.5f, 990f, barP)
            bx += w * 4.5f + 3f
        }
        p.textAlign = Paint.Align.CENTER
        p.color = Color.rgb(100, 110, 125)
        p.textSize = 18f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        drawFittedSingleLine(c, data.footerNote.ifBlank { "If found, please return to issuing office" }, refW / 2f, 1020f, refW - 80f, p, 18f, 14f)

        // Bottom Accent Stripe
        c.drawRect(0f, refH - 18f, refW, refH, Paint().apply { color = hdrTop })

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 5. MARRIAGE / PERSONAL BIO-DATA (1080 × 1520) ====================

    fun renderBioData(
        data: RichBioData,
        outW: Int = 1080,
        outH: Int = 1520,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 1520f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)

        val (bg, border, headingColor, textMain, labelColor) = when (data.themeIndex.coerceIn(0, 2)) {
            1 -> listOf(0xFF3E0A14.toInt(), 0xFFF5C84C.toInt(), 0xFFFFD56B.toInt(), 0xFFFFF8EE.toInt(), 0xFFF3C6A5.toInt())
            2 -> listOf(0xFF0A2E25.toInt(), 0xFFF2C94C.toInt(), 0xFFFDE047.toInt(), 0xFFF5FFF9.toInt(), 0xFFBCE6D4.toInt())
            else -> listOf(0xFFFFFCF3.toInt(), 0xFF9F1D2C.toInt(), 0xFF8C1423.toInt(), 0xFF2B1C12.toInt(), 0xFF7D4B22.toInt())
        }
        c.drawColor(bg)

        // Ornate Frame
        val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = border; strokeWidth = 8f }
        c.drawRoundRect(RectF(36f, 36f, refW - 36f, refH - 36f), 28f, 28f, bp)
        bp.strokeWidth = 2.5f
        c.drawRoundRect(RectF(56f, 56f, refW - 56f, refH - 56f), 20f, 20f, bp)
        drawCornerFlourish(c, 68f, 68f, 0.85f, 0.85f, border)
        drawCornerFlourish(c, refW - 68f, 68f, -0.85f, 0.85f, border)

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        p.color = headingColor
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.heading.ifBlank { "BIODATA" }.uppercase(Locale.US), refW / 2f, 146f, refW - 220f, p, 48f, 26f)
        drawGoldDivider(c, refW / 2f, 178f, 230f, border)

        // Top Profile Band (Name on left, Framed Photo on right)
        val photoRect = RectF(refW - 310f, 218f, refW - 96f, 484f)
        drawRoundedPhoto(c, data.photo, photoRect, 20f, border, 5f, Color.argb(40, Color.red(border), Color.green(border), Color.blue(border)), "PHOTO")

        p.textAlign = Paint.Align.LEFT
        p.color = textMain
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.fullName.ifBlank { "Ankit Verma" }, 96f, 310f, 630f, p, 56f, 28f)
        p.color = labelColor
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawWrappedLeft(c, data.subtitle.ifBlank { "Software Engineer • New Delhi" }, 96f, 344f, 620f, p, 1.25f, 2)

        var y = 530f
        fun bioSection(title: String, content: String) {
            if (content.isBlank() || y > refH - 150f) return
            p.color = headingColor
            p.textSize = 27f
            p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            c.drawText(title, 96f, y, p)
            c.drawLine(96f, y + 10f, refW - 96f, y + 10f, Paint().apply { color = border; alpha = 150; strokeWidth = 2f })
            y += 32f
            p.color = textMain
            p.textSize = 25f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            y += drawWrappedLeft(c, content, 108f, y, refW - 216f, p, 1.38f, 7) + 38f
        }

        bioSection("Personal Details", data.personalLines)
        bioSection("Education & Career", data.educationLines)
        bioSection("Family Background", data.familyLines)
        bioSection("Contact Details", data.contactLines)

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 6. CERTIFICATE (1080 × 760 LANDSCAPE) ====================

    fun renderCertificate(
        data: RichCertificateData,
        outW: Int = 1080,
        outH: Int = 760,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 760f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        val (bg, accent, mainText, subText) = when (data.themeIndex.coerceIn(0, 2)) {
            1 -> listOf(0xFF141824.toInt(), 0xFFF5C84C.toInt(), 0xFFFFFBF0.toInt(), 0xFFD5DCE8.toInt())
            2 -> listOf(0xFF0A3229.toInt(), 0xFFF2C94C.toInt(), 0xFFF6FFF9.toInt(), 0xFFBCE6D4.toInt())
            else -> listOf(0xFFFFFCF3.toInt(), 0xFFB07D2B.toInt(), 0xFF281D13.toInt(), 0xFF5C4B38.toInt())
        }
        c.drawColor(bg)

        val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = accent; strokeWidth = 10f }
        c.drawRect(28f, 28f, refW - 28f, refH - 28f, bp)
        bp.strokeWidth = 3f
        c.drawRect(46f, 46f, refW - 46f, refH - 46f, bp)
        drawCornerFlourish(c, 52f, 52f, 0.8f, 0.8f, accent)
        drawCornerFlourish(c, refW - 52f, 52f, -0.8f, 0.8f, accent)
        drawCornerFlourish(c, 52f, refH - 52f, 0.8f, -0.8f, accent)
        drawCornerFlourish(c, refW - 52f, refH - 52f, -0.8f, -0.8f, accent)

        var y = 112f
        if (isUsable(data.logo)) {
            drawCircularPhoto(c, data.logo, refW / 2f, 108f, 38f, accent, 3f, Color.WHITE, "")
            y = 180f
        }

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        p.color = accent
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.heading.ifBlank { "CERTIFICATE OF ACHIEVEMENT" }.uppercase(Locale.US), refW / 2f, y, refW - 180f, p, 42f, 22f)
        y += 40f
        drawGoldDivider(c, refW / 2f, y - 16f, 220f, accent)

        p.color = subText
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        p.textSize = 25f
        c.drawText(data.subtitleLabel.ifBlank { "This certificate is proudly presented to" }, refW / 2f, y + 26f, p)
        y += 102f

        p.color = mainText
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        drawFittedSingleLine(c, data.recipientName.ifBlank { "Rahul Verma" }, refW / 2f, y, refW - 220f, p, 68f, 32f)
        c.drawLine(250f, y + 18f, refW - 250f, y + 18f, Paint().apply { color = accent; strokeWidth = 3f })
        y += 58f

        p.color = subText
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textSize = 25f
        drawWrappedCentered(c, data.reasonBody.ifBlank { "In recognition of outstanding dedication and excellence in creative video editing." }, refW / 2f, y, refW - 260f, p, 1.3f, 3)

        // Vector Gold Seal Medallion & Ribbons (bottom center)
        val scx = refW / 2f
        val scy = 602f
        val ribbon = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(168, 28, 42) }
        c.drawPath(Path().apply { moveTo(scx - 16f, scy + 20f); lineTo(scx - 42f, scy + 102f); lineTo(scx - 18f, scy + 84f); lineTo(scx - 2f, scy + 106f); close() }, ribbon)
        c.drawPath(Path().apply { moveTo(scx + 16f, scy + 20f); lineTo(scx + 42f, scy + 102f); lineTo(scx + 18f, scy + 84f); lineTo(scx + 2f, scy + 106f); close() }, ribbon)
        c.drawCircle(scx, scy, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
        c.drawCircle(scx, scy, 38f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 3f; color = bg })
        p.color = bg
        p.textSize = 18f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("AWARD", scx, scy + 6f, p)

        // Date (left) & Signature (right)
        val lineP = Paint().apply { color = subText; strokeWidth = 2.5f }
        c.drawLine(116f, 622f, 366f, 622f, lineP)
        c.drawLine(refW - 366f, 622f, refW - 116f, 622f, lineP)
        p.color = mainText
        p.textSize = 23f
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.dateText.ifBlank { "14 Feb 2027" }, 241f, 608f, 240f, p, 23f, 16f)
        drawFittedSingleLine(c, data.issuerName.ifBlank { "Director" }, refW - 241f, 608f, 240f, p, 23f, 16f)
        p.color = subText
        p.textSize = 18f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("DATE", 241f, 650f, p)
        drawFittedSingleLine(c, data.issuerTitle.ifBlank { "Authorized Signature" }, refW - 241f, 650f, 240f, p, 18f, 13f)

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 7. BUSINESS / VISITING CARD (1080 × 620) ====================

    fun renderBusinessCard(
        data: RichBusinessCardData,
        outW: Int = 1080,
        outH: Int = 620,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 620f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        val (bgLeft, bgRight, accent, textMain, textSub) = when (data.themeIndex.coerceIn(0, 3)) {
            1 -> listOf(0xFF881337.toInt(), 0xFFFFFBF7.toInt(), 0xFFE11D48.toInt(), 0xFF1F2937.toInt(), 0xFF4B5563.toInt())
            2 -> listOf(0xFF065F46.toInt(), 0xFF022C22.toInt(), 0xFFF2C94C.toInt(), 0xFFFFFFFF.toInt(), 0xFFD1FAE5.toInt())
            3 -> listOf(0xFF1D4ED8.toInt(), 0xFFFFFFFF.toInt(), 0xFF1D4ED8.toInt(), 0xFF0F172A.toInt(), 0xFF475569.toInt())
            else -> listOf(0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFFFFD600.toInt(), 0xFFFFFFFF.toInt(), 0xFFCBD5E1.toInt())
        }
        c.drawColor(bgRight)
        // Diagonal accent left band
        val slash = Path().apply {
            moveTo(0f, 0f); lineTo(340f, 0f); lineTo(255f, refH); lineTo(0f, refH); close()
        }
        c.drawPath(slash, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = bgLeft })
        c.drawLine(340f, 0f, 255f, refH, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; strokeWidth = 8f })

        // Logo / Monogram on left panel
        val monogram = data.companyName.ifBlank { data.fullName }.trim().take(2).uppercase(Locale.US)
        if (isUsable(data.logo)) {
            drawCircularPhoto(c, data.logo, 140f, 260f, 82f, accent, 5f, Color.WHITE, "")
        } else {
            drawCircularPhoto(c, null, 140f, 260f, 76f, accent, 5f, Color.argb(40, 255, 255, 255), monogram)
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.companyName.ifBlank { "DIGITAL STUDIO" }, 138f, 392f, 215f, p, 26f, 16f)

        // Right details
        val rx = 385f
        val rw = refW - rx - 52f
        p.textAlign = Paint.Align.LEFT
        p.color = textMain
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.fullName.ifBlank { "Amit Sharma" }, rx, 172f, rw, p, 54f, 26f)
        p.color = accent
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.role.ifBlank { "Founder & Video Creator" }, rx, 220f, rw, p, 26f, 17f)
        c.drawLine(rx, 248f, rx + 180f, 248f, Paint().apply { color = accent; strokeWidth = 4f })

        var cy = 310f
        listOf(
            "P" to data.phone,
            "E" to data.email,
            "W" to data.website,
            "A" to data.address
        ).filter { it.second.isNotBlank() }.forEach { (badge, value) ->
            c.drawCircle(rx + 18f, cy - 8f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent })
            p.textAlign = Paint.Align.CENTER
            p.color = Color.rgb(16, 20, 28)
            p.textSize = 18f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(badge, rx + 18f, cy - 2f, p)
            p.textAlign = Paint.Align.LEFT
            p.color = textSub
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            drawFittedSingleLine(c, value, rx + 52f, cy, rw - 56f, p, 25f, 16f)
            cy += 58f
        }

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 8. SALARY SLIP (1080 × 1400) ====================

    fun renderSalarySlip(
        data: RichSalarySlipData,
        outW: Int = 1080,
        outH: Int = 1400,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 1400f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        c.drawColor(Color.WHITE)

        c.drawRect(0f, 0f, refW, 185f, Paint().apply { color = Color.rgb(15, 23, 42) })
        c.drawRect(0f, 185f, refW, 195f, Paint().apply { color = Color.rgb(16, 185, 129) })
        var lx = 56f
        if (isUsable(data.logo)) {
            drawRoundedPhoto(c, data.logo, RectF(56f, 40f, 156f, 140f), 14f, Color.rgb(16, 185, 129), 3f, Color.WHITE, "")
            lx = 180f
        }
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.companyName.ifBlank { "Company Name Pvt. Ltd." }, lx, 84f, 520f, p, 38f, 22f)
        p.color = Color.rgb(200, 212, 228)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        drawFittedSingleLine(c, data.companyAddress, lx, 122f, 520f, p, 22f, 15f)
        p.textAlign = Paint.Align.RIGHT
        p.color = Color.rgb(74, 222, 128)
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("SALARY SLIP", refW - 56f, 84f, p)
        p.color = Color.WHITE
        p.textSize = 23f
        drawFittedSingleLine(c, data.monthYear.ifBlank { "December 2026" }, refW - 56f, 124f, 280f, p, 23f, 16f)

        // Employee Info Grid
        val empBox = RectF(56f, 236f, refW - 56f, 390f)
        c.drawRoundRect(empBox, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(245, 248, 252) })
        c.drawRoundRect(empBox, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = Color.rgb(220, 226, 236) })
        fun kv(x: Float, y: Float, k: String, v: String) {
            p.textAlign = Paint.Align.LEFT
            p.color = Color.rgb(100, 112, 128); p.textSize = 20f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(k, x, y, p)
            p.color = Color.rgb(15, 23, 42); p.textSize = 24f
            drawFittedSingleLine(c, v, x, y + 32f, 410f, p, 24f, 16f)
        }
        kv(86f, 278f, "EMPLOYEE NAME", data.empName.ifBlank { "Rohan Gupta" })
        kv(560f, 278f, "EMPLOYEE ID", data.empId.ifBlank { "EMP-1024" })
        kv(86f, 344f, "DESIGNATION", data.designation.ifBlank { "Video Editor" })
        kv(560f, 344f, "DEPARTMENT", data.department.ifBlank { "Media & Content" })

        // Earnings vs Deductions Table
        val tableTop = 434f
        val half = refW / 2f
        val borderP = Paint().apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = Color.rgb(203, 213, 225) }
        c.drawRect(56f, tableTop, refW - 56f, tableTop + 56f, Paint().apply { color = Color.rgb(226, 232, 240) })
        c.drawRect(56f, tableTop, refW - 56f, 830f, borderP)
        c.drawLine(half, tableTop, half, 830f, borderP)
        p.color = Color.rgb(15, 23, 42); p.textSize = 23f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        p.textAlign = Paint.Align.LEFT
        c.drawText("EARNINGS", 82f, tableTop + 36f, p)
        c.drawText("DEDUCTIONS", half + 26f, tableTop + 36f, p)

        val earnings = listOf("Basic Salary" to data.basicPay, "HRA" to data.hra, "Allowances" to data.allowance, "Bonus" to data.bonus)
        val deductions = listOf("PF Contribution" to data.pfDeduction, "Income Tax / TDS" to data.taxDeduction, "Other Deductions" to data.otherDeduction)
        val gross = earnings.sumOf { it.second.coerceAtLeast(0.0) }
        val totalDed = deductions.sumOf { it.second.coerceAtLeast(0.0) }
        val net = (gross - totalDed).coerceAtLeast(0.0)

        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL); p.textSize = 23f
        earnings.forEachIndexed { idx, (label, amt) ->
            val y = tableTop + 104f + idx * 58f
            p.textAlign = Paint.Align.LEFT; p.color = Color.rgb(40, 48, 62); c.drawText(label, 82f, y, p)
            p.textAlign = Paint.Align.RIGHT; c.drawText("₹${UtilityToolsEngine.formatMoney(amt)}", half - 26f, y, p)
        }
        deductions.forEachIndexed { idx, (label, amt) ->
            val y = tableTop + 104f + idx * 58f
            p.textAlign = Paint.Align.LEFT; p.color = Color.rgb(40, 48, 62); c.drawText(label, half + 26f, y, p)
            p.textAlign = Paint.Align.RIGHT; c.drawText("₹${UtilityToolsEngine.formatMoney(amt)}", refW - 82f, y, p)
        }
        // Totals row
        c.drawRect(56f, 766f, refW - 56f, 830f, Paint().apply { color = Color.rgb(241, 245, 249) })
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); p.color = Color.rgb(15, 23, 42)
        p.textAlign = Paint.Align.LEFT; c.drawText("Gross Earnings", 82f, 806f, p)
        p.textAlign = Paint.Align.RIGHT; c.drawText("₹${UtilityToolsEngine.formatMoney(gross)}", half - 26f, 806f, p)
        p.textAlign = Paint.Align.LEFT; c.drawText("Total Deductions", half + 26f, 806f, p)
        p.textAlign = Paint.Align.RIGHT; c.drawText("₹${UtilityToolsEngine.formatMoney(totalDed)}", refW - 82f, 806f, p)

        // Net Pay Highlight Banner
        val netRect = RectF(56f, 876f, refW - 56f, 1006f)
        c.drawRoundRect(netRect, 18f, 18f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(16, 185, 129) })
        p.textAlign = Paint.Align.LEFT; p.color = Color.WHITE; p.textSize = 26f
        c.drawText("NET PAYABLE SALARY", 92f, 950f, p)
        p.textAlign = Paint.Align.RIGHT; p.textSize = 46f
        drawFittedSingleLine(c, "₹${UtilityToolsEngine.formatMoney(net)}", refW - 92f, 956f, 440f, p, 46f, 26f)

        // Amount in words
        p.textAlign = Paint.Align.LEFT; p.color = Color.rgb(60, 72, 88); p.textSize = 22f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
        drawWrappedLeft(c, "In Words: ${ExtendedToolsEngine.numberToIndianWords(net.toLong())} Rupees Only", 56f, 1044f, refW - 112f, p, 1.25f, 2)

        // Signature
        c.drawLine(refW - 356f, 1245f, refW - 56f, 1245f, Paint().apply { color = Color.rgb(100, 112, 128); strokeWidth = 2.5f })
        p.textAlign = Paint.Align.CENTER; p.color = Color.rgb(30, 41, 59); p.textSize = 22f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("Authorized HR Signatory", refW - 206f, 1278f, p)

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 9. INDIAN HRA RENT RECEIPT (1080 × 900) ====================

    fun renderRentReceipt(
        data: RichRentReceiptData,
        outW: Int = 1080,
        outH: Int = 900,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 900f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        c.drawColor(Color.rgb(255, 253, 247))

        val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 6f; color = Color.rgb(15, 118, 110) }
        c.drawRoundRect(RectF(28f, 28f, refW - 28f, refH - 28f), 20f, 20f, bp)

        c.drawRect(31f, 31f, refW - 31f, 148f, Paint().apply { color = Color.rgb(15, 118, 110) })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        p.color = Color.WHITE; p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        c.drawText("HOUSE RENT RECEIPT", refW / 2f, 92f, p.apply { textSize = 42f })
        p.color = Color.rgb(204, 251, 241); p.textSize = 21f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("(For Income Tax HRA Exemption Claim)", refW / 2f, 126f, p)

        // Receipt No & Date bar
        p.textAlign = Paint.Align.LEFT; p.color = Color.rgb(30, 41, 59); p.textSize = 24f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("Receipt No: ${data.receiptNo.ifBlank { "RR-001" }}", 68f, 204f, p)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("Date: ${data.dateText.ifBlank { "31 Dec 2026" }}", refW - 68f, 204f, p)
        c.drawLine(64f, 224f, refW - 64f, 224f, Paint().apply { color = Color.rgb(203, 213, 225); strokeWidth = 2f })

        val words = ExtendedToolsEngine.numberToIndianWords(data.amount.toLong())
        val para = "Received with thanks a sum of ₹${UtilityToolsEngine.formatMoney(data.amount)} ($words Rupees Only) " +
            "from ${data.tenantName.ifBlank { "Tenant Name" }} towards house rent for the property situated at " +
            "${data.propertyAddress.ifBlank { "Property Address" }} for the period ${data.periodText.ifBlank { "01 Dec – 31 Dec 2026" }} " +
            "via ${data.paymentMode.ifBlank { "UPI / Bank Transfer" }}."
        p.textAlign = Paint.Align.LEFT; p.color = Color.rgb(24, 30, 42); p.textSize = 27f
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        val bodyH = drawWrappedLeft(c, para, 68f, 266f, refW - 136f, p, 1.48f, 7)

        // Details Box
        val detailY = max(296f + bodyH, 520f)
        val box = RectF(68f, detailY, 680f, detailY + 190f)
        c.drawRoundRect(box, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(240, 253, 250) })
        c.drawRoundRect(box, 12f, 12f, Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2f; color = Color.rgb(15, 118, 110) })
        p.color = Color.rgb(15, 118, 110); p.textSize = 22f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("Landlord Name:", 96f, detailY + 48f, p)
        c.drawText("Landlord PAN:", 96f, detailY + 102f, p)
        c.drawText("Payment Mode:", 96f, detailY + 156f, p)
        p.color = Color.rgb(20, 26, 38); p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        drawFittedSingleLine(c, data.landlordName.ifBlank { "Suresh Kumar" }, 284f, detailY + 48f, 365f, p, 24f, 16f)
        drawFittedSingleLine(c, data.landlordPan.ifBlank { "ABCDE1234F" }, 284f, detailY + 102f, 365f, p, 24f, 16f)
        drawFittedSingleLine(c, data.paymentMode.ifBlank { "UPI / Bank Transfer" }, 284f, detailY + 156f, 365f, p, 24f, 16f)

        // Revenue Stamp Dashed Box + Signature
        val stampRect = RectF(refW - 252f, detailY, refW - 68f, detailY + 126f)
        c.drawRoundRect(stampRect, 8f, 8f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE; strokeWidth = 3f; color = Color.rgb(120, 130, 145)
            pathEffect = DashPathEffect(floatArrayOf(12f, 8f), 0f)
        })
        p.textAlign = Paint.Align.CENTER; p.color = Color.rgb(100, 112, 128); p.textSize = 18f
        c.drawText("REVENUE STAMP", stampRect.centerX(), stampRect.centerY() - 4f, p)
        c.drawText("(If cash > ₹5,000)", stampRect.centerX(), stampRect.centerY() + 20f, p)

        c.drawLine(refW - 310f, detailY + 195f, refW - 68f, detailY + 195f, Paint().apply { color = Color.rgb(30, 41, 59); strokeWidth = 2.5f })
        p.color = Color.rgb(30, 41, 59); p.textSize = 20f; p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("Landlord Signature", refW - 189f, detailY + 224f, p)

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }

    // ==================== 10. GREETING & INVITATION CARDS (1080 × 1350) ====================

    fun renderOccasionCard(
        data: RichOccasionCardData,
        outW: Int = 1080,
        outH: Int = 1350,
        showWatermark: Boolean = true
    ): Bitmap {
        val refW = 1080f
        val refH = 1350f
        val (bmp, c) = createScaledCanvas(outW, outH, refW, refH)
        val (bgTop, bgBot, accent, textMain, textSub) = when (data.themeIndex.coerceIn(0, 3)) {
            1 -> listOf(0xFF064E3B.toInt(), 0xFF022C22.toInt(), 0xFFFCD34D.toInt(), 0xFFF0FDF4.toInt(), 0xFFA7F3D0.toInt())
            2 -> listOf(0xFF9F1239.toInt(), 0xFF3F0619.toInt(), 0xFFFFE4A0.toInt(), 0xFFFFF7F9.toInt(), 0xFFFECDD3.toInt())
            3 -> listOf(0xFFFFF7ED.toInt(), 0xFFFFEDD5.toInt(), 0xFFC2410C.toInt(), 0xFF431407.toInt(), 0xFF9A3412.toInt())
            else -> listOf(0xFF581C87.toInt(), 0xFF1E1B4B.toInt(), 0xFFFDE047.toInt(), 0xFFFFFFFF.toInt(), 0xFFE9D5FF.toInt())
        }
        c.drawRect(0f, 0f, refW, refH, Paint().apply {
            shader = LinearGradient(0f, 0f, refW, refH, bgTop, bgBot, Shader.TileMode.CLAMP)
        })

        // Festive bokeh circles & sparkles
        val bokeh = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        listOf(
            Triple(160f, 180f, 70f), Triple(940f, 210f, 92f), Triple(130f, 1080f, 80f),
            Triple(930f, 1040f, 65f), Triple(520f, 110f, 45f)
        ).forEach { (bx, by, r) ->
            bokeh.alpha = 26
            c.drawCircle(bx, by, r, bokeh)
        }
        drawMandala(c, refW / 2f, 260f, 180f, accent, 32, 12)

        val bp = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; color = accent; strokeWidth = 7f }
        c.drawRoundRect(RectF(40f, 40f, refW - 40f, refH - 40f), 38f, 38f, bp)
        bp.strokeWidth = 2.5f
        c.drawRoundRect(RectF(62f, 62f, refW - 62f, refH - 62f), 28f, 28f, bp)
        drawCornerFlourish(c, 74f, 74f, 0.9f, 0.9f, accent)
        drawCornerFlourish(c, refW - 74f, 74f, -0.9f, 0.9f, accent)

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        val safeW = refW - 180f
        var y = 166f
        p.color = accent
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.heading.uppercase(Locale.US), refW / 2f, y, safeW, p, 42f, 22f)
        y += 32f
        drawGoldDivider(c, refW / 2f, y, 220f, accent)
        y += 42f

        if (isUsable(data.photo)) {
            drawCircularPhoto(c, data.photo, refW / 2f, y + 135f, 130f, accent, 7f, Color.argb(60, 0, 0, 0), "")
            y += 318f
        } else {
            y += 60f
        }

        p.color = textMain
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        drawFittedSingleLine(c, data.mainTitle, refW / 2f, y, safeW, p, 72f, 32f)
        y += 56f

        p.color = accent
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        drawFittedSingleLine(c, data.subtitle, refW / 2f, y, safeW, p, 38f, 20f)
        y += 56f

        // Details Box
        p.color = textSub
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.textSize = 31f
        val dH = drawWrappedCentered(c, data.details, refW / 2f, y + 26f, safeW - 60f, p, 1.38f, 6)
        if (dH > 0f) {
            c.drawRoundRect(
                RectF(126f, y - 6f, refW - 126f, y + dH + 56f),
                22f, 22f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeWidth = 2.5f; color = accent; alpha = 140 }
            )
            y += dH + 92f
        }

        val footY = min(max(y + 40f, 1135f), 1200f)
        p.color = accent
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        drawFittedSingleLine(c, data.footer, refW / 2f, footY, safeW, p, 32f, 18f)

        drawWatermarkBadge(c, refW, refH, showWatermark)
        return bmp
    }
}
