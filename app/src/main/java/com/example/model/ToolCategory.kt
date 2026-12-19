package com.example.model

import androidx.compose.ui.graphics.Color

enum class ToolCategory(
    val title: String,
    val subtitle: String,
    val badgeColor: Color
) {
    ALL("All Tools", "Every tool in one place", Color(0xFF6366F1)),
    ART_STUDIO("Art Studio", "Sketch, Mandala, Pixel & Wallpapers", Color(0xFFEC4899)),
    WEB_DEV("Web & HTML", "Live HTML, Portfolio, Tables & SVG", Color(0xFF0EA5E9)),
    MIND_GAMES("Mind Games", "2048, Memory, Math Blitz & Quiz Maker", Color(0xFFF59E0B)),
    DESIGN("Design & Cards", "Resumes, Weddings, Status & Thumbnails", Color(0xFFE11D48)),
    CREATOR("Creator Tools", "YouTube, SEO, Hashtags & Revenue", Color(0xFFEA580C)),
    BUSINESS("Business & Finance", "Invoices, GST, SIP, EMI & Billing", Color(0xFF10B981)),
    IMAGE("Image Tools", "Compress, Collage, Filters & Passport", Color(0xFF3B82F6)),
    PDF_DOC("PDF & Security", "PDF, Passwords, JSON & Dev Tools", Color(0xFF8B5CF6)),
    VOICE("Voice & Audio", "Voice Changer & Sound Effects", Color(0xFFF43F5E)),
    DAILY("Daily Utilities", "QR Scanner, Sci Calc, Sensors & Health", Color(0xFF06B6D4))
}
