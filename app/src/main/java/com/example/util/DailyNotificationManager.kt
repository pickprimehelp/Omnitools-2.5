package com.example.util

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

data class DailyNotificationMessage(
    val title: String,
    val body: String,
    val target: String // "HOME", "SEO_TOOLS", "ALL_TOOLS"
)

data class DailyNotificationSettings(
    val enabled: Boolean,
    val hour: Int,
    val minute: Int
)

object DailyNotificationManager {

    const val CHANNEL_ID = "yt_editor_daily_channel"
    const val WORK_NAME = "yt_editor_daily_auto_notification"
    const val EXTRA_OPEN_TARGET = "extra_open_target"

    const val TARGET_HOME = "HOME"
    const val TARGET_SEO = "SEO_TOOLS"
    const val TARGET_ALL_TOOLS = "ALL_TOOLS"

    private const val PREFS = "yt_editor_daily_notif_prefs"
    private const val KEY_ENABLED = "enabled"
    private const val KEY_HOUR = "hour"
    private const val KEY_MINUTE = "minute"
    private const val KEY_LAST_MSG_IDX = "last_msg_idx"
    private const val KEY_ASKED_PERM = "asked_perm_once"
    private const val NOTIF_ID = 7001

    private val messages = listOf(
        DailyNotificationMessage(
            title = "Aaj naya Reel ya Short banayein! 🎬",
            body = "YT Video Editor me 9:16 Reels, Chroma Key aur Audio Mixing ke saath HD video edit karein.",
            target = TARGET_HOME
        ),
        DailyNotificationMessage(
            title = "YouTube Video viral karni hai? 🚀",
            body = "SEO Tools Studio me jaakar free Titles, Tags aur Hashtags generate karein (YT, Insta, FB).",
            target = TARGET_SEO
        ),
        DailyNotificationMessage(
            title = "Wedding Card ya Resume banana hai? 💍",
            body = "Dulha-Dulhan photo ke saath Royal Wedding Card aur photo Resume 2 minute me export karein!",
            target = TARGET_ALL_TOOLS
        ),
        DailyNotificationMessage(
            title = "Invoice, Bill & GST Calculator ready hai! 🧾",
            body = "Apne business ka GST bill (CGST/SGST/IGST) banayein aur PDF share karein—bilkul offline.",
            target = TARGET_ALL_TOOLS
        ),
        DailyNotificationMessage(
            title = "16:9 YouTube Vlog Editing Time! ✨",
            body = "Overlay photos, animated text, speed control aur blending modes se video ko pro look dein.",
            target = TARGET_HOME
        ),
        DailyNotificationMessage(
            title = "Instagram & Facebook Hashtag Boost 📈",
            body = "Post upload karne se pehle SEO Tools se trending captions aur hashtags copy kar lein.",
            target = TARGET_SEO
        ),
        DailyNotificationMessage(
            title = "PDF Tools & Photo Resize — Sab ek jagah! 📄",
            body = "Merge, Split, Rotate, Watermark ya Images to PDF—saare 129 offline tools aapka intezar kar rahe hain.",
            target = TARGET_ALL_TOOLS
        ),
        DailyNotificationMessage(
            title = "ID Card, Bio-Data ya Certificate banayein! 🪪",
            body = "Photo lagakar stylish ID Badge, Marriage Bio-Data aur Gold Certificate PNG/PDF download karein.",
            target = TARGET_ALL_TOOLS
        ),
        DailyNotificationMessage(
            title = "Creator Tip: Strong Hook Lagayein! 💡",
            body = "Pehle 3 seconds me text title aur zoom effect lagakar apni video ka watch time badhayein.",
            target = TARGET_HOME
        ),
        DailyNotificationMessage(
            title = "Salary Slip ya Rent Receipt chahiye? 💼",
            body = "Instant HRA Rent Receipt aur Earnings/Deductions Salary Slip PDF offline generate karein.",
            target = TARGET_ALL_TOOLS
        )
    )

    fun loadSettings(context: Context): DailyNotificationSettings {
        val sp = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return DailyNotificationSettings(
            enabled = sp.getBoolean(KEY_ENABLED, true), // Auto ON by default
            hour = sp.getInt(KEY_HOUR, 10).coerceIn(0, 23),
            minute = sp.getInt(KEY_MINUTE, 0).coerceIn(0, 59)
        )
    }

    fun hasAskedPermissionOnce(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ASKED_PERM, false)

    fun markPermissionAsked(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ASKED_PERM, true)
            .apply()
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun formatTimeLabel(hour: Int, minute: Int): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val h12 = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format("%d:%02d %s", h12, minute, amPm)
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    context.getString(R.string.daily_notif_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = context.getString(R.string.daily_notif_channel_desc)
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun initializeAutoDailySchedule(context: Context) {
        val safeCtx = context.applicationContext
        ensureChannel(safeCtx)
        val settings = loadSettings(safeCtx)
        if (settings.enabled) {
            scheduleDailyWorker(safeCtx, settings.hour, settings.minute, replace = false)
        }
    }

    fun updateSettings(context: Context, enabled: Boolean, hour: Int, minute: Int) {
        val safeCtx = context.applicationContext
        ensureChannel(safeCtx)
        val safeHour = hour.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        safeCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ENABLED, enabled)
            .putInt(KEY_HOUR, safeHour)
            .putInt(KEY_MINUTE, safeMin)
            .apply()
        if (enabled) {
            scheduleDailyWorker(safeCtx, safeHour, safeMin, replace = true)
        } else {
            runCatching { WorkManager.getInstance(safeCtx).cancelUniqueWork(WORK_NAME) }
        }
    }

    private fun computeInitialDelayMs(hour: Int, minute: Int): Long {
        val now = Calendar.getInstance()
        val next = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return (next.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
    }

    private fun scheduleDailyWorker(context: Context, hour: Int, minute: Int, replace: Boolean) {
        runCatching {
            val delayMs = computeInitialDelayMs(hour, minute)
            val request = PeriodicWorkRequestBuilder<DailyNotificationWorker>(24, TimeUnit.HOURS)
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .addTag(WORK_NAME)
                .build()
            val policy = if (replace) {
                ExistingPeriodicWorkPolicy.UPDATE
            } else {
                ExistingPeriodicWorkPolicy.KEEP
            }
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(WORK_NAME, policy, request)
        }
    }

    fun showNextDailyNotification(context: Context, isTest: Boolean = false): Boolean {
        val safeCtx = context.applicationContext
        ensureChannel(safeCtx)
        if (!hasNotificationPermission(safeCtx)) return false

        val sp = safeCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val idx = (sp.getInt(KEY_LAST_MSG_IDX, -1) + 1) % messages.size
        sp.edit().putInt(KEY_LAST_MSG_IDX, idx).apply()
        val msg = messages[idx]

        val openIntent = Intent(safeCtx, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_OPEN_TARGET, msg.target)
        }
        val piFlags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getActivity(safeCtx, NOTIF_ID + idx, openIntent, piFlags)

        val notification = NotificationCompat.Builder(safeCtx, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_yt_notify)
            .setColor(0xFFCD1A2F.toInt())
            .setContentTitle(if (isTest) "Test: ${msg.title}" else msg.title)
            .setContentText(msg.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(msg.body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(safeCtx).notify(if (isTest) NOTIF_ID + 99 else NOTIF_ID, notification)
            true
        }.getOrDefault(false)
    }
}

class DailyNotificationWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val settings = DailyNotificationManager.loadSettings(applicationContext)
        if (!settings.enabled) return Result.success()
        DailyNotificationManager.showNextDailyNotification(applicationContext, isTest = false)
        return Result.success()
    }
}
