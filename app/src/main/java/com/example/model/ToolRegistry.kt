package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.ChangeCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Discount
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FilterVintage
import androidx.compose.material.icons.filled.FindReplace
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HighQuality
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LocalGasStation
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Percent
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PriceChange
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Savings
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.Tag
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Style
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material.icons.filled.Web
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.ui.graphics.Color
import androidx.core.app.NotificationCompat

object ToolRegistry {
    val allTools: List<ToolItem> = listOf(
        ToolItem(
            id = "resume_maker",
            title = "Pro Resume & CV Builder",
            description = "Build ATS & executive resumes with Profile Photo upload, Experience, Skills & print-ready A4 PDF export",
            category = ToolCategory.DESIGN,
            icon = Icons.Default.ContactPage,
            iconColor = Color(0xFF2563EB),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "wedding_card",
            title = "Wedding Card Maker",
            description = "Design royal wedding invitation cards with Ganpati Bappa, Dulha-Dulhan & Shehnai clipart, venues & themes",
            category = ToolCategory.DESIGN,
            icon = Icons.Default.Favorite,
            iconColor = Color(0xFFF04E37),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "image_to_pdf_quick",
            title = "Photo to PDF Tools",
            description = "Snap photos with Camera or select from Gallery, rotate & enhance with doc filters, and export clean PDF",
            category = ToolCategory.PDF_DOC,
            icon = Icons.Default.PictureAsPdf,
            iconColor = Color(0xFFE53935),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "fonts_maker",
            title = "Fonts Maker & Text Art",
            description = "Design 23+ multiple fancy fonts, coloured text art cards, copy unicode fonts for Instagram Bio & WhatsApp",
            category = ToolCategory.DESIGN,
            icon = Icons.Default.TextFields,
            iconColor = Color(0xFF8E24AA),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "status_maker",
            title = "Status Maker Tools",
            description = "Create trending WhatsApp & Instagram status cards with motivational quotes, gradients & aesthetic styles",
            category = ToolCategory.DESIGN,
            icon = Icons.Default.CardGiftcard,
            iconColor = Color(0xFFFB8C00),
            isFeatured = true,
            isPopular = false
        ),
        ToolItem(
            id = "invitation_card",
            title = "Invitation Card Maker",
            description = "Craft Birthday, Anniversary, Housewarming & Event invitations with festive templates & live export",
            category = ToolCategory.DESIGN,
            icon = Icons.Default.Cake,
            iconColor = Color(0xFF8E24AA),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "reels_maker",
            title = "Reels Maker Tools",
            description = "9:16 vertical story & reel graphics editor with viral hook titles, badges & aesthetic gradients",
            category = ToolCategory.DESIGN,
            icon = Icons.Default.Movie,
            iconColor = Color(0xFFA838D7),
            isFeatured = true,
            isPopular = false
        ),
        ToolItem(
            id = "yt_thumbnail",
            title = "YouTube Thumbnail Maker",
            description = "16:9 high-CTR thumbnail designer with bold headlines, action badges, safe-zone overlays & backgrounds",
            category = ToolCategory.DESIGN,
            icon = Icons.Default.Videocam,
            iconColor = Color(0xFFEF4444),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "yt_title_gen",
            title = "YouTube Title Generator",
            description = "Generate catchy, high-CTR titles tailored for your niche and video keywords",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.EditNote,
            iconColor = Color(0xFFEF4444),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "yt_desc_gen",
            title = "YouTube Description Generator",
            description = "Generate SEO-optimized descriptions with timestamps, about sections, social links & hashtags",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.Description,
            iconColor = Color(0xFFF97316),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "hashtag_gen",
            title = "Hashtag Generator",
            description = "Find high-performing hashtags for Instagram Reels, YouTube Shorts, and TikTok with 1-tap copy",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.Tag,
            iconColor = Color(0xFF3B82F6),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "tag_gen",
            title = "Tag Generator",
            description = "SEO video tags generator with 500-character limit counter and comma-separated export",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.LocalOffer,
            iconColor = Color(0xFF06B6D4),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "thumbnail_size",
            title = "Thumbnail Size Tool",
            description = "1280x720 dimension inspector, aspect ratio guides and timecode safe-zone checker",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.AspectRatio,
            iconColor = Color(0xFF8E24AA),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "video_file_size",
            title = "Video File Size Calculator",
            description = "Estimate output file size from bitrate, video resolution, duration & frame rate",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.VideoFile,
            iconColor = Color(0xFF10B981),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "yt_revenue_calc",
            title = "YouTube Revenue Calculator",
            description = "Calculate estimated daily, monthly and yearly earnings based on views and CPM",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.MonetizationOn,
            iconColor = Color(0xFF10B981),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "cpm_rpm_calc",
            title = "CPM / RPM Calculator",
            description = "Calculate Cost Per Mille (CPM) and Revenue Per Mille (RPM) from total views and income",
            category = ToolCategory.CREATOR,
            icon = Icons.AutoMirrored.Filled.TrendingUp,
            iconColor = Color(0xFF6366F1),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "shorts_title_gen",
            title = "Shorts Title Generator",
            description = "Ultra-short viral titles under 50 characters optimized for the Shorts feed",
            category = ToolCategory.CREATOR,
            icon = Icons.Default.Subtitles,
            iconColor = Color(0xFFF04E37),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "ig_caption_gen",
            title = "Instagram Caption Generator",
            description = "Generate aesthetic Instagram captions with catchy hooks, body, emojis and call-to-actions",
            category = ToolCategory.CREATOR,
            icon = Icons.AutoMirrored.Filled.Chat,
            iconColor = Color(0xFFD946EF),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "invoice_maker",
            title = "Invoice & Bill Maker",
            description = "Professional invoice generator with GST number, multi-product line items, tax breakdown & PDF share",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.Receipt,
            iconColor = Color(0xFF10B981),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "gst_calc",
            title = "GST Calculator",
            description = "Add GST or Remove GST (Inclusive/Exclusive) with 3%, 5%, 12%, 18%, 28% CGST & SGST breakdown",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.Calculate,
            iconColor = Color(0xFF0284C7),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "profit_margin",
            title = "Profit Margin Calculator",
            description = "Compute gross profit, net profit margin %, markup % from cost and selling price",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.PriceChange,
            iconColor = Color(0xFF22C55E),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "discount_calc",
            title = "Discount Calculator",
            description = "Calculate exact discounted price, total savings and effective percentage off",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.Discount,
            iconColor = Color(0xFFF43F5E),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "emi_calc",
            title = "EMI Calculator",
            description = "Calculate monthly loan EMI, total interest payable and amortization breakdown",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.AccountBalance,
            iconColor = Color(0xFF7C3AED),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "salary_calc",
            title = "Salary Calculator",
            description = "Calculate In-Hand take-home salary from Gross CTC with PF, HRA and deductions",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.Work,
            iconColor = Color(0xFF0D9488),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "loan_calc",
            title = "Loan Calculator",
            description = "Estimate total repayment, interest cost and comparison for personal or home loans",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.AttachMoney,
            iconColor = Color(0xFF16A34A),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "percentage_calc",
            title = "Percentage Calculator",
            description = "4-in-1 percentage tool: What is X% of Y, % change, and fraction percentages",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.Percent,
            iconColor = Color(0xFF4F46E5),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "tax_calc",
            title = "Tax Calculator",
            description = "Quick income tax estimate and slab deductions comparison",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.Calculate,
            iconColor = Color(0xFFEA580C),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "tip_calc",
            title = "Tip Calculator",
            description = "Calculate bill tip percentage and split expenses easily among multiple people",
            category = ToolCategory.BUSINESS,
            icon = Icons.Default.PriceChange,
            iconColor = Color(0xFF059669),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "image_compressor",
            title = "Image Compressor",
            description = "Reduce image file size by up to 90% without visible quality loss, with live KB comparison",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.Compress,
            iconColor = Color(0xFF3B82F6),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "image_resizer",
            title = "Image Resizer",
            description = "Resize photo dimensions by width, height or scale percentage while locking aspect ratio",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.Straighten,
            iconColor = Color(0xFF059669),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "format_converter",
            title = "JPG ↔ PNG Converter",
            description = "Convert photos instantly between JPG and PNG formats with high-fidelity encoding",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.Transform,
            iconColor = Color(0xFF0284C7),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "image_cropper",
            title = "Image Cropper",
            description = "Crop images to standard social aspect ratios (1:1, 4:5, 16:9, 9:16)",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.Crop,
            iconColor = Color(0xFF7C3AED),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "passport_photo",
            title = "Passport Photo Maker",
            description = "Create official 35x45mm / 2x2 inch passport photos with studio background changer & 6-photo print sheet",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.CameraAlt,
            iconColor = Color(0xFF22C55E),
            isFeatured = true,
            isPopular = false
        ),
        ToolItem(
            id = "photo_size_calc",
            title = "Photo Size Converter",
            description = "Convert pixels to inches/cm at 72, 150, 300 DPI for high-precision printing",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.FormatSize,
            iconColor = Color(0xFF0D9488),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "blur_image",
            title = "Blur Image",
            description = "Add smooth gaussian blur filter to images with real-time intensity slider",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.BlurOn,
            iconColor = Color(0xFFDB2777),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "image_quality",
            title = "Image Quality Checker",
            description = "Analyze image resolution, megapixels, aspect ratio and print compatibility rating",
            category = ToolCategory.IMAGE,
            icon = Icons.Default.HighQuality,
            iconColor = Color(0xFF4F46E5),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "pdf_merger",
            title = "PDF Merger & Splitter",
            description = "Combine multiple PDF documents together or extract selected pages",
            category = ToolCategory.PDF_DOC,
            icon = Icons.Default.Layers,
            iconColor = Color(0xFF8B5CF6),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "text_to_pdf",
            title = "Text → PDF Maker",
            description = "Type or paste formatted text, add titles & headers, and export a clean PDF document",
            category = ToolCategory.PDF_DOC,
            icon = Icons.Default.PictureAsPdf,
            iconColor = Color(0xFFE53935),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "word_counter",
            title = "Word Counter",
            description = "Live counts for words, characters (with/without spaces), sentences, paragraphs & reading time",
            category = ToolCategory.PDF_DOC,
            icon = Icons.Default.TextFields,
            iconColor = Color(0xFF22C55E),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "character_counter",
            title = "Character Counter",
            description = "Check character lengths against Twitter (280), SMS (160) and SEO meta title limits",
            category = ToolCategory.PDF_DOC,
            icon = Icons.Default.EditNote,
            iconColor = Color(0xFF0284C7),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "case_converter",
            title = "Case Converter",
            description = "Convert text between UPPERCASE, lowercase, Title Case, camelCase, snake_case & kebab-case",
            category = ToolCategory.PDF_DOC,
            icon = Icons.Default.ChangeCircle,
            iconColor = Color(0xFFF43F5E),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "voice_changer",
            title = "Voice Changer Tools",
            description = "Record voice and apply hilarious & cool filters: Chipmunk, Deep Monster, Robot, Helium & Slow-Mo",
            category = ToolCategory.VOICE,
            icon = Icons.Default.RecordVoiceOver,
            iconColor = Color(0xFFF43F5E),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "qr_generator",
            title = "QR Code Generator",
            description = "Generate custom QR codes for Website URLs, Text, WiFi, UPI Payments & Phone numbers",
            category = ToolCategory.DAILY,
            icon = Icons.Default.QrCode,
            iconColor = Color(0xFF0284C7),
            isFeatured = true,
            isPopular = true
        ),
        ToolItem(
            id = "barcode_generator",
            title = "Barcode Generator",
            description = "Generate standard Code 128 barcodes with custom text labels, ready to scan and share",
            category = ToolCategory.DAILY,
            icon = Icons.Default.CenterFocusStrong,
            iconColor = Color(0xFF22C55E),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "age_calculator",
            title = "Age Calculator",
            description = "Calculate exact age in years, months, days, total hours, minutes and next birthday countdown",
            category = ToolCategory.DAILY,
            icon = Icons.Default.Cake,
            iconColor = Color(0xFFEA580C),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "date_diff_calc",
            title = "Date Difference Calculator",
            description = "Calculate elapsed days, weeks, months and working days between any two dates",
            category = ToolCategory.DAILY,
            icon = Icons.Default.CalendarMonth,
            iconColor = Color(0xFF8B5CF6),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "unit_converter",
            title = "Unit Converter",
            description = "Universal converter for Length, Weight, Temperature, Area, Speed and Volume",
            category = ToolCategory.DAILY,
            icon = Icons.Default.Category,
            iconColor = Color(0xFF06B6D4),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "currency_converter",
            title = "Currency Converter",
            description = "Quick converter between INR, USD, EUR, GBP, AED, CAD, AUD, JPY and SGD",
            category = ToolCategory.DAILY,
            icon = Icons.Default.MonetizationOn,
            iconColor = Color(0xFF10B981),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "bmi_calculator",
            title = "BMI Calculator",
            description = "Calculate Body Mass Index, health category, ideal body weight range and fitness recommendations",
            category = ToolCategory.DAILY,
            icon = Icons.Default.FitnessCenter,
            iconColor = Color(0xFFF97316),
            isFeatured = false,
            isPopular = true
        ),
        ToolItem(
            id = "timezone_converter",
            title = "Time Zone Converter",
            description = "World clock comparison across UTC, IST, EST, PST, GMT, JST and GST timezones",
            category = ToolCategory.DAILY,
            icon = Icons.Default.Language,
            iconColor = Color(0xFF4F46E5),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = NotificationCompat.CATEGORY_STOPWATCH,
            title = "Stopwatch",
            description = "High precision millisecond stopwatch with lap tracking and split time recordings",
            category = ToolCategory.DAILY,
            icon = Icons.Default.Timer,
            iconColor = Color(0xFF3B82F6),
            isFeatured = false,
            isPopular = false
        ),
        ToolItem(
            id = "countdown_timer",
            title = "Countdown Timer",
            description = "Customizable countdown timer with circular progress animation and audio alert",
            category = ToolCategory.DAILY,
            icon = Icons.Default.Alarm,
            iconColor = Color(0xFFEF4444),
            isFeatured = false,
            isPopular = false
        ),
        // --- 57 Additional Pro Tools (Total 105 Tools) ---
        ToolItem("cv_biodata_maker", "Marriage & Job Bio-Data Maker", "Create formatted Bio-Data PDF with Photo upload, family details & contact card", ToolCategory.DESIGN, Icons.Default.Badge, Color(0xFFBE185D), isFeatured = false, isPopular = true),
        ToolItem("visiting_card", "Visiting / Business Card Maker", "Design executive digital business cards with Logo/Photo & scannable QR code", ToolCategory.DESIGN, Icons.Default.Badge, Color(0xFF0F766E), isFeatured = true, isPopular = true),
        ToolItem("certificate_maker", "Certificate & Award Studio", "Create custom achievement certificates with gold seals & royal borders", ToolCategory.DESIGN, Icons.Default.WorkspacePremium, Color(0xFFD97706)),
        ToolItem("festival_poster", "Festival & Quote Poster Maker", "Design branded festive wishes & business greeting posters with photo", ToolCategory.DESIGN, Icons.Default.AutoAwesome, Color(0xFFEA580C)),
        ToolItem("meme_maker", "Meme & Viral Card Studio", "Create viral impact-font memes with your photos and handle tags", ToolCategory.DESIGN, Icons.Default.EmojiEmotions, Color(0xFF7C3AED)),
        ToolItem("signature_pad", "Digital Signature Pad", "Draw smooth handwritten signatures and export transparent PNGs for PDFs", ToolCategory.DESIGN, Icons.Default.Draw, Color(0xFF1E293B), isPopular = true),
        ToolItem("ig_grid_splitter", "Instagram 3x3 Grid Splitter", "Slice any wide photo into 3x1, 3x2, or 3x3 tiles for Instagram profile grids", ToolCategory.DESIGN, Icons.Default.GridView, Color(0xFFD946EF)),
        ToolItem("dp_border_maker", "Profile DP Glow Frame Maker", "Add Instagram glow, Neon cyan, or Royal gold circular borders to your DP", ToolCategory.DESIGN, Icons.Default.Brush, Color(0xFFEC4899)),

        ToolItem("wa_direct_chat", "WhatsApp Direct Chat", "Start WhatsApp chats directly without saving phone numbers to contacts", ToolCategory.CREATOR, Icons.AutoMirrored.Filled.Send, Color(0xFF16A34A), isFeatured = true, isPopular = true),
        ToolItem("text_repeater", "Text Repeater (500x)", "Repeat any message or emoji up to 500 times with numbering & instant share", ToolCategory.CREATOR, Icons.Default.Repeat, Color(0xFF3B82F6)),
        ToolItem("stylish_gaming_name", "Stylish Gaming Name Maker", "Generate BGMI, Free Fire & IG fancy unicode names with pro symbols", ToolCategory.CREATOR, Icons.Default.AutoAwesome, Color(0xFF9333EA), isPopular = true),
        ToolItem("emoji_text_art", "Emoji & Symbol Art Maker", "Convert words into bold emoji banners & decorative social media dividers", ToolCategory.CREATOR, Icons.Default.EmojiEmotions, Color(0xFFF59E0B)),
        ToolItem("invisible_text", "Invisible Blank Message", "Generate zero-width blank messages for WhatsApp & clean IG bio spacing", ToolCategory.CREATOR, Icons.Default.Subtitles, Color(0xFF64748B)),
        ToolItem("teleprompter", "Video Script Teleprompter", "Auto-scrolling script prompter with speed WPM, text size & mirror mode", ToolCategory.CREATOR, Icons.Default.Videocam, Color(0xFFDC2626), isPopular = true),
        ToolItem("yt_channel_name", "Channel & Brand Name Maker", "Generate unique YouTube channel names and @handles from your niche", ToolCategory.CREATOR, Icons.Default.EditNote, Color(0xFF2563EB)),
        ToolItem("seo_slug_gen", "SEO URL & UTM Link Builder", "Generate clean SEO article slugs and UTM campaign tracking links", ToolCategory.CREATOR, Icons.Default.Link, Color(0xFF0D9488)),

        ToolItem("sip_calc", "SIP & Mutual Fund Calculator", "Calculate wealth corpus with annual Step-Up % and invested vs gain chart", ToolCategory.BUSINESS, Icons.AutoMirrored.Filled.TrendingUp, Color(0xFF16A34A), isPopular = true),
        ToolItem("fd_rd_calc", "FD & RD Maturity Calculator", "Compute Fixed Deposit & Recurring Deposit interest with quarterly compounding", ToolCategory.BUSINESS, Icons.Default.AccountBalance, Color(0xFF0284C7)),
        ToolItem("compound_interest", "Compound Interest Pro", "Calculate interest across monthly, quarterly, half-yearly & yearly compounding", ToolCategory.BUSINESS, Icons.Default.Calculate, Color(0xFF4F46E5)),
        ToolItem("ppf_calc", "PPF Retirement Calculator", "Plan 15–35 year tax-free Public Provident Fund maturity corpus", ToolCategory.BUSINESS, Icons.Default.Savings, Color(0xFF059669)),
        ToolItem("jewellery_calc", "Gold Jewellery Price Calc", "Calculate 24K/22K/18K gold bill with making charges and 3% GST breakdown", ToolCategory.BUSINESS, Icons.Default.MonetizationOn, Color(0xFFD97706), isPopular = true),
        ToolItem("split_bill", "Trip & Group Bill Splitter", "Split group expenses fairly and calculate exact Who-Owes-Whom settlements", ToolCategory.BUSINESS, Icons.Default.Groups, Color(0xFF7C3AED), isPopular = true),
        ToolItem("fuel_mileage", "Fuel Cost & Mileage Pro", "Estimate trip fuel requirement, total cost and cost-per-km accurately", ToolCategory.BUSINESS, Icons.Default.LocalGasStation, Color(0xFFEA580C)),
        ToolItem("electricity_bill", "Electricity Bill Estimator", "Estimate monthly electricity bill from consumed kWh units and fixed load", ToolCategory.BUSINESS, Icons.Default.Bolt, Color(0xFFEAB308)),
        ToolItem("currency_denomination", "Cash Denomination Counter", "Count ₹500 to ₹1 currency notes and coins with instant grand total", ToolCategory.BUSINESS, Icons.Default.Payments, Color(0xFF15803D)),
        ToolItem("roi_cagr_calc", "ROI & CAGR Calculator", "Calculate annualized CAGR return percentage from initial and final value", ToolCategory.BUSINESS, Icons.Default.Percent, Color(0xFF0369A1)),

        ToolItem("photo_collage", "Photo Collage Maker", "Combine 2 to 4 photos into clean grid collages with custom spacing & export", ToolCategory.IMAGE, Icons.Default.PhotoLibrary, Color(0xFF2563EB), isPopular = true),
        ToolItem("photo_filters", "Pro Photo Filters Studio", "Apply Noir B&W, Vintage Sepia, Warm Glow, Cool Cyan & Vivid HDR filters", ToolCategory.IMAGE, Icons.Default.FilterVintage, Color(0xFFDB2777)),
        ToolItem("photo_watermark", "Custom Watermark Adder", "Protect your photos with custom brand text or diagonal tiled watermarks", ToolCategory.IMAGE, Icons.Default.Shield, Color(0xFF0F766E)),
        ToolItem("rotate_flip_photo", "Rotate, Flip & Polaroid", "Rotate 90°, mirror flip images and wrap photos in classic Polaroid frames", ToolCategory.IMAGE, Icons.AutoMirrored.Filled.RotateRight, Color(0xFF7C3AED)),
        ToolItem("color_picker_photo", "Color Picker & Palette Studio", "Extract dominant HEX & RGB color palettes from any gallery image", ToolCategory.IMAGE, Icons.Default.ColorLens, Color(0xFFF43F5E), isPopular = true),
        ToolItem("exif_viewer", "Photo EXIF & Privacy Cleaner", "Inspect camera metadata and export a clean copy stripped of GPS/EXIF data", ToolCategory.IMAGE, Icons.Default.Shield, Color(0xFF0284C7)),

        ToolItem("password_gen", "Password & Strength Studio", "Generate unbreakable random passwords with entropy bits & crack strength meter", ToolCategory.PDF_DOC, Icons.Default.Password, Color(0xFF16A34A), isPopular = true),
        ToolItem("text_encryptor", "Message Encryptor & Base64", "Lock secret messages with passphrase encryption plus Base64 & URL encoding", ToolCategory.PDF_DOC, Icons.Default.Lock, Color(0xFFDC2626)),
        ToolItem("line_cleaner", "Line Cleaner & Sorter", "Remove duplicate lines, strip empty lines, add numbers & sort A–Z", ToolCategory.PDF_DOC, Icons.Default.EditNote, Color(0xFF2563EB)),
        ToolItem("find_replace_text", "Find & Replace Pro", "Bulk find and replace words across large text with case-sensitive toggle", ToolCategory.PDF_DOC, Icons.Default.FindReplace, Color(0xFF9333EA)),
        ToolItem("morse_binary", "Morse & Binary Translator", "Convert text instantly to and from Morse code and 8-bit Binary bytes", ToolCategory.PDF_DOC, Icons.Default.Code, Color(0xFF0D9488)),
        ToolItem("json_formatter", "JSON Formatter & Validator", "Pretty-print, minify and detect syntax errors in JSON payloads offline", ToolCategory.PDF_DOC, Icons.Default.Code, Color(0xFFF59E0B)),
        ToolItem("markdown_preview", "Markdown to PDF Studio", "Write Markdown notes, preview cleanly and export formatted A4 PDFs", ToolCategory.PDF_DOC, Icons.Default.PictureAsPdf, Color(0xFFE11D48)),

        ToolItem("qr_barcode_scanner", "QR & Barcode Scanner", "Scan QR codes & barcodes from Camera or Gallery images & open UPI/URL links", ToolCategory.DAILY, Icons.Default.QrCodeScanner, Color(0xFF2563EB), isFeatured = true, isPopular = true),
        ToolItem("scientific_calc", "Scientific Calculator", "Full expression calculator with sin, cos, tan, log, ln, sqrt, powers & π", ToolCategory.DAILY, Icons.Default.Calculate, Color(0xFF4F46E5), isPopular = true),
        ToolItem("cgpa_calc", "CGPA / SGPA Calculator", "Compute semester SGPA/CGPA from credits & grades with percentage conversion", ToolCategory.DAILY, Icons.Default.School, Color(0xFF059669)),
        ToolItem("attendance_calc", "75% Attendance Tracker", "Check how many classes you can skip or must attend to hit 75% criteria", ToolCategory.DAILY, Icons.Default.School, Color(0xFFEA580C), isPopular = true),
        ToolItem("pomodoro_timer", "Pomodoro Focus Timer", "25m Focus & Break productivity timer with audio chime & session counter", ToolCategory.DAILY, Icons.Default.Timer, Color(0xFFDC2626)),
        ToolItem("spin_wheel", "Spin Wheel, Dice & Coin", "Animated decision wheel with custom choices plus Coin Toss & Dice roller", ToolCategory.DAILY, Icons.Default.Casino, Color(0xFF9333EA), isPopular = true),
        ToolItem("tally_counter", "Tally & Tasbeeh Counter", "Haptic digital clicker counter with 33/108/1000 goal ring & undo", ToolCategory.DAILY, Icons.Default.CenterFocusStrong, Color(0xFF0D9488)),
        ToolItem("compass_level", "Compass & Spirit Level", "Live 360° magnetic compass & 2D bubble leveler using device sensors", ToolCategory.DAILY, Icons.Default.Explore, Color(0xFF0284C7)),
        ToolItem("sound_meter", "Sound Decibel (dB) Meter", "Measure real ambient room & traffic noise in dB using your microphone", ToolCategory.DAILY, Icons.Default.GraphicEq, Color(0xFFDB2777)),
        ToolItem("roman_numeral", "Roman & Number to Words", "Convert numbers to Roman numerals and Indian Lakh/Crore words", ToolCategory.DAILY, Icons.Default.FormatSize, Color(0xFF6366F1)),
        ToolItem("water_intake", "Daily Water Intake Calc", "Find exact daily hydration liters & glasses based on weight and exercise", ToolCategory.DAILY, Icons.Default.WaterDrop, Color(0xFF0EA5E9)),
        ToolItem("calorie_bmr", "Calorie, BMR & Macro Pro", "Calculate daily maintenance calories, fat loss target & protein/carb macros", ToolCategory.DAILY, Icons.Default.FitnessCenter, Color(0xFF16A34A)),
        ToolItem("body_fat_calc", "Body Fat % & Lean Mass", "Estimate body fat percentage and lean muscle mass via US Navy formula", ToolCategory.DAILY, Icons.Default.FitnessCenter, Color(0xFF7C3AED)),
        ToolItem("due_date_calc", "Pregnancy Due Date Tracker", "Track estimated due date, pregnancy week and trimester from LMP date", ToolCategory.DAILY, Icons.Default.CalendarMonth, Color(0xFFEC4899)),
        ToolItem("world_meeting", "Global Meeting Time Planner", "Compare India IST meeting hours across US, UK, UAE, Singapore & Tokyo", ToolCategory.DAILY, Icons.Default.Language, Color(0xFF2563EB)),
        ToolItem("aspect_ratio_calc", "Aspect Ratio & PPI Checker", "Calculate simplified screen ratios (16:9, 21:9) and display pixel density PPI", ToolCategory.DAILY, Icons.Default.AspectRatio, Color(0xFF0891B2)),
        ToolItem("random_number_gen", "Random Number & Winner Picker", "Generate random numbers or unique lottery picks within any min/max range", ToolCategory.DAILY, Icons.Default.Casino, Color(0xFFD97706)),
        ToolItem("goal_countdown", "Goal & Exam Countdown", "Track remaining days, weeks & hours until your exam or target launch date", ToolCategory.DAILY, Icons.Default.CalendarMonth, Color(0xFF10B981)),

        // --- Art Designer Studio (4) ---
        ToolItem("pro_sketch_studio", "Pro Art & Sketch Studio", "Draw with Pen, Neon Glow, Highlighter, Undo/Redo, Symmetry & HD PNG export", ToolCategory.ART_STUDIO, Icons.Default.Palette, Color(0xFFEC4899), isFeatured = true, isPopular = true),
        ToolItem("mandala_art_maker", "Mandala Symmetry Art", "Create glowing 6x–16x radial mandalas on obsidian or cream canvas with HD export", ToolCategory.ART_STUDIO, Icons.Default.AutoAwesome, Color(0xFF8B5CF6), isFeatured = true, isPopular = true),
        ToolItem("pixel_art_maker", "Pixel Art & Sprite Studio", "8×8 to 16×16 pixel grid designer with Fill Bucket, Mirror X & crisp PNG export", ToolCategory.ART_STUDIO, Icons.Default.GridView, Color(0xFF06B6D4), isPopular = true),
        ToolItem("css_gradient_studio", "Gradient & Wallpaper Studio", "Design Linear/Radial/Conic HD phone wallpapers and copy ready CSS code", ToolCategory.ART_STUDIO, Icons.Default.Style, Color(0xFFF59E0B), isFeatured = true),

        // --- HTML & Web Builder Lab (4) ---
        ToolItem("html_web_studio", "HTML to Web Live Studio", "Write HTML, CSS & JS with live sandboxed WebView preview & export .html / PDF", ToolCategory.WEB_DEV, Icons.Default.Web, Color(0xFF0EA5E9), isFeatured = true, isPopular = true),
        ToolItem("portfolio_web_builder", "Portfolio & Link-Bio Builder", "No-code mini website builder with themes, buttons & instant index.html export", ToolCategory.WEB_DEV, Icons.Default.Language, Color(0xFF6366F1), isFeatured = true, isPopular = true),
        ToolItem("html_table_gen", "HTML Table Generator", "Convert CSV rows into clean styled responsive HTML tables with instant preview", ToolCategory.WEB_DEV, Icons.Default.TableChart, Color(0xFF10B981)),
        ToolItem("svg_icon_playground", "SVG Icon & Vector Lab", "Edit live SVG logos & icons in real time and share clean .svg vector files", ToolCategory.WEB_DEV, Icons.Default.Code, Color(0xFFF43F5E)),

        // --- Mind Games, Brain Trainers & Quiz Creator (9) ---
        ToolItem("sliding_puzzle_2048", "2048 Brain Merge Puzzle", "Classic swipe 2048 strategy game with Undo, animations & persistent high score", ToolCategory.MIND_GAMES, Icons.Default.SportsEsports, Color(0xFFF59E0B), isFeatured = true, isPopular = true),
        ToolItem("memory_match_game", "Memory Card Match", "Train visual memory with 4×3 & 4×4 flip decks, timer & best moves record", ToolCategory.MIND_GAMES, Icons.Default.Extension, Color(0xFF10B981), isPopular = true),
        ToolItem("math_blitz_game", "Speed Math Brain Blitz", "45-second mental math sprint with x2/x3/x5 streak multipliers & best score", ToolCategory.MIND_GAMES, Icons.Default.Calculate, Color(0xFF3B82F6), isFeatured = true, isPopular = true),
        ToolItem("stroop_focus_game", "Color Focus Reflex Game", "Viral Stroop brain challenge — tap the ink color fast before time expires", ToolCategory.MIND_GAMES, Icons.Default.Psychology, Color(0xFFEC4899), isPopular = true),
        ToolItem("word_scramble_game", "Word Scramble IQ Game", "Unscramble tricky words with hints, streaks & personal best tracking", ToolCategory.MIND_GAMES, Icons.Default.TextFields, Color(0xFF8B5CF6)),
        ToolItem("tic_tac_toe_ai", "Tic-Tac-Toe vs Smart AI", "Challenge an unbeatable Minimax AI or play 2-Player pass-and-play mode", ToolCategory.MIND_GAMES, Icons.Default.GridView, Color(0xFF06B6D4), isPopular = true),
        ToolItem("reaction_speed_test", "Reaction Speed Tester", "Measure your millisecond reflex speed against the green signal with best record", ToolCategory.MIND_GAMES, Icons.Default.Speed, Color(0xFFEF4444)),
        ToolItem("quiz_game_creator", "Custom Quiz Game Creator", "Build & play your own quizzes or export them as playable .HTML web games", ToolCategory.MIND_GAMES, Icons.Default.Quiz, Color(0xFF4F46E5), isFeatured = true, isPopular = true),
        ToolItem("flashcard_study_maker", "Smart Flashcard Study Deck", "Create persistent flip flashcards, track mastery progress & study daily", ToolCategory.MIND_GAMES, Icons.Default.School, Color(0xFF0D9488))
    )
}
