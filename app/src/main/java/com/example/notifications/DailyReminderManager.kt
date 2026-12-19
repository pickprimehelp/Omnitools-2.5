package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.aistudio.omnitools.xkrvp.R
import com.example.MainActivity
import java.util.Calendar
import java.util.concurrent.TimeUnit

data class DailySpotlight(
    val title: String,
    val body: String,
    val toolId: String
)

class DailyReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        if (!DailyReminderScheduler.isDailyEnabled(applicationContext)) {
            return Result.success()
        }
        if (!DailyReminderScheduler.hasNotificationPermission(applicationContext)) {
            return Result.success()
        }
        DailyReminderScheduler.postNextDailyNotification(applicationContext)
        return Result.success()
    }
}

object DailyReminderScheduler {
    const val CHANNEL_ID = "omnitools_daily_tips"
    const val EXTRA_OPEN_TOOL_ID = "extra_open_tool_id"

    private const val PREFS_NAME = "omnitools_prefs"
    private const val KEY_DAILY_ENABLED = "daily_notifications_enabled"
    private const val KEY_REMINDER_HOUR = "daily_reminder_hour"
    private const val KEY_REMINDER_MINUTE = "daily_reminder_minute"
    private const val KEY_SPOTLIGHT_INDEX = "daily_notification_index"
    private const val KEY_PERMISSION_ASKED = "notification_permission_asked"
    private const val UNIQUE_WORK_NAME = "omnitools_daily_reminder_work"
    private const val NOTIFICATION_ID = 7001

    private val spotlights = listOf(
        DailySpotlight(
            title = "Build Your Pro Resume Today",
            body = "Add your profile photo, pick a studio template & export a crisp A4 PDF.",
            toolId = "resume_maker"
        ),
        DailySpotlight(
            title = "Need a Quick GST Invoice?",
            body = "Create clean itemized bills with auto GST calculation and PDF sharing.",
            toolId = "invoice_maker"
        ),
        DailySpotlight(
            title = "Design Royal Wedding & Event Cards",
            body = "Craft beautiful invitations & festival posters offline in seconds.",
            toolId = "wedding_card"
        ),
        DailySpotlight(
            title = "Convert Photos to Clean PDF",
            body = "Combine documents, compress file size & share crisp PDFs anytime.",
            toolId = "image_to_pdf_quick"
        ),
        DailySpotlight(
            title = "YouTube Thumbnail & Creator Kit",
            body = "Make bold thumbnails, viral titles, tags & descriptions in one place.",
            toolId = "yt_thumbnail"
        ),
        DailySpotlight(
            title = "Plan SIP, EMI & Gold Jewellery",
            body = "Check SIP wealth growth, loan EMIs & 22K/24K gold rates fast.",
            toolId = "sip_calc"
        ),
        DailySpotlight(
            title = "Scan Any QR or Barcode Offline",
            body = "Open OmniTools to scan QR codes or generate custom QR badges.",
            toolId = "qr_barcode_scanner"
        ),
        DailySpotlight(
            title = "Digital Visiting Card Studio",
            body = "Create a smart business card with your photo & scannable QR code.",
            toolId = "visiting_card"
        ),
        DailySpotlight(
            title = "Stay Focused with Pomodoro Timer",
            body = "Run a 25-minute deep-focus session or track daily water & fitness.",
            toolId = "pomodoro_timer"
        ),
        DailySpotlight(
            title = "WhatsApp Direct Without Saving",
            body = "Send a WhatsApp message to any number instantly without saving contacts.",
            toolId = "wa_direct_chat"
        ),
        DailySpotlight(
            title = "Passport Photo & ID Sheet Maker",
            body = "Prepare clean passport-size photos and print-ready sheets offline.",
            toolId = "passport_photo"
        ),
        DailySpotlight(
            title = "Daily Brain Challenge: 2048!",
            body = "Can you beat your personal best today? Swipe & merge tiles to reach 2048.",
            toolId = "sliding_puzzle_2048"
        ),
        DailySpotlight(
            title = "Draw a Glowing Mandala Today",
            body = "Relax with 12x radial symmetry Neon brushes & save HD art to your gallery.",
            toolId = "mandala_art_maker"
        ),
        DailySpotlight(
            title = "Build a Live HTML Website",
            body = "Code HTML/CSS/JS with instant WebView preview & export real .html files.",
            toolId = "html_web_studio"
        ),
        DailySpotlight(
            title = "Create & Share Your Own Quiz Game",
            body = "Design a custom quiz and export it as a playable web game for friends!",
            toolId = "quiz_game_creator"
        ),
        DailySpotlight(
            title = "45-Sec Speed Math Brain Blitz",
            body = "Keep your streak alive! Hit x5 multipliers and set a new high score today.",
            toolId = "math_blitz_game"
        ),
        DailySpotlight(
            title = "125+ Pro Studios & Mind Games Ready",
            body = "Tap to keep your daily streak alive — Art, Web Lab, Resume, PDF & Games.",
            toolId = ""
        )
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun isDailyEnabled(context: Context): Boolean = true

    fun getReminderTime(context: Context): Pair<Int, Int> {
        val p = prefs(context)
        return p.getInt(KEY_REMINDER_HOUR, 9) to p.getInt(KEY_REMINDER_MINUTE, 30)
    }

    fun wasPermissionAsked(context: Context): Boolean =
        prefs(context).getBoolean(KEY_PERMISSION_ASKED, false)

    fun markPermissionAsked(context: Context) {
        prefs(context).edit().putBoolean(KEY_PERMISSION_ASKED, true).apply()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Daily Smart Tool Tips",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Automatic daily tips and quick shortcuts for OmniTools."
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun scheduleDaily(context: Context, forceReplace: Boolean = false) {
        ensureChannel(context)
        val (hour, minute) = getReminderTime(context)
        val initialDelayMs = computeInitialDelayMillis(hour, minute)
        val request = PeriodicWorkRequestBuilder<DailyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
            .build()

        val policy = if (forceReplace) {
            ExistingPeriodicWorkPolicy.UPDATE
        } else {
            ExistingPeriodicWorkPolicy.KEEP
        }
        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            policy,
            request
        )
    }

    fun postNextDailyNotification(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val p = prefs(context)
        val idx = p.getInt(KEY_SPOTLIGHT_INDEX, 0).coerceAtLeast(0) % spotlights.size
        val spotlight = spotlights[idx]
        p.edit().putInt(KEY_SPOTLIGHT_INDEX, (idx + 1) % spotlights.size).apply()

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            if (spotlight.toolId.isNotBlank()) {
                putExtra(EXTRA_OPEN_TOOL_ID, spotlight.toolId)
            }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            NOTIFICATION_ID + idx,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_omnitools)
            .setContentTitle(spotlight.title)
            .setContentText(spotlight.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(spotlight.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .addAction(0, "Open OmniTools", pendingIntent)

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, builder.build())
            true
        }.getOrDefault(false)
    }

    private fun computeInitialDelayMillis(targetHour: Int, targetMinute: Int): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, targetHour)
            set(Calendar.MINUTE, targetMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis + TimeUnit.MINUTES.toMillis(5)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (next.timeInMillis - now.timeInMillis).coerceAtLeast(TimeUnit.MINUTES.toMillis(15))
    }
}
