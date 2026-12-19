package com.example.util

import android.content.Context
import java.util.Calendar

/**
 * Local-only retention & personalization tracker (zero network / zero permissions).
 * Tracks daily open streak, recently used tools, and favorited tools.
 */
object UsageTracker {
    private const val PREFS_NAME = "omnitools_retention_prefs"
    private const val KEY_RECENTS = "recent_tool_ids"
    private const val KEY_FAVORITES = "favorite_tool_ids"
    private const val KEY_STREAK = "daily_streak_count"
    private const val KEY_LAST_DAY_KEY = "last_open_day_key"
    private const val KEY_TOTAL_USES = "total_tool_opens"
    private const val MAX_RECENTS = 8

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun todayKey(): Int {
        val cal = Calendar.getInstance()
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    private fun yesterdayKey(): Int {
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
    }

    fun recordDailyOpen(context: Context): Int {
        val p = prefs(context)
        val today = todayKey()
        val last = p.getInt(KEY_LAST_DAY_KEY, -1)
        val currentStreak = p.getInt(KEY_STREAK, 0)
        val nextStreak = when {
            last == today -> currentStreak.coerceAtLeast(1)
            last == yesterdayKey() -> (currentStreak + 1).coerceAtLeast(1)
            else -> 1
        }
        if (last != today || currentStreak != nextStreak) {
            p.edit()
                .putInt(KEY_LAST_DAY_KEY, today)
                .putInt(KEY_STREAK, nextStreak)
                .apply()
        }
        return nextStreak
    }

    fun getStreak(context: Context): Int = prefs(context).getInt(KEY_STREAK, 1).coerceAtLeast(1)

    fun getTotalUses(context: Context): Int = prefs(context).getInt(KEY_TOTAL_USES, 0)

    fun recordToolOpen(context: Context, toolId: String) {
        val p = prefs(context)
        val current = getRecentToolIds(context).toMutableList()
        current.remove(toolId)
        current.add(0, toolId)
        val trimmed = current.take(MAX_RECENTS)
        p.edit()
            .putString(KEY_RECENTS, trimmed.joinToString(","))
            .putInt(KEY_TOTAL_USES, p.getInt(KEY_TOTAL_USES, 0) + 1)
            .apply()
    }

    fun getRecentToolIds(context: Context): List<String> {
        val raw = prefs(context).getString(KEY_RECENTS, "") ?: ""
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }
    }

    fun getFavoriteToolIds(context: Context): Set<String> {
        val raw = prefs(context).getString(KEY_FAVORITES, "") ?: ""
        return raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }

    fun toggleFavorite(context: Context, toolId: String): Set<String> {
        val next = getFavoriteToolIds(context).toMutableSet()
        if (!next.add(toolId)) next.remove(toolId)
        prefs(context).edit().putString(KEY_FAVORITES, next.joinToString(",")).apply()
        return next
    }

    fun getHighScore(context: Context, key: String): Int =
        prefs(context).getInt("hs_$key", 0)

    fun saveHighScoreIfBetter(context: Context, key: String, score: Int): Boolean {
        val current = getHighScore(context, key)
        if (score > current) {
            prefs(context).edit().putInt("hs_$key", score).apply()
            return true
        }
        return false
    }

    fun getLowScore(context: Context, key: String): Int =
        prefs(context).getInt("ls_$key", 0)

    fun saveLowScoreIfBetter(context: Context, key: String, value: Int): Boolean {
        val current = getLowScore(context, key)
        if (current == 0 || value < current) {
            prefs(context).edit().putInt("ls_$key", value).apply()
            return true
        }
        return false
    }

    fun getDailySeed(): Int = todayKey()
}
