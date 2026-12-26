package com.example.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.util.LruCache
import com.example.model.MediaKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max
import kotlin.math.min

data class MediaInfo(
    val durationMs: Long,
    val width: Int,
    val height: Int,
    val rotationDeg: Int,
    val hasAudio: Boolean
)

object MediaInspector {

    // Small memory cache for timeline filmstrips and decoded images
    private val imageCache = object : LruCache<String, Bitmap>(24 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = (value.byteCount / 1024).coerceAtLeast(1)
    }

    suspend fun inspect(context: Context, uriString: String, kind: MediaKind): MediaInfo =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(uriString)
            if (kind == MediaKind.IMAGE) {
                return@withContext runCatching {
                    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    openStream(context, uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
                    MediaInfo(
                        durationMs = 5000L,
                        width = bounds.outWidth.coerceAtLeast(1),
                        height = bounds.outHeight.coerceAtLeast(1),
                        rotationDeg = readExifRotation(context, uri),
                        hasAudio = false
                    )
                }.getOrDefault(MediaInfo(5000L, 1080, 1080, 0, false))
            }

            val retriever = MediaMetadataRetriever()
            try {
                setDataSourceSafe(context, retriever, uri)
                val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(500L) ?: 5000L
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                    ?.toIntOrNull()?.coerceAtLeast(1) ?: 720
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                    ?.toIntOrNull()?.coerceAtLeast(1) ?: 1280
                val rot = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)
                    ?.toIntOrNull() ?: 0
                val hasAudio = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_AUDIO) == "yes"
                MediaInfo(duration, w, h, rot, hasAudio)
            } catch (_: Throwable) {
                MediaInfo(5000L, 720, 1280, 0, false)
            } finally {
                runCatching { retriever.release() }
            }
        }

    suspend fun inspectAudioDurationMs(context: Context, uriString: String): Long =
        withContext(Dispatchers.IO) {
            val uri = Uri.parse(uriString)
            val retriever = MediaMetadataRetriever()
            try {
                setDataSourceSafe(context, retriever, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.coerceAtLeast(500L) ?: 10_000L
            } catch (_: Throwable) {
                // Fallback via MediaExtractor
                val extractor = MediaExtractor()
                try {
                    setExtractorSourceSafe(context, extractor, uri)
                    var durUs = 0L
                    for (i in 0 until extractor.trackCount) {
                        val fmt = extractor.getTrackFormat(i)
                        if (fmt.containsKey(MediaFormat.KEY_DURATION)) {
                            durUs = max(durUs, fmt.getLong(MediaFormat.KEY_DURATION))
                        }
                    }
                    (durUs / 1000L).coerceAtLeast(500L)
                } catch (_: Throwable) {
                    10_000L
                } finally {
                    runCatching { extractor.release() }
                }
            } finally {
                runCatching { retriever.release() }
            }
        }

    fun loadImageScaled(context: Context, uriString: String, maxDim: Int): Bitmap? {
        val key = "img:$uriString:$maxDim"
        imageCache.get(key)?.let { if (!it.isRecycled) return it }
        val uri = Uri.parse(uriString)
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openStream(context, uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            val origW = bounds.outWidth
            val origH = bounds.outHeight
            if (origW <= 0 || origH <= 0) return null

            var sample = 1
            while (max(origW / sample, origH / sample) > maxDim * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = openStream(context, uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
                ?: return null
            val softwareBmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                decoded.config == Bitmap.Config.HARDWARE
            ) {
                val copy = decoded.copy(Bitmap.Config.ARGB_8888, false)
                decoded.recycle()
                copy ?: return null
            } else if (decoded.config != Bitmap.Config.ARGB_8888) {
                val copy = decoded.copy(Bitmap.Config.ARGB_8888, false)
                decoded.recycle()
                copy ?: return null
            } else {
                decoded
            }
            val rot = readExifRotation(context, uri)
            val rotated = if (rot != 0) {
                val m = Matrix().apply { postRotate(rot.toFloat()) }
                val r = Bitmap.createBitmap(softwareBmp, 0, 0, softwareBmp.width, softwareBmp.height, m, true)
                if (r !== softwareBmp) softwareBmp.recycle()
                r
            } else softwareBmp

            val scale = min(1f, maxDim.toFloat() / max(rotated.width, rotated.height).toFloat())
            val finalBmp = if (scale < 0.99f) {
                val s = Bitmap.createScaledBitmap(
                    rotated,
                    (rotated.width * scale).toInt().coerceAtLeast(1),
                    (rotated.height * scale).toInt().coerceAtLeast(1),
                    true
                )
                if (s !== rotated) rotated.recycle()
                s
            } else rotated

            imageCache.put(key, finalBmp)
            finalBmp
        } catch (_: Throwable) {
            null
        }
    }

    fun getVideoFrame(
        retriever: MediaMetadataRetriever,
        timeMs: Long,
        targetMaxDim: Int,
        exact: Boolean = false
    ): Bitmap? {
        return try {
            val option = if (exact) {
                MediaMetadataRetriever.OPTION_CLOSEST
            } else {
                MediaMetadataRetriever.OPTION_CLOSEST_SYNC
            }
            val timeUs = timeMs.coerceAtLeast(0L) * 1000L
            val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1 && targetMaxDim > 0) {
                retriever.getScaledFrameAtTime(timeUs, option, targetMaxDim, targetMaxDim)
            } else {
                retriever.getFrameAtTime(timeUs, option)
            }
            if (bmp == null) return null
            if (bmp.config != Bitmap.Config.ARGB_8888) {
                val copy = bmp.copy(Bitmap.Config.ARGB_8888, false)
                bmp.recycle()
                copy
            } else bmp
        } catch (_: Throwable) {
            null
        }
    }

    fun openRetriever(context: Context, uriString: String): MediaMetadataRetriever? {
        val retriever = MediaMetadataRetriever()
        return try {
            setDataSourceSafe(context, retriever, Uri.parse(uriString))
            retriever
        } catch (_: Throwable) {
            runCatching { retriever.release() }
            null
        }
    }

    suspend fun extractFilmstrip(
        context: Context,
        uriString: String,
        kind: MediaKind,
        trimStartMs: Long,
        trimEndMs: Long,
        frameCount: Int = 6
    ): List<Bitmap> = withContext(Dispatchers.IO) {
        val count = frameCount.coerceIn(1, 10)
        if (kind == MediaKind.IMAGE) {
            val bmp = loadImageScaled(context, uriString, 128) ?: return@withContext emptyList()
            val owned = runCatching {
                if (!bmp.isRecycled) bmp.copy(Bitmap.Config.ARGB_8888, false) else null
            }.getOrNull() ?: return@withContext emptyList()
            return@withContext listOf(owned)
        }
        val retriever = openRetriever(context, uriString) ?: return@withContext emptyList()
        try {
            val span = (trimEndMs - trimStartMs).coerceAtLeast(100L)
            buildList {
                for (i in 0 until count) {
                    val t = trimStartMs + (span * i / count.coerceAtLeast(1))
                    getVideoFrame(retriever, t, 120, exact = false)?.let { add(it) }
                }
            }
        } finally {
            runCatching { retriever.release() }
        }
    }

    suspend fun extractSingleFrame(
        context: Context,
        uriString: String,
        kind: MediaKind,
        timeMs: Long,
        maxDim: Int = 720,
        exact: Boolean = false
    ): Bitmap? = withContext(Dispatchers.IO) {
        if (kind == MediaKind.IMAGE) {
            return@withContext loadImageScaled(context, uriString, maxDim)
        }
        val retriever = openRetriever(context, uriString) ?: return@withContext null
        try {
            getVideoFrame(retriever, timeMs, maxDim, exact)
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun setDataSourceSafe(context: Context, retriever: MediaMetadataRetriever, uri: Uri) {
        if (uri.scheme == "file" && uri.path != null) {
            retriever.setDataSource(uri.path)
        } else {
            retriever.setDataSource(context, uri)
        }
    }

    fun setExtractorSourceSafe(context: Context, extractor: MediaExtractor, uri: Uri) {
        if (uri.scheme == "file" && uri.path != null && File(uri.path!!).exists()) {
            extractor.setDataSource(uri.path!!)
        } else {
            extractor.setDataSource(context, uri, null)
        }
    }

    private fun openStream(context: Context, uri: Uri) = try {
        if (uri.scheme == "file" && uri.path != null) {
            File(uri.path!!).inputStream()
        } else {
            context.contentResolver.openInputStream(uri)
        }
    } catch (_: Throwable) {
        null
    }

    private fun readExifRotation(context: Context, uri: Uri): Int = try {
        openStream(context, uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90
                ExifInterface.ORIENTATION_ROTATE_180 -> 180
                ExifInterface.ORIENTATION_ROTATE_270 -> 270
                else -> 0
            }
        } ?: 0
    } catch (_: Throwable) {
        0
    }
}
