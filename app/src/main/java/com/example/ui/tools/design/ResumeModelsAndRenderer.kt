package com.example.ui.tools.design

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.util.ImageExportUtils
import java.io.File
import java.io.FileOutputStream

enum class ResumeTemplate(
    val title: String,
    val primaryColor: Int,
    val accentColor: Int,
    val headerBg: Int,
    val sidebarLayout: Boolean
) {
    EXECUTIVE_NAVY("Executive Navy", AndroidColor.rgb(30, 58, 138), AndroidColor.rgb(37, 99, 235), AndroidColor.rgb(15, 23, 42), false),
    MODERN_TEAL("Modern Sidebar", AndroidColor.rgb(15, 118, 110), AndroidColor.rgb(20, 184, 166), AndroidColor.rgb(17, 94, 89), true),
    CLASSIC_SLATE("Minimal ATS", AndroidColor.rgb(30, 41, 59), AndroidColor.rgb(71, 85, 105), AndroidColor.rgb(241, 245, 249), false),
    ROYAL_BURGUNDY("Executive Crimson", AndroidColor.rgb(136, 19, 55), AndroidColor.rgb(225, 29, 72), AndroidColor.rgb(76, 5, 25), true)
}

enum class ResumePhotoStyle(val label: String) {
    CIRCLE("Circle"),
    ROUNDED("Rounded"),
    PORTRAIT("Portrait")
}

data class ResumeExperience(
    val id: Long,
    val role: String,
    val company: String,
    val period: String,
    val details: String
)

data class ResumeEducation(
    val id: Long,
    val degree: String,
    val institute: String,
    val year: String,
    val score: String
)

data class ResumeData(
    val fullName: String,
    val jobTitle: String,
    val email: String,
    val phone: String,
    val location: String,
    val website: String,
    val summary: String,
    val skills: List<String>,
    val languages: String,
    val certifications: String,
    val experiences: List<ResumeExperience>,
    val educations: List<ResumeEducation>,
    val showPhoto: Boolean,
    val photoStyle: ResumePhotoStyle,
    val profilePhoto: Bitmap?,
    val template: ResumeTemplate,
    val isBiodataMode: Boolean = false
)

object ResumeRenderer {

    const val PAGE_WIDTH = 1240
    const val PAGE_HEIGHT = 1754

    fun renderResumeBitmap(data: ResumeData, includeWatermark: Boolean): Bitmap {
        val base = Bitmap.createBitmap(PAGE_WIDTH, PAGE_HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(base)
        canvas.drawColor(AndroidColor.WHITE)

        if (data.template.sidebarLayout) {
            drawSidebarResume(canvas, data)
        } else {
            drawHeaderResume(canvas, data)
        }

        return if (includeWatermark) {
            ImageExportUtils.applyCornerWatermark(base, "Made with OmniTools")
        } else {
            base
        }
    }

    private fun drawHeaderResume(canvas: Canvas, data: ResumeData) {
        val template = data.template
        val isLightHeader = template == ResumeTemplate.CLASSIC_SLATE
        val headerHeight = 285f
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = template.headerBg }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), headerHeight, bgPaint)

        val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = template.accentColor }
        canvas.drawRect(0f, headerHeight - 8f, PAGE_WIDTH.toFloat(), headerHeight, accentBar)

        val hasPhoto = data.showPhoto && data.profilePhoto != null
        val textLeft = if (hasPhoto) 265f else 64f
        val textWidth = (PAGE_WIDTH - textLeft - 56f).toInt()

        if (hasPhoto && data.profilePhoto != null) {
            drawStyledPhoto(
                canvas = canvas,
                bitmap = data.profilePhoto,
                rect = RectF(56f, 44f, 232f, 220f),
                style = data.photoStyle,
                borderColor = if (isLightHeader) template.primaryColor else AndroidColor.WHITE
            )
        }

        val titleColor = if (isLightHeader) template.primaryColor else AndroidColor.WHITE
        val subtitleColor = if (isLightHeader) template.accentColor else AndroidColor.argb(230, 226, 232, 240)
        val contactColor = if (isLightHeader) AndroidColor.rgb(71, 85, 105) else AndroidColor.argb(215, 241, 245, 249)

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = titleColor
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(data.fullName.ifBlank { "Your Full Name" }, textLeft, 98f, namePaint)

        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = subtitleColor
            textSize = 27f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText(data.jobTitle.ifBlank { "Professional Title" }, textLeft, 142f, rolePaint)

        val contactParts = listOf(data.phone, data.email, data.location, data.website)
            .filter { it.isNotBlank() }
            .joinToString("  •  ")
        val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = contactColor
            textSize = 21f
        }
        drawWrappedText(canvas, contactParts, contactPaint, textLeft, 174f, textWidth)

        var y = headerHeight + 44f
        val margin = 64f
        val contentWidth = (PAGE_WIDTH - margin * 2).toInt()

        if (data.summary.isNotBlank()) {
            y = drawSectionHeading(
                canvas,
                if (data.isBiodataMode) "PERSONAL PROFILE" else "PROFESSIONAL SUMMARY",
                margin,
                y,
                contentWidth.toFloat(),
                template.primaryColor
            )
            val bodyPaint = bodyTextPaint()
            y += drawWrappedText(canvas, data.summary, bodyPaint, margin, y, contentWidth) + 28f
        }

        if (data.experiences.isNotEmpty()) {
            y = drawSectionHeading(
                canvas,
                if (data.isBiodataMode) "FAMILY & CAREER DETAILS" else "WORK EXPERIENCE",
                margin,
                y,
                contentWidth.toFloat(),
                template.primaryColor
            )
            data.experiences.forEach { exp ->
                if (y > PAGE_HEIGHT - 140) return@forEach
                y = drawExperienceBlock(canvas, exp, margin, y, contentWidth, template.primaryColor)
            }
            y += 10f
        }

        if (data.educations.isNotEmpty()) {
            y = drawSectionHeading(canvas, "EDUCATION", margin, y, contentWidth.toFloat(), template.primaryColor)
            data.educations.forEach { edu ->
                if (y > PAGE_HEIGHT - 120) return@forEach
                y = drawEducationBlock(canvas, edu, margin, y, contentWidth, template.primaryColor)
            }
            y += 12f
        }

        if (data.skills.isNotEmpty() && y < PAGE_HEIGHT - 120) {
            y = drawSectionHeading(
                canvas,
                if (data.isBiodataMode) "KEY STRENGTHS & HOBBIES" else "CORE SKILLS",
                margin,
                y,
                contentWidth.toFloat(),
                template.primaryColor
            )
            y = drawSkillPills(canvas, data.skills, margin, y, contentWidth.toFloat(), template.accentColor) + 22f
        }

        if (data.certifications.isNotBlank() && y < PAGE_HEIGHT - 100) {
            y = drawSectionHeading(
                canvas,
                if (data.isBiodataMode) "ADDRESS & ADDITIONAL INFO" else "PROJECTS & CERTIFICATIONS",
                margin,
                y,
                contentWidth.toFloat(),
                template.primaryColor
            )
            y += drawWrappedText(canvas, data.certifications, bodyTextPaint(), margin, y, contentWidth) + 20f
        }

        if (data.languages.isNotBlank() && y < PAGE_HEIGHT - 70) {
            val langPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(51, 65, 85)
                textSize = 22f
                typeface = Typeface.DEFAULT_BOLD
            }
            canvas.drawText("Languages: ${data.languages}", margin, y + 18f, langPaint)
        }
    }

    private fun drawSidebarResume(canvas: Canvas, data: ResumeData) {
        val template = data.template
        val sideW = 390f
        val sidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = template.headerBg }
        canvas.drawRect(0f, 0f, sideW, PAGE_HEIGHT.toFloat(), sidePaint)

        var sy = 56f
        val sideMargin = 36f
        val sideTextWidth = (sideW - sideMargin * 2).toInt()

        if (data.showPhoto && data.profilePhoto != null) {
            val photoLeft = (sideW - 190f) / 2f
            drawStyledPhoto(
                canvas = canvas,
                bitmap = data.profilePhoto,
                rect = RectF(photoLeft, sy, photoLeft + 190f, sy + 190f),
                style = data.photoStyle,
                borderColor = AndroidColor.WHITE
            )
            sy += 224f
        }

        val sideHeading = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(255, 255, 255, 255)
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.08f
        }
        val sideBody = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(225, 241, 245, 249)
            textSize = 20f
        }

        canvas.drawText("CONTACT", sideMargin, sy, sideHeading)
        sy += 12f
        val sideLine = Paint().apply {
            color = AndroidColor.argb(90, 255, 255, 255)
            strokeWidth = 2f
        }
        canvas.drawLine(sideMargin, sy, sideW - sideMargin, sy, sideLine)
        sy += 24f

        listOf(data.phone, data.email, data.location, data.website).filter { it.isNotBlank() }.forEach { line ->
            sy += drawWrappedText(canvas, line, sideBody, sideMargin, sy, sideTextWidth) + 12f
        }

        if (data.skills.isNotEmpty()) {
            sy += 24f
            canvas.drawText(if (data.isBiodataMode) "INTERESTS" else "SKILLS", sideMargin, sy, sideHeading)
            sy += 12f
            canvas.drawLine(sideMargin, sy, sideW - sideMargin, sy, sideLine)
            sy += 24f
            data.skills.forEach { skill ->
                if (sy > PAGE_HEIGHT - 160) return@forEach
                sy += drawWrappedText(canvas, "• $skill", sideBody, sideMargin, sy, sideTextWidth) + 8f
            }
        }

        if (data.languages.isNotBlank() && sy < PAGE_HEIGHT - 100) {
            sy += 24f
            canvas.drawText("LANGUAGES", sideMargin, sy, sideHeading)
            sy += 12f
            canvas.drawLine(sideMargin, sy, sideW - sideMargin, sy, sideLine)
            sy += 24f
            drawWrappedText(canvas, data.languages, sideBody, sideMargin, sy, sideTextWidth)
        }

        // Right Main Column
        val mainLeft = sideW + 48f
        val mainWidth = (PAGE_WIDTH - mainLeft - 52f).toInt()
        var my = 96f

        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.primaryColor
            textSize = 50f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText(data.fullName.ifBlank { "Your Full Name" }, mainLeft, my, namePaint)
        my += 44f

        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = template.accentColor
            textSize = 27f
            typeface = Typeface.DEFAULT_BOLD
        }
        canvas.drawText(data.jobTitle.ifBlank { "Professional Title" }, mainLeft, my, rolePaint)
        my += 48f

        if (data.summary.isNotBlank()) {
            my = drawSectionHeading(
                canvas,
                if (data.isBiodataMode) "ABOUT ME" else "PROFILE",
                mainLeft,
                my,
                mainWidth.toFloat(),
                template.primaryColor
            )
            my += drawWrappedText(canvas, data.summary, bodyTextPaint(), mainLeft, my, mainWidth) + 28f
        }

        if (data.experiences.isNotEmpty()) {
            my = drawSectionHeading(
                canvas,
                if (data.isBiodataMode) "FAMILY & CAREER" else "EXPERIENCE",
                mainLeft,
                my,
                mainWidth.toFloat(),
                template.primaryColor
            )
            data.experiences.forEach { exp ->
                if (my > PAGE_HEIGHT - 140) return@forEach
                my = drawExperienceBlock(canvas, exp, mainLeft, my, mainWidth, template.primaryColor)
            }
            my += 12f
        }

        if (data.educations.isNotEmpty()) {
            my = drawSectionHeading(canvas, "EDUCATION", mainLeft, my, mainWidth.toFloat(), template.primaryColor)
            data.educations.forEach { edu ->
                if (my > PAGE_HEIGHT - 110) return@forEach
                my = drawEducationBlock(canvas, edu, mainLeft, my, mainWidth, template.primaryColor)
            }
            my += 12f
        }

        if (data.certifications.isNotBlank() && my < PAGE_HEIGHT - 90) {
            my = drawSectionHeading(
                canvas,
                if (data.isBiodataMode) "ADDITIONAL INFO" else "PROJECTS & AWARDS",
                mainLeft,
                my,
                mainWidth.toFloat(),
                template.primaryColor
            )
            drawWrappedText(canvas, data.certifications, bodyTextPaint(), mainLeft, my, mainWidth)
        }
    }

    private fun drawStyledPhoto(
        canvas: Canvas,
        bitmap: Bitmap,
        rect: RectF,
        style: ResumePhotoStyle,
        borderColor: Int
    ) {
        val path = Path()
        when (style) {
            ResumePhotoStyle.CIRCLE -> path.addOval(rect, Path.Direction.CW)
            ResumePhotoStyle.ROUNDED -> path.addRoundRect(rect, 26f, 26f, Path.Direction.CW)
            ResumePhotoStyle.PORTRAIT -> path.addRoundRect(rect, 8f, 8f, Path.Direction.CW)
        }

        canvas.save()
        canvas.clipPath(path)

        val scale = maxOf(rect.width() / bitmap.width.toFloat(), rect.height() / bitmap.height.toFloat())
        val drawW = bitmap.width * scale
        val drawH = bitmap.height * scale
        val dx = rect.centerX() - drawW / 2f
        val dy = rect.centerY() - drawH / 2f
        canvas.drawBitmap(bitmap, null, RectF(dx, dy, dx + drawW, dy + drawH), Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.restore()

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = borderColor
            this.style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawPath(path, borderPaint)
    }

    private fun drawSectionHeading(
        canvas: Canvas,
        title: String,
        x: Float,
        y: Float,
        width: Float,
        color: Int
    ): Float {
        val headingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.06f
        }
        canvas.drawText(title, x, y, headingPaint)
        val lineY = y + 10f
        val linePaint = Paint().apply {
            this.color = AndroidColor.argb(70, AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))
            strokeWidth = 2.5f
        }
        canvas.drawLine(x, lineY, x + width, lineY, linePaint)
        return lineY + 24f
    }

    private fun drawExperienceBlock(
        canvas: Canvas,
        exp: ResumeExperience,
        x: Float,
        startY: Float,
        width: Int,
        accentColor: Int
    ): Float {
        var y = startY
        val rolePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(15, 23, 42)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
        }
        val periodPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(exp.role.ifBlank { "Role" }, x, y + 18f, rolePaint)
        if (exp.period.isNotBlank()) {
            canvas.drawText(exp.period, x + width, y + 18f, periodPaint)
        }
        y += 30f

        if (exp.company.isNotBlank()) {
            val compPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.rgb(71, 85, 105)
                textSize = 21f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            }
            canvas.drawText(exp.company, x, y + 16f, compPaint)
            y += 28f
        }

        if (exp.details.isNotBlank()) {
            y += drawWrappedText(canvas, exp.details, bodyTextPaint(), x, y, width) + 18f
        } else {
            y += 12f
        }
        return y
    }

    private fun drawEducationBlock(
        canvas: Canvas,
        edu: ResumeEducation,
        x: Float,
        startY: Float,
        width: Int,
        accentColor: Int
    ): Float {
        var y = startY
        val degPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(15, 23, 42)
            textSize = 23f
            typeface = Typeface.DEFAULT_BOLD
        }
        val yearPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(edu.degree.ifBlank { "Degree / Course" }, x, y + 18f, degPaint)
        if (edu.year.isNotBlank()) {
            canvas.drawText(edu.year, x + width, y + 18f, yearPaint)
        }
        y += 28f

        val instText = listOf(edu.institute, edu.score).filter { it.isNotBlank() }.joinToString("  •  ")
        if (instText.isNotBlank()) {
            y += drawWrappedText(canvas, instText, bodyTextPaint(), x, y, width) + 16f
        } else {
            y += 10f
        }
        return y
    }

    private fun drawSkillPills(
        canvas: Canvas,
        skills: List<String>,
        startX: Float,
        startY: Float,
        maxWidth: Float,
        accentColor: Int
    ): Float {
        var x = startX
        var y = startY
        val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(15, 23, 42)
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
        }
        val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(26, AndroidColor.red(accentColor), AndroidColor.green(accentColor), AndroidColor.blue(accentColor))
        }
        val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(110, AndroidColor.red(accentColor), AndroidColor.green(accentColor), AndroidColor.blue(accentColor))
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }

        val pillH = 40f
        skills.forEach { skill ->
            val tw = textPaint.measureText(skill)
            val pw = tw + 30f
            if (x + pw > startX + maxWidth) {
                x = startX
                y += pillH + 12f
            }
            val rect = RectF(x, y, x + pw, y + pillH)
            canvas.drawRoundRect(rect, 18f, 18f, pillBg)
            canvas.drawRoundRect(rect, 18f, 18f, pillBorder)
            val fm = textPaint.fontMetrics
            val textY = rect.centerY() - (fm.ascent + fm.descent) / 2f
            canvas.drawText(skill, x + 15f, textY, textPaint)
            x += pw + 12f
        }
        return y + pillH
    }

    private fun bodyTextPaint(): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(51, 65, 85)
        textSize = 21.5f
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int
    ): Float {
        if (text.isBlank() || width <= 0) return 0f
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(4f, 1.08f)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    fun exportResumePdf(context: Context, bitmap: Bitmap): File? {
        return try {
            val document = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
            val page = document.startPage(pageInfo)
            page.canvas.drawBitmap(bitmap, null, Rect(0, 0, 595, 842), Paint(Paint.FILTER_BITMAP_FLAG))
            document.finishPage(page)

            val outDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val file = File(outDir, "OmniTools_Resume_${System.currentTimeMillis()}.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
            }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
