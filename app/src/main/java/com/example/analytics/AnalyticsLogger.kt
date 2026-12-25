package com.example.analytics

import android.content.Context
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics

object AnalyticsLogger {
    private const val TAG = "StudioAnalytics"

    private fun analytics(context: Context): FirebaseAnalytics? {
        return try {
            FirebaseAnalytics.getInstance(context.applicationContext)
        } catch (t: Throwable) {
            Log.w(TAG, "FirebaseAnalytics unavailable: ${t.message}")
            null
        }
    }

    fun logEvent(context: Context, name: String, params: Bundle? = null) {
        try {
            analytics(context)?.logEvent(name, params)
        } catch (t: Throwable) {
            Log.w(TAG, "logEvent($name) failed: ${t.message}")
        }
    }

    fun logProjectCreated(context: Context, aspectRatio: String) {
        val bundle = Bundle().apply {
            putString("aspect_ratio", aspectRatio)
        }
        logEvent(context, "project_created", bundle)
    }

    fun logMediaAdded(context: Context, mediaType: String, isOverlay: Boolean) {
        val bundle = Bundle().apply {
            putString("media_type", mediaType)
            putBoolean("is_overlay", isOverlay)
        }
        logEvent(context, "media_added", bundle)
    }

    fun logChromaKeyToggled(context: Context, enabled: Boolean) {
        val bundle = Bundle().apply {
            putBoolean("enabled", enabled)
        }
        logEvent(context, "chroma_key_toggled", bundle)
    }

    fun logWatermarkRewardUnlocked(context: Context) {
        logEvent(context, "watermark_reward_unlocked", null)
    }

    fun logExportCompleted(context: Context, resolution: String, aspectRatio: String, watermarkRemoved: Boolean) {
        val bundle = Bundle().apply {
            putString("resolution", resolution)
            putString("aspect_ratio", aspectRatio)
            putBoolean("watermark_removed", watermarkRemoved)
        }
        logEvent(context, "export_completed", bundle)
    }
}
