package com.example

import android.content.Context
import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.NotificationCompat
import com.example.ads.AdManager
import com.example.ads.TopBannerAd
import com.example.notifications.DailyReminderScheduler
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.tools.art.GradientWallpaperStudioScreen
import com.example.ui.tools.art.PixelArtStudioScreen
import com.example.ui.tools.art.VectorArtAndBrushStudioScreen
import com.example.ui.tools.games.FlashcardDeckScreen
import com.example.ui.tools.games.Game2048Screen
import com.example.ui.tools.games.MathBlitzGameScreen
import com.example.ui.tools.games.MemoryMatchGameScreen
import com.example.ui.tools.games.QuizGameCreatorScreen
import com.example.ui.tools.games.StroopFocusGameScreen
import com.example.ui.tools.games.TicTacToeAndReactionScreen
import com.example.ui.tools.games.WordScrambleGameScreen
import com.example.ui.tools.web.HtmlTableAndSvgStudioScreen
import com.example.ui.tools.web.HtmlToWebStudioScreen
import com.example.ui.tools.web.PortfolioWebBuilderScreen
import com.example.util.UsageTracker
import com.example.ui.tools.business.EmiCalculatorScreen
import com.example.ui.tools.business.GstCalculatorScreen
import com.example.ui.tools.business.InvoiceBillMakerScreen
import com.example.ui.tools.business.ProFinanceToolsScreen
import com.example.ui.tools.business.ProfitDiscountCalculatorScreen
import com.example.ui.tools.business.ShoppingAndCashToolsScreen
import com.example.ui.tools.creator.ChannelNameAndSeoSlugScreen
import com.example.ui.tools.creator.HashtagAndTagGeneratorScreen
import com.example.ui.tools.creator.StylishGamingAndEmojiArtScreen
import com.example.ui.tools.creator.TeleprompterScreen
import com.example.ui.tools.creator.VideoFileSizeCalculatorScreen
import com.example.ui.tools.creator.WhatsAppDirectAndRepeaterScreen
import com.example.ui.tools.creator.YouTubeRevenueCalculatorScreen
import com.example.ui.tools.creator.YouTubeTitleGeneratorScreen
import com.example.ui.tools.daily.AgeCalculatorScreen
import com.example.ui.tools.daily.BmiCalculatorScreen
import com.example.ui.tools.daily.CompassAndLevelScreen
import com.example.ui.tools.daily.HealthAndPlannerToolsScreen
import com.example.ui.tools.daily.LifestyleFocusAndSpinScreen
import com.example.ui.tools.daily.QrBarcodeScannerScreen
import com.example.ui.tools.daily.QrCodeGeneratorScreen
import com.example.ui.tools.daily.SoundDecibelMeterScreen
import com.example.ui.tools.daily.StopwatchAndTimerScreen
import com.example.ui.tools.daily.StudentAndCalcToolsScreen
import com.example.ui.tools.daily.UnitConverterScreen
import com.example.ui.tools.design.CertificateMakerScreen
import com.example.ui.tools.design.DpBorderAndGridScreen
import com.example.ui.tools.design.FestivalPosterAndMemeScreen
import com.example.ui.tools.design.InvitationCardMakerScreen
import com.example.ui.tools.design.ReelsMakerScreen
import com.example.ui.tools.design.ResumeMakerScreen
import com.example.ui.tools.design.SignaturePadScreen
import com.example.ui.tools.design.StatusMakerScreen
import com.example.ui.tools.design.VisitingCardMakerScreen
import com.example.ui.tools.design.WeddingCardMakerScreen
import com.example.ui.tools.design.YouTubeThumbnailMakerScreen
import com.example.ui.tools.fonts.FontsMakerScreen
import com.example.ui.tools.image.ColorPickerAndExifScreen
import com.example.ui.tools.image.ImageCompressorScreen
import com.example.ui.tools.image.ImageQualityCheckerScreen
import com.example.ui.tools.image.PassportPhotoMakerScreen
import com.example.ui.tools.image.PhotoCollageMakerScreen
import com.example.ui.tools.image.ProPhotoFiltersAndTransformScreen
import com.example.ui.tools.pdf.CaseConverterScreen
import com.example.ui.tools.pdf.PasswordAndSecurityToolsScreen
import com.example.ui.tools.pdf.PhotoToPdfScreen
import com.example.ui.tools.pdf.TextDevAndMarkdownToolsScreen
import com.example.ui.tools.pdf.TextToPdfScreen
import com.example.ui.tools.pdf.WordAndCharacterCounterScreen
import com.example.ui.tools.voice.VoiceChangerScreen

class MainActivity : ComponentActivity() {
    private var pendingToolId by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("omnitools_prefs", Context.MODE_PRIVATE)
        val initialDark = prefs.getBoolean("is_dark_theme", false)
        AdManager.initialize(applicationContext)
        DailyReminderScheduler.scheduleDaily(applicationContext, forceReplace = false)
        UsageTracker.recordDailyOpen(applicationContext)
        pendingToolId = extractToolId(intent)

        setContent {
            var isDarkTheme by remember { mutableStateOf(initialDark) }
            LaunchedEffect(isDarkTheme) {
                val barStyle = if (isDarkTheme) {
                    SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                } else {
                    SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }
            MyApplicationTheme(darkTheme = isDarkTheme) {
                OmniToolsApp(
                    isDarkTheme = isDarkTheme,
                    pendingNotificationTool = pendingToolId,
                    onConsumeNotificationTool = { pendingToolId = null },
                    onToggleTheme = {
                        val next = !isDarkTheme
                        isDarkTheme = next
                        prefs.edit().putBoolean("is_dark_theme", next).apply()
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val target = extractToolId(intent)
        if (target != null) {
            pendingToolId = target
        }
    }

    private fun extractToolId(intent: Intent?): String? =
        intent?.getStringExtra(DailyReminderScheduler.EXTRA_OPEN_TOOL_ID)?.takeIf { it.isNotBlank() }
}

@Composable
fun OmniToolsApp(
    isDarkTheme: Boolean,
    pendingNotificationTool: String? = null,
    onConsumeNotificationTool: () -> Unit = {},
    onToggleTheme: () -> Unit
) {
    var activeToolId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(pendingNotificationTool) {
        if (!pendingNotificationTool.isNullOrBlank()) {
            activeToolId = pendingNotificationTool
            onConsumeNotificationTool()
        }
    }
    val context = androidx.compose.ui.platform.LocalContext.current
    val openTool: (String) -> Unit = { toolId ->
        UsageTracker.recordToolOpen(context, toolId)
        activeToolId = toolId
    }
    val goBack: () -> Unit = { activeToolId = null }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { TopBannerAd() }
    ) { outerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(outerPadding)
                .consumeWindowInsets(outerPadding)
        ) {
            when (activeToolId) {
                null -> HomeScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onSelectTool = openTool
                )

                // Art Designer Studio
                "pro_sketch_studio" -> VectorArtAndBrushStudioScreen(isMandalaMode = false, onBack = goBack)
                "mandala_art_maker" -> VectorArtAndBrushStudioScreen(isMandalaMode = true, onBack = goBack)
                "pixel_art_maker" -> PixelArtStudioScreen(onBack = goBack)
                "css_gradient_studio" -> GradientWallpaperStudioScreen(onBack = goBack)

                // HTML & Web Lab
                "html_web_studio" -> HtmlToWebStudioScreen(onBack = goBack)
                "portfolio_web_builder" -> PortfolioWebBuilderScreen(onBack = goBack)
                "html_table_gen" -> HtmlTableAndSvgStudioScreen(isSvgMode = false, onBack = goBack)
                "svg_icon_playground" -> HtmlTableAndSvgStudioScreen(isSvgMode = true, onBack = goBack)

                // Mind Games & Quiz Creator
                "sliding_puzzle_2048" -> Game2048Screen(onBack = goBack)
                "memory_match_game" -> MemoryMatchGameScreen(onBack = goBack)
                "math_blitz_game" -> MathBlitzGameScreen(onBack = goBack)
                "stroop_focus_game" -> StroopFocusGameScreen(onBack = goBack)
                "word_scramble_game" -> WordScrambleGameScreen(onBack = goBack)
                "tic_tac_toe_ai" -> TicTacToeAndReactionScreen(isReactionMode = false, onBack = goBack)
                "reaction_speed_test" -> TicTacToeAndReactionScreen(isReactionMode = true, onBack = goBack)
                "quiz_game_creator" -> QuizGameCreatorScreen(onBack = goBack)
                "flashcard_study_maker" -> FlashcardDeckScreen(onBack = goBack)

                // Design & Cards
                "resume_maker" -> ResumeMakerScreen(isBiodataMode = false, onBack = goBack)
                "cv_biodata_maker" -> ResumeMakerScreen(isBiodataMode = true, onBack = goBack)
                "visiting_card" -> VisitingCardMakerScreen(onBack = goBack)
                "certificate_maker" -> CertificateMakerScreen(onBack = goBack)
                "festival_poster" -> FestivalPosterAndMemeScreen(isMemeMode = false, onBack = goBack)
                "meme_maker" -> FestivalPosterAndMemeScreen(isMemeMode = true, onBack = goBack)
                "signature_pad" -> SignaturePadScreen(onBack = goBack)
                "ig_grid_splitter" -> DpBorderAndGridScreen(isGridMode = true, onBack = goBack)
                "dp_border_maker" -> DpBorderAndGridScreen(isGridMode = false, onBack = goBack)
                "wedding_card" -> WeddingCardMakerScreen(onBack = goBack)
                "invitation_card" -> InvitationCardMakerScreen(onBack = goBack)
                "status_maker" -> StatusMakerScreen(onBack = goBack)
                "reels_maker" -> ReelsMakerScreen(onBack = goBack)
                "yt_thumbnail" -> YouTubeThumbnailMakerScreen(onBack = goBack)
                "fonts_maker" -> FontsMakerScreen(onBack = goBack)

                // Creator & Social Tools
                "wa_direct_chat" -> WhatsAppDirectAndRepeaterScreen(mode = 0, onBack = goBack)
                "text_repeater" -> WhatsAppDirectAndRepeaterScreen(mode = 1, onBack = goBack)
                "invisible_text" -> WhatsAppDirectAndRepeaterScreen(mode = 2, onBack = goBack)
                "stylish_gaming_name" -> StylishGamingAndEmojiArtScreen(isEmojiArt = false, onBack = goBack)
                "emoji_text_art" -> StylishGamingAndEmojiArtScreen(isEmojiArt = true, onBack = goBack)
                "teleprompter" -> TeleprompterScreen(onBack = goBack)
                "yt_channel_name" -> ChannelNameAndSeoSlugScreen(isSeoSlug = false, onBack = goBack)
                "seo_slug_gen" -> ChannelNameAndSeoSlugScreen(isSeoSlug = true, onBack = goBack)
                "yt_title_gen" -> YouTubeTitleGeneratorScreen(initialMode = 0, onBack = goBack)
                "shorts_title_gen" -> YouTubeTitleGeneratorScreen(initialMode = 1, onBack = goBack)
                "yt_desc_gen" -> YouTubeTitleGeneratorScreen(initialMode = 2, onBack = goBack)
                "ig_caption_gen" -> YouTubeTitleGeneratorScreen(initialMode = 3, onBack = goBack)
                "hashtag_gen" -> HashtagAndTagGeneratorScreen(isTagMode = false, onBack = goBack)
                "tag_gen" -> HashtagAndTagGeneratorScreen(isTagMode = true, onBack = goBack)
                "yt_revenue_calc" -> YouTubeRevenueCalculatorScreen(initialMode = 0, onBack = goBack)
                "cpm_rpm_calc" -> YouTubeRevenueCalculatorScreen(initialMode = 1, onBack = goBack)
                "video_file_size" -> VideoFileSizeCalculatorScreen(initialMode = 0, onBack = goBack)
                "thumbnail_size" -> VideoFileSizeCalculatorScreen(initialMode = 1, onBack = goBack)

                // Business & Finance
                "sip_calc" -> ProFinanceToolsScreen(mode = 0, onBack = goBack)
                "fd_rd_calc" -> ProFinanceToolsScreen(mode = 1, onBack = goBack)
                "compound_interest" -> ProFinanceToolsScreen(mode = 2, onBack = goBack)
                "ppf_calc" -> ProFinanceToolsScreen(mode = 3, onBack = goBack)
                "roi_cagr_calc" -> ProFinanceToolsScreen(mode = 4, onBack = goBack)
                "jewellery_calc" -> ShoppingAndCashToolsScreen(mode = 0, onBack = goBack)
                "split_bill" -> ShoppingAndCashToolsScreen(mode = 1, onBack = goBack)
                "fuel_mileage" -> ShoppingAndCashToolsScreen(mode = 2, onBack = goBack)
                "electricity_bill" -> ShoppingAndCashToolsScreen(mode = 3, onBack = goBack)
                "currency_denomination" -> ShoppingAndCashToolsScreen(mode = 4, onBack = goBack)
                "invoice_maker" -> InvoiceBillMakerScreen(onBack = goBack)
                "gst_calc" -> GstCalculatorScreen(initialMode = 0, onBack = goBack)
                "tax_calc" -> GstCalculatorScreen(initialMode = 1, onBack = goBack)
                "emi_calc" -> EmiCalculatorScreen(initialMode = 0, onBack = goBack)
                "loan_calc" -> EmiCalculatorScreen(initialMode = 1, onBack = goBack)
                "salary_calc" -> EmiCalculatorScreen(initialMode = 2, onBack = goBack)
                "profit_margin" -> ProfitDiscountCalculatorScreen(initialMode = 0, onBack = goBack)
                "discount_calc" -> ProfitDiscountCalculatorScreen(initialMode = 1, onBack = goBack)
                "percentage_calc" -> ProfitDiscountCalculatorScreen(initialMode = 2, onBack = goBack)
                "tip_calc" -> ProfitDiscountCalculatorScreen(initialMode = 3, onBack = goBack)

                // Image Tools
                "photo_collage" -> PhotoCollageMakerScreen(onBack = goBack)
                "photo_filters" -> ProPhotoFiltersAndTransformScreen(mode = 0, onBack = goBack)
                "photo_watermark" -> ProPhotoFiltersAndTransformScreen(mode = 1, onBack = goBack)
                "rotate_flip_photo" -> ProPhotoFiltersAndTransformScreen(mode = 2, onBack = goBack)
                "color_picker_photo" -> ColorPickerAndExifScreen(isExifMode = false, onBack = goBack)
                "exif_viewer" -> ColorPickerAndExifScreen(isExifMode = true, onBack = goBack)
                "image_compressor" -> ImageCompressorScreen(initialMode = 0, onBack = goBack)
                "image_resizer" -> ImageCompressorScreen(initialMode = 1, onBack = goBack)
                "format_converter" -> ImageCompressorScreen(initialMode = 2, onBack = goBack)
                "passport_photo" -> PassportPhotoMakerScreen(initialMode = 0, onBack = goBack)
                "photo_size_calc" -> PassportPhotoMakerScreen(initialMode = 1, onBack = goBack)
                "image_quality", "image_cropper" -> ImageQualityCheckerScreen(initialMode = 0, onBack = goBack)
                "blur_image" -> ImageQualityCheckerScreen(initialMode = 1, onBack = goBack)

                // PDF, Text & Security
                "password_gen" -> PasswordAndSecurityToolsScreen(mode = 0, onBack = goBack)
                "text_encryptor" -> PasswordAndSecurityToolsScreen(mode = 1, onBack = goBack)
                "morse_binary" -> PasswordAndSecurityToolsScreen(mode = 2, onBack = goBack)
                "line_cleaner" -> TextDevAndMarkdownToolsScreen(mode = 0, onBack = goBack)
                "find_replace_text" -> TextDevAndMarkdownToolsScreen(mode = 1, onBack = goBack)
                "json_formatter" -> TextDevAndMarkdownToolsScreen(mode = 2, onBack = goBack)
                "markdown_preview" -> TextDevAndMarkdownToolsScreen(mode = 3, onBack = goBack)
                "image_to_pdf_quick", "pdf_merger" -> PhotoToPdfScreen(onBack = goBack)
                "text_to_pdf" -> TextToPdfScreen(onBack = goBack)
                "word_counter" -> WordAndCharacterCounterScreen(isCharacterFocus = false, onBack = goBack)
                "character_counter" -> WordAndCharacterCounterScreen(isCharacterFocus = true, onBack = goBack)
                "case_converter" -> CaseConverterScreen(onBack = goBack)

                // Voice & Audio
                "voice_changer" -> VoiceChangerScreen(onBack = goBack)

                // Daily, Student, Sensors & Health
                "qr_barcode_scanner" -> QrBarcodeScannerScreen(onBack = goBack)
                "scientific_calc" -> StudentAndCalcToolsScreen(mode = 0, onBack = goBack)
                "cgpa_calc" -> StudentAndCalcToolsScreen(mode = 1, onBack = goBack)
                "attendance_calc" -> StudentAndCalcToolsScreen(mode = 2, onBack = goBack)
                "roman_numeral" -> StudentAndCalcToolsScreen(mode = 3, onBack = goBack)
                "compass_level" -> CompassAndLevelScreen(onBack = goBack)
                "sound_meter" -> SoundDecibelMeterScreen(onBack = goBack)
                "pomodoro_timer" -> LifestyleFocusAndSpinScreen(mode = 0, onBack = goBack)
                "spin_wheel" -> LifestyleFocusAndSpinScreen(mode = 1, onBack = goBack)
                "tally_counter" -> LifestyleFocusAndSpinScreen(mode = 2, onBack = goBack)
                "random_number_gen" -> LifestyleFocusAndSpinScreen(mode = 3, onBack = goBack)
                "water_intake" -> HealthAndPlannerToolsScreen(mode = 0, onBack = goBack)
                "calorie_bmr" -> HealthAndPlannerToolsScreen(mode = 1, onBack = goBack)
                "body_fat_calc" -> HealthAndPlannerToolsScreen(mode = 2, onBack = goBack)
                "due_date_calc" -> HealthAndPlannerToolsScreen(mode = 3, onBack = goBack)
                "world_meeting" -> HealthAndPlannerToolsScreen(mode = 4, onBack = goBack)
                "aspect_ratio_calc" -> HealthAndPlannerToolsScreen(mode = 5, onBack = goBack)
                "goal_countdown" -> HealthAndPlannerToolsScreen(mode = 6, onBack = goBack)
                "qr_generator" -> QrCodeGeneratorScreen(initialIsBarcode = false, onBack = goBack)
                "barcode_generator" -> QrCodeGeneratorScreen(initialIsBarcode = true, onBack = goBack)
                "age_calculator" -> AgeCalculatorScreen(initialMode = 0, onBack = goBack)
                "date_diff_calc" -> AgeCalculatorScreen(initialMode = 1, onBack = goBack)
                "bmi_calculator" -> BmiCalculatorScreen(onBack = goBack)
                NotificationCompat.CATEGORY_STOPWATCH -> StopwatchAndTimerScreen(initialIsTimer = false, onBack = goBack)
                "countdown_timer" -> StopwatchAndTimerScreen(initialIsTimer = true, onBack = goBack)
                "unit_converter" -> UnitConverterScreen(initialMode = 0, onBack = goBack)
                "currency_converter" -> UnitConverterScreen(initialMode = 1, onBack = goBack)
                "timezone_converter" -> UnitConverterScreen(initialMode = 2, onBack = goBack)

                else -> HomeScreen(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onSelectTool = openTool
                )
            }
        }
    }
}
