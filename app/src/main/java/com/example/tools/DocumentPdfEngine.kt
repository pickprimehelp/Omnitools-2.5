package com.example.tools

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

data class InvoiceLineItem(
    val name: String,
    val qty: Double,
    val price: Double
) {
    val total: Double get() = qty * price
}

data class WeddingCardData(
    val title: String,
    val brideName: String,
    val groomName: String,
    val dateText: String,
    val timeText: String,
    val venue: String,
    val message: String,
    val hostFamily: String,
    val themeIndex: Int // 0=Royal Gold, 1=Crimson Rose, 2=Emerald Royal, 3=Ivory Classic
)

data class ResumeData(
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
    val accentColor: Int
)

object DocumentPdfEngine {

    private fun outputDir(context: Context): File =
        File(context.cacheDir, "omnitools_docs").apply { mkdirs() }

    private fun sanitizeFileName(name: String): String =
        name.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(40).ifEmpty { "document" }

    fun shareFile(context: Context, file: File, mimeType: String, title: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share $title"))
    }

    fun saveBitmapPng(context: Context, bmp: Bitmap, baseName: String): File {
        val file = File(outputDir(context), "${sanitizeFileName(baseName)}_${System.currentTimeMillis()}.png")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
        return file
    }

    fun saveBitmapJpg(context: Context, bmp: Bitmap, baseName: String, quality: Int): File {
        val file = File(outputDir(context), "${sanitizeFileName(baseName)}_${System.currentTimeMillis()}.jpg")
        FileOutputStream(file).use { bmp.compress(Bitmap.CompressFormat.JPEG, quality.coerceIn(10, 100), it) }
        return file
    }

    fun saveBitmapAsPdf(context: Context, bmp: Bitmap, baseName: String, pageW: Int = 595, pageH: Int = 842): File {
        val doc = PdfDocument()
        val info = PdfDocument.PageInfo.Builder(pageW, pageH, 1).create()
        val page = doc.startPage(info)
        val scale = min(pageW.toFloat() / bmp.width.coerceAtLeast(1), pageH.toFloat() / bmp.height.coerceAtLeast(1))
        val dw = bmp.width * scale
        val dh = bmp.height * scale
        val dst = RectF((pageW - dw) / 2f, (pageH - dh) / 2f, (pageW + dw) / 2f, (pageH + dh) / 2f)
        page.canvas.drawColor(Color.WHITE)
        page.canvas.drawBitmap(bmp, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        doc.finishPage(page)
        val file = File(outputDir(context), "${sanitizeFileName(baseName)}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    // ---------- 1. Wedding Card Renderer ----------

    fun renderWeddingCardBitmap(data: WeddingCardData, width: Int = 1080, height: Int = 1520): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val (bgTop, bgBot, accent, textMain, textSub) = when (data.themeIndex.coerceIn(0, 3)) {
            1 -> listOf(0xFF5B0E1D.toInt(), 0xFF28050C.toInt(), 0xFFFFD56B.toInt(), 0xFFFFF8EE.toInt(), 0xFFF3C6A5.toInt())
            2 -> listOf(0xFF0A3A2E.toInt(), 0xFF041C16.toInt(), 0xFFF2C94C.toInt(), 0xFFF5FFF9.toInt(), 0xFFBCE6D4.toInt())
            3 -> listOf(0xFFFFFBF2.toInt(), 0xFFF6EBD4.toInt(), 0xFFB07D2B.toInt(), 0xFF3A2412.toInt(), 0xFF6B4C2B.toInt())
            else -> listOf(0xFF1D132B.toInt(), 0xFF0B0714.toInt(), 0xFFF5C84C.toInt(), 0xFFFFF9EB.toInt(), 0xFFE5CFA0.toInt())
        }

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, height.toFloat(), bgTop, bgBot, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Ornate double border frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = 10f
        }
        canvas.drawRoundRect(RectF(42f, 42f, width - 42f, height - 42f), 40f, 40f, borderPaint)
        borderPaint.strokeWidth = 3f
        canvas.drawRoundRect(RectF(68f, 68f, width - 68f, height - 68f), 28f, 28f, borderPaint)

        // Corner diamond ornaments
        val ornPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        val corners = listOf(78f to 78f, width - 78f to 78f, 78f to height - 78f, width - 78f to height - 78f)
        corners.forEach { (cx, cy) -> canvas.drawCircle(cx, cy, 12f, ornPaint) }

        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textAlign = Paint.Align.CENTER
            color = accent
        }

        // Heading ornament + title
        centerPaint.textSize = 44f
        centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText("✦  ${data.title.ifBlank { "WEDDING INVITATION" }}  ✦", width / 2f, 210f, centerPaint)

        // Divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent; strokeWidth = 3f }
        canvas.drawLine(width * 0.25f, 250f, width * 0.75f, 250f, divPaint)

        // Message
        centerPaint.color = textSub
        centerPaint.textSize = 36f
        centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        drawCenteredMultiline(canvas, data.message, width / 2f, 340f, width - 200, centerPaint)

        // Couple Names
        centerPaint.color = textMain
        centerPaint.textSize = 98f
        centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText(data.brideName.ifBlank { "Priya" }, width / 2f, 600f, centerPaint)

        centerPaint.color = accent
        centerPaint.textSize = 68f
        centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        canvas.drawText("&", width / 2f, 695f, centerPaint)

        centerPaint.color = textMain
        centerPaint.textSize = 98f
        centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText(data.groomName.ifBlank { "Rahul" }, width / 2f, 800f, centerPaint)

        canvas.drawLine(width * 0.22f, 860f, width * 0.78f, 860f, divPaint)

        // Date, Time, Venue
        centerPaint.color = accent
        centerPaint.textSize = 42f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("SAVE THE DATE", width / 2f, 950f, centerPaint)

        centerPaint.color = textMain
        centerPaint.textSize = 52f
        canvas.drawText(data.dateText.ifBlank { "14 February 2027" }, width / 2f, 1025f, centerPaint)

        centerPaint.color = textSub
        centerPaint.textSize = 38f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText(data.timeText.ifBlank { "7:00 PM Onwards" }, width / 2f, 1085f, centerPaint)

        centerPaint.color = accent
        centerPaint.textSize = 36f
        centerPaint.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText("VENUE", width / 2f, 1170f, centerPaint)

        centerPaint.color = textMain
        centerPaint.textSize = 38f
        centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        drawCenteredMultiline(canvas, data.venue.ifBlank { "Royal Palace Banquet Hall, New Delhi" }, width / 2f, 1230f, width - 200, centerPaint)

        // Host Footer
        centerPaint.color = textSub
        centerPaint.textSize = 34f
        centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        canvas.drawText("With Blessings: ${data.hostFamily.ifBlank { "Sharma & Verma Family" }}", width / 2f, 1415f, centerPaint)

        return bmp
    }

    // ---------- 2. Invoice / Bill / Quotation PDF ----------

    fun createInvoicePdf(
        context: Context,
        heading: String,
        businessName: String,
        businessAddress: String,
        invoiceNo: String,
        dateStr: String,
        customerName: String,
        customerPhone: String,
        items: List<InvoiceLineItem>,
        gstPct: Double,
        discountPct: Double,
        notes: String
    ): File {
        val doc = PdfDocument()
        val pw = 595
        val ph = 842
        val page = doc.startPage(PdfDocument.PageInfo.Builder(pw, ph, 1).create())
        val c = page.canvas
        c.drawColor(Color.WHITE)

        // Header banner
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(24, 30, 44) }
        c.drawRect(0f, 0f, pw.toFloat(), 110f, bannerPaint)

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        p.textSize = 24f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(businessName.ifBlank { "Your Business Name" }, 32f, 48f, p)

        p.textSize = 11f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.color = Color.rgb(200, 210, 225)
        c.drawText(businessAddress.ifBlank { "Business Address • Phone • GSTIN" }, 32f, 70f, p)

        p.textAlign = Paint.Align.RIGHT
        p.color = Color.rgb(255, 214, 0)
        p.textSize = 20f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(heading.uppercase(Locale.US), pw - 32f, 48f, p)

        p.textSize = 11f
        p.color = Color.WHITE
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("#$invoiceNo  •  $dateStr", pw - 32f, 70f, p)

        // Bill To section
        p.textAlign = Paint.Align.LEFT
        p.color = Color.rgb(100, 110, 125)
        p.textSize = 10f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("BILL TO", 32f, 140f, p)

        p.color = Color.rgb(20, 24, 32)
        p.textSize = 14f
        c.drawText(customerName.ifBlank { "Walk-in Customer" }, 32f, 158f, p)
        p.textSize = 11f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText(customerPhone, 32f, 174f, p)

        // Table Header
        var y = 210f
        val thPaint = Paint().apply { color = Color.rgb(236, 240, 248) }
        c.drawRect(32f, y - 16f, pw - 32f, y + 10f, thPaint)
        p.color = Color.rgb(24, 30, 44)
        p.textSize = 11f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("ITEM", 40f, y, p)
        p.textAlign = Paint.Align.RIGHT
        c.drawText("QTY", 370f, y, p)
        c.drawText("RATE", 455f, y, p)
        c.drawText("TOTAL", pw - 40f, y, p)

        // Rows
        val linePaint = Paint().apply { color = Color.rgb(220, 224, 232); strokeWidth = 1f }
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        var subtotal = 0.0
        items.forEach { item ->
            y += 28f
            if (y > 620f) return@forEach
            subtotal += item.total
            p.textAlign = Paint.Align.LEFT
            p.color = Color.rgb(24, 28, 36)
            c.drawText(item.name.take(36), 40f, y, p)
            p.textAlign = Paint.Align.RIGHT
            c.drawText(UtilityToolsEngine.formatNumber(item.qty), 370f, y, p)
            c.drawText(UtilityToolsEngine.formatMoney(item.price), 455f, y, p)
            c.drawText(UtilityToolsEngine.formatMoney(item.total), pw - 40f, y, p)
            c.drawLine(32f, y + 8f, pw - 32f, y + 8f, linePaint)
        }

        val discountAmt = subtotal * (discountPct.coerceIn(0.0, 100.0) / 100.0)
        val afterDisc = (subtotal - discountAmt).coerceAtLeast(0.0)
        val gstAmt = afterDisc * (gstPct.coerceIn(0.0, 100.0) / 100.0)
        val grandTotal = afterDisc + gstAmt

        y = max(y + 42f, 440f)
        fun drawSumRow(label: String, amount: String, bold: Boolean = false, color: Int = Color.rgb(30, 35, 45)) {
            p.textAlign = Paint.Align.RIGHT
            p.color = color
            p.textSize = if (bold) 14f else 11.5f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, if (bold) Typeface.BOLD else Typeface.NORMAL)
            c.drawText(label, 455f, y, p)
            c.drawText(amount, pw - 40f, y, p)
            y += if (bold) 26f else 20f
        }
        drawSumRow("Subtotal:", UtilityToolsEngine.formatMoney(subtotal))
        if (discountPct > 0.0) drawSumRow("Discount (${UtilityToolsEngine.formatNumber(discountPct)}%):", "- ${UtilityToolsEngine.formatMoney(discountAmt)}", color = Color.rgb(16, 135, 70))
        if (gstPct > 0.0) drawSumRow("GST (${UtilityToolsEngine.formatNumber(gstPct)}%):", UtilityToolsEngine.formatMoney(gstAmt))
        val totalBg = Paint().apply { color = Color.rgb(24, 30, 44) }
        c.drawRoundRect(RectF(330f, y - 16f, pw - 32f, y + 16f), 6f, 6f, totalBg)
        p.textAlign = Paint.Align.RIGHT
        p.color = Color.rgb(255, 214, 0)
        p.textSize = 13.5f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText("TOTAL:  ${UtilityToolsEngine.formatMoney(grandTotal)}", pw - 42f, y + 5f, p)

        // Notes & Footer
        if (notes.isNotBlank()) {
            p.textAlign = Paint.Align.LEFT
            p.color = Color.rgb(80, 90, 105)
            p.textSize = 10.5f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            drawLeftMultiline(c, "Notes: $notes", 32f, 700f, pw - 64, p)
        }
        p.textAlign = Paint.Align.CENTER
        p.color = Color.rgb(140, 148, 160)
        p.textSize = 10f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        c.drawText("Thank you for your business!", pw / 2f, ph - 32f, p)

        doc.finishPage(page)
        val file = File(outputDir(context), "${sanitizeFileName(heading)}_${sanitizeFileName(invoiceNo)}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    // ---------- 3. Resume / CV PDF ----------

    fun createResumePdf(context: Context, data: ResumeData): File {
        val doc = PdfDocument()
        val pw = 595
        val ph = 842
        val page = doc.startPage(PdfDocument.PageInfo.Builder(pw, ph, 1).create())
        val c = page.canvas
        c.drawColor(Color.WHITE)

        // Sidebar header band
        val accentPaint = Paint().apply { color = data.accentColor }
        c.drawRect(0f, 0f, pw.toFloat(), 118f, accentPaint)

        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        p.color = Color.WHITE
        p.textSize = 26f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        c.drawText(data.fullName.ifBlank { "Your Full Name" }, 34f, 50f, p)

        p.textSize = 14f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        p.color = Color.argb(235, 255, 255, 255)
        c.drawText(data.role.ifBlank { "Professional Title" }, 34f, 74f, p)

        p.textSize = 10.5f
        val contactLine = listOf(data.phone, data.email, data.address).filter { it.isNotBlank() }.joinToString("  •  ")
        c.drawText(contactLine, 34f, 98f, p)

        var y = 150f
        fun section(title: String, body: String) {
            if (body.isBlank() || y > ph - 60f) return
            p.color = data.accentColor
            p.textSize = 12.5f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            c.drawText(title.uppercase(Locale.US), 34f, y, p)
            c.drawLine(34f, y + 6f, pw - 34f, y + 6f, Paint().apply { color = data.accentColor; strokeWidth = 1.5f })
            y += 22f
            p.color = Color.rgb(34, 38, 46)
            p.textSize = 11f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            y += drawLeftMultiline(c, body, 34f, y, pw - 68, p) + 20f
        }

        section("Professional Summary", data.summary)
        section("Work Experience", data.experience)
        section("Education", data.education)
        section("Key Skills", data.skills)
        section("Languages", data.languages)

        doc.finishPage(page)
        val file = File(outputDir(context), "Resume_${sanitizeFileName(data.fullName)}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    // ---------- 4. Generic Poster / Card Bitmap (Business, Greeting, Certificate, ID, Invitation) ----------

    fun renderStyledCardBitmap(
        heading: String,
        primaryTitle: String,
        subtitle: String,
        bodyLines: List<String>,
        footer: String,
        bgTop: Int,
        bgBot: Int,
        accent: Int,
        width: Int = 1080,
        height: Int = 680
    ): Bitmap {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val bg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), bgTop, bgBot, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bg)

        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            color = accent
            strokeWidth = 8f
        }
        canvas.drawRoundRect(RectF(28f, 28f, width - 28f, height - 28f), 28f, 28f, border)

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
        p.color = accent
        p.textSize = 30f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        canvas.drawText(heading.uppercase(Locale.US), width / 2f, 110f, p)

        p.color = Color.WHITE
        p.textSize = 58f
        p.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        canvas.drawText(primaryTitle.take(28), width / 2f, 210f, p)

        p.color = accent
        p.textSize = 34f
        p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        canvas.drawText(subtitle.take(40), width / 2f, 265f, p)

        var y = 350f
        p.color = Color.rgb(235, 240, 248)
        p.textSize = 30f
        bodyLines.filter { it.isNotBlank() }.forEach { line ->
            canvas.drawText(line.take(48), width / 2f, y, p)
            y += 50f
        }

        if (footer.isNotBlank()) {
            p.color = accent
            p.textSize = 26f
            p.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.ITALIC)
            canvas.drawText(footer.take(56), width / 2f, height - 72f, p)
        }
        return bmp
    }

    // ---------- 5. Text to PDF ----------

    fun createTextPdf(context: Context, title: String, body: String, fontSizeSp: Float = 13f): File {
        val doc = PdfDocument()
        val pw = 595
        val ph = 842
        val margin = 38
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(24, 28, 36)
            textSize = fontSizeSp.coerceIn(9f, 24f)
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(20, 26, 40)
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val fullLayout = StaticLayout.Builder.obtain(body.ifBlank { " " }, 0, body.ifBlank { " " }.length, tp, pw - margin * 2)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.18f)
            .build()

        var lineIdx = 0
        var pageNum = 1
        while (lineIdx < fullLayout.lineCount) {
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pw, ph, pageNum).create())
            val c = page.canvas
            c.drawColor(Color.WHITE)
            var y = 50f
            if (pageNum == 1 && title.isNotBlank()) {
                c.drawText(title.take(44), margin.toFloat(), y, titlePaint)
                y += 30f
            }
            val startLine = lineIdx
            while (lineIdx < fullLayout.lineCount) {
                val lineHeight = fullLayout.getLineBottom(lineIdx) - fullLayout.getLineTop(lineIdx)
                if (y + lineHeight > ph - 40f && lineIdx > startLine) break
                val startChar = fullLayout.getLineStart(lineIdx)
                val endChar = fullLayout.getLineEnd(lineIdx)
                c.drawText(body.substring(startChar, endChar).trimEnd('\n'), margin.toFloat(), y + lineHeight * 0.78f, tp)
                y += lineHeight
                lineIdx++
            }
            doc.finishPage(page)
            pageNum++
        }

        val file = File(outputDir(context), "${sanitizeFileName(title)}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    // ---------- 6. Images to PDF ----------

    fun createImagesPdf(context: Context, uris: List<Uri>, baseName: String = "PhotosPDF"): File? {
        if (uris.isEmpty()) return null
        val doc = PdfDocument()
        val pw = 595
        val ph = 842
        var added = 0
        uris.forEachIndexed { idx, uri ->
            val bmp = decodeUriScaled(context, uri, 1280) ?: return@forEachIndexed
            val page = doc.startPage(PdfDocument.PageInfo.Builder(pw, ph, idx + 1).create())
            val c = page.canvas
            c.drawColor(Color.WHITE)
            val s = min((pw - 32f) / bmp.width.coerceAtLeast(1), (ph - 32f) / bmp.height.coerceAtLeast(1))
            val dw = bmp.width * s
            val dh = bmp.height * s
            c.drawBitmap(bmp, null, RectF((pw - dw) / 2f, (ph - dh) / 2f, (pw + dw) / 2f, (ph + dh) / 2f), Paint(Paint.FILTER_BITMAP_FLAG))
            doc.finishPage(page)
            bmp.recycle()
            added++
        }
        if (added == 0) {
            doc.close()
            return null
        }
        val file = File(outputDir(context), "${sanitizeFileName(baseName)}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    // ---------- 7. PDF Renderer / Merge / Split / Extract / Rotate / Watermark ----------

    private fun copyUriToTempFile(context: Context, uri: Uri, name: String): File? = runCatching {
        val f = File(outputDir(context), "$name.pdf")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(f).use { output -> input.copyTo(output) }
        } ?: return null
        f
    }.getOrNull()

    fun getPdfPageCount(context: Context, uri: Uri): Pair<Int, Long>? = runCatching {
        val tmp = copyUriToTempFile(context, uri, "inspect_tmp") ?: return null
        val pfd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)
        val count = renderer.pageCount
        renderer.close()
        pfd.close()
        count to tmp.length()
    }.getOrNull()

    fun renderPdfPage(context: Context, uri: Uri, pageIndex: Int, maxDim: Int = 1200): Bitmap? = runCatching {
        val tmp = copyUriToTempFile(context, uri, "view_tmp") ?: return null
        val pfd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)
        val safeIdx = pageIndex.coerceIn(0, (renderer.pageCount - 1).coerceAtLeast(0))
        val page = renderer.openPage(safeIdx)
        val scale = min(maxDim.toFloat() / page.width.coerceAtLeast(1), maxDim.toFloat() / page.height.coerceAtLeast(1)).coerceAtMost(2.5f)
        val bmp = Bitmap.createBitmap((page.width * scale).toInt().coerceAtLeast(1), (page.height * scale).toInt().coerceAtLeast(1), Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.WHITE)
        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        renderer.close()
        pfd.close()
        bmp
    }.getOrNull()

    fun transformPdf(
        context: Context,
        uris: List<Uri>,
        pageRange: IntRange? = null,
        rotateDeg: Int = 0,
        watermarkText: String? = null,
        outputName: String = "EditedPDF"
    ): File? = runCatching {
        val doc = PdfDocument()
        var outPage = 1
        uris.forEachIndexed { uIdx, uri ->
            val tmp = copyUriToTempFile(context, uri, "src_$uIdx") ?: return@forEachIndexed
            val pfd = ParcelFileDescriptor.open(tmp, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            val range = pageRange?.let { (it.first.coerceAtLeast(0))..(it.last.coerceAtMost(renderer.pageCount - 1)) }
                ?: (0 until renderer.pageCount)
            for (i in range) {
                val p = renderer.openPage(i)
                val bw = (p.width * 1.5f).toInt().coerceIn(300, 1400)
                val bh = (p.height * 1.5f).toInt().coerceIn(300, 1800)
                val bmp = Bitmap.createBitmap(bw, bh, Bitmap.Config.ARGB_8888)
                bmp.eraseColor(Color.WHITE)
                p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                p.close()

                val finalBmp = if (rotateDeg != 0) {
                    val m = Matrix().apply { postRotate(rotateDeg.toFloat()) }
                    Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, m, true).also {
                        if (it !== bmp) bmp.recycle()
                    }
                } else bmp

                val pageInfo = PdfDocument.PageInfo.Builder(finalBmp.width, finalBmp.height, outPage++).create()
                val outP = doc.startPage(pageInfo)
                outP.canvas.drawBitmap(finalBmp, 0f, 0f, null)

                if (!watermarkText.isNullOrBlank()) {
                    val wm = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.argb(72, 200, 30, 50)
                        textSize = (min(finalBmp.width, finalBmp.height) * 0.08f).coerceAtLeast(24f)
                        typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    outP.canvas.save()
                    outP.canvas.rotate(-35f, finalBmp.width / 2f, finalBmp.height / 2f)
                    outP.canvas.drawText(watermarkText, finalBmp.width / 2f, finalBmp.height / 2f, wm)
                    outP.canvas.restore()
                }
                doc.finishPage(outP)
                finalBmp.recycle()
            }
            renderer.close()
            pfd.close()
        }
        if (outPage == 1) {
            doc.close()
            return null
        }
        val outFile = File(outputDir(context), "${sanitizeFileName(outputName)}_${System.currentTimeMillis()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        outFile
    }.getOrNull()

    // ---------- 8. Photo Tools ----------

    fun decodeUriScaled(context: Context, uri: Uri, maxDim: Int = 1280): Bitmap? = runCatching {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (max(bounds.outWidth / sample, bounds.outHeight / sample) > maxDim * 2) sample *= 2
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return null
        val soft = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && decoded.config == Bitmap.Config.HARDWARE) {
            decoded.copy(Bitmap.Config.ARGB_8888, false).also { decoded.recycle() }
        } else decoded
        val scale = min(1f, maxDim.toFloat() / max(soft.width, soft.height).coerceAtLeast(1))
        if (scale < 0.99f) {
            Bitmap.createScaledBitmap(soft, (soft.width * scale).toInt().coerceAtLeast(1), (soft.height * scale).toInt().coerceAtLeast(1), true)
                .also { if (it !== soft) soft.recycle() }
        } else soft
    }.getOrNull()

    fun applyPhotoFilter(src: Bitmap, filterName: String): Bitmap {
        val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
        val c = Canvas(out)
        val cm = ColorMatrix()
        when (filterName) {
            "B&W" -> cm.setSaturation(0f)
            "Sepia" -> {
                cm.setSaturation(0f)
                val sepia = ColorMatrix(floatArrayOf(
                    1f, 0f, 0f, 0f, 35f,
                    0f, 0.92f, 0f, 0f, 18f,
                    0f, 0f, 0.72f, 0f, -15f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(sepia)
            }
            "Warm" -> cm.set(floatArrayOf(1.12f, 0f, 0f, 0f, 16f, 0f, 1.02f, 0f, 0f, 6f, 0f, 0f, 0.88f, 0f, -8f, 0f, 0f, 0f, 1f, 0f))
            "Cool" -> cm.set(floatArrayOf(0.9f, 0f, 0f, 0f, -8f, 0f, 1.02f, 0f, 0f, 6f, 0f, 0f, 1.15f, 0f, 18f, 0f, 0f, 0f, 1f, 0f))
            "Contrast" -> cm.set(floatArrayOf(1.35f, 0f, 0f, 0f, -35f, 0f, 1.35f, 0f, 0f, -35f, 0f, 0f, 1.35f, 0f, -35f, 0f, 0f, 0f, 1f, 0f))
            "Invert" -> cm.set(floatArrayOf(-1f, 0f, 0f, 0f, 255f, 0f, -1f, 0f, 0f, 255f, 0f, 0f, -1f, 0f, 255f, 0f, 0f, 0f, 1f, 0f))
        }
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { colorFilter = ColorMatrixColorFilter(cm) }
        c.drawBitmap(src, 0f, 0f, paint)
        return out
    }

    fun rotateFlipBitmap(src: Bitmap, rotateDeg: Float, flipH: Boolean, flipV: Boolean): Bitmap {
        val m = Matrix().apply {
            postScale(if (flipH) -1f else 1f, if (flipV) -1f else 1f)
            postRotate(rotateDeg)
        }
        return Bitmap.createBitmap(src, 0, 0, src.width, src.height, m, true)
    }

    // ---------- Helpers ----------

    private fun drawCenteredMultiline(canvas: Canvas, text: String, cx: Float, startY: Float, maxWidth: Int, paint: Paint) {
        val tp = TextPaint(paint).apply { textAlign = Paint.Align.LEFT }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, maxWidth.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(4f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(cx - maxWidth / 2f, startY)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawLeftMultiline(canvas: Canvas, text: String, x: Float, startY: Float, maxWidth: Int, paint: Paint): Float {
        val tp = TextPaint(paint).apply { textAlign = Paint.Align.LEFT }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, maxWidth.coerceAtLeast(100))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(3f, 1.15f)
            .build()
        canvas.save()
        canvas.translate(x, startY)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }
}
