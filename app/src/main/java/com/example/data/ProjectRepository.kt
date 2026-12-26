package com.example.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.AspectRatioMode
import com.example.model.AudioTrack
import com.example.model.ChromaKeySettings
import com.example.model.DrawPoint
import com.example.model.EffectLayer
import com.example.model.EffectType
import com.example.model.HandwritingStroke
import com.example.model.LayerKeyframe
import com.example.model.MediaKind
import com.example.model.OverlayBlendMode
import com.example.model.OverlayLayer
import com.example.model.StickerLayer
import com.example.model.TextAnimation
import com.example.model.TextFontStyle
import com.example.model.TextLayer
import com.example.model.TransitionType
import com.example.model.VideoClip
import com.example.model.VideoFilterPreset
import com.example.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class ProjectRepository(private val context: Context) {
    private val appContext = context.applicationContext
    private val projectsFile = File(appContext.filesDir, "video_projects.json")
    private val mediaDir = File(appContext.filesDir, "imported_media").apply { mkdirs() }
    private val thumbsDir = File(appContext.filesDir, "project_thumbs").apply { mkdirs() }

    suspend fun loadProjects(): List<VideoProject> = withContext(Dispatchers.IO) {
        if (!projectsFile.exists()) return@withContext emptyList()
        runCatching {
            val raw = projectsFile.readText()
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    parseProject(array.getJSONObject(i))?.let { add(it) }
                }
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    suspend fun saveProjects(projects: List<VideoProject>) = withContext(Dispatchers.IO) {
        runCatching {
            val array = JSONArray()
            projects.sortedByDescending { it.updatedAt }.forEach { array.put(toJson(it)) }
            val temp = File(appContext.filesDir, "video_projects.json.tmp")
            temp.writeText(array.toString())
            if (projectsFile.exists()) projectsFile.delete()
            temp.renameTo(projectsFile)
        }
    }

    /**
     * Copies picked media safely into app-private storage so drafts remain valid across app restarts
     * without requiring broad storage permissions.
     */
    suspend fun importMediaToAppStorage(uri: Uri, preferredExt: String): Pair<String, String> =
        withContext(Dispatchers.IO) {
            try {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Throwable) {
                // Not all Photo Picker URIs support persistable grants — copying below handles durability.
            }

            val displayName = queryDisplayName(uri) ?: "media_${System.currentTimeMillis()}.$preferredExt"
            val ext = displayName.substringAfterLast('.', preferredExt).lowercase().take(5)
                .ifBlank { preferredExt }
            val dest = File(mediaDir, "${UUID.randomUUID()}.$ext")
            try {
                appContext.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output ->
                        input.copyTo(output, bufferSize = 64 * 1024)
                    }
                }
                if (dest.exists() && dest.length() > 0L) {
                    return@withContext Uri.fromFile(dest).toString() to displayName.substringBeforeLast('.')
                        .take(28).ifBlank { "Clip" }
                }
            } catch (_: Throwable) {
                dest.delete()
            }
            return@withContext uri.toString() to displayName.substringBeforeLast('.').take(28).ifBlank { "Clip" }
        }

    fun getThumbnailFile(projectId: String): File = File(thumbsDir, "$projectId.jpg")

    private fun queryDisplayName(uri: Uri): String? = runCatching {
        appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
    }.getOrNull()

    private fun toJson(p: VideoProject): JSONObject = JSONObject().apply {
        put("id", p.id)
        put("title", p.title)
        put("aspectRatio", p.aspectRatio.name)
        put("createdAt", p.createdAt)
        put("updatedAt", p.updatedAt)
        put("thumbnailPath", p.thumbnailPath ?: JSONObject.NULL)
        put("mainClips", JSONArray().apply { p.mainClips.forEach { put(clipToJson(it)) } })
        put("overlays", JSONArray().apply { p.overlays.forEach { put(overlayToJson(it)) } })
        put("effects", JSONArray().apply { p.effects.forEach { put(effectToJson(it)) } })
        put("handwriting", JSONArray().apply { p.handwriting.forEach { put(strokeToJson(it)) } })
        put("textLayers", JSONArray().apply { p.textLayers.forEach { put(textToJson(it)) } })
        put("stickers", JSONArray().apply { p.stickers.forEach { put(stickerToJson(it)) } })
        put("audioTracks", JSONArray().apply { p.audioTracks.forEach { put(audioToJson(it)) } })
    }

    private fun clipToJson(c: VideoClip): JSONObject = JSONObject().apply {
        put("id", c.id)
        put("uriString", c.uriString)
        put("kind", c.kind.name)
        put("label", c.label)
        put("originalDurationMs", c.originalDurationMs)
        put("trimStartMs", c.trimStartMs)
        put("trimEndMs", c.trimEndMs)
        put("speed", c.speed.toDouble())
        put("volume", c.volume.toDouble())
        put("isMuted", c.isMuted)
        put("rotationDeg", c.rotationDeg)
        put("flipH", c.flipH)
        put("flipV", c.flipV)
        put("brightness", c.brightness.toDouble())
        put("contrast", c.contrast.toDouble())
        put("saturation", c.saturation.toDouble())
        put("filter", c.filter.name)
        put("transitionIn", c.transitionIn.name)
        put("transitionDurationMs", c.transitionDurationMs)
        put("scale", c.scale.toDouble())
        put("offsetX", c.offsetX.toDouble())
        put("offsetY", c.offsetY.toDouble())
        put("fitModeFill", c.fitModeFill)
        put("blurBackground", c.blurBackground)
        put("panZoomEnabled", c.panZoomEnabled)
        put("endScale", c.endScale.toDouble())
        put("endOffsetX", c.endOffsetX.toDouble())
        put("endOffsetY", c.endOffsetY.toDouble())
        put("chromaEnabled", c.chromaKey.enabled)
        put("chromaColor", c.chromaKey.keyColorHex)
        put("chromaSimilarity", c.chromaKey.similarity.toDouble())
        put("chromaSmoothness", c.chromaKey.smoothness.toDouble())
        put("chromaSpill", c.chromaKey.spillSuppression.toDouble())
        put("chromaBgColorHex", c.chromaBgColorHex)
        put("chromaBgImageUri", c.chromaBgImageUri ?: JSONObject.NULL)
        put("isReversed", c.isReversed)
        put("originalUriString", c.originalUriString ?: JSONObject.NULL)
        put("reversedUriString", c.reversedUriString ?: JSONObject.NULL)
    }

    private fun overlayToJson(o: OverlayLayer): JSONObject = JSONObject().apply {
        put("id", o.id)
        put("uriString", o.uriString)
        put("kind", o.kind.name)
        put("label", o.label)
        put("startMs", o.startMs)
        put("endMs", o.endMs)
        put("sourceTrimStartMs", o.sourceTrimStartMs)
        put("sourceDurationMs", o.sourceDurationMs)
        put("x", o.x.toDouble())
        put("y", o.y.toDouble())
        put("scale", o.scale.toDouble())
        put("rotationDeg", o.rotationDeg.toDouble())
        put("opacity", o.opacity.toDouble())
        put("volume", o.volume.toDouble())
        put("isMuted", o.isMuted)
        put("flipH", o.flipH)
        put("chromaEnabled", o.chromaKey.enabled)
        put("chromaColor", o.chromaKey.keyColorHex)
        put("chromaSimilarity", o.chromaKey.similarity.toDouble())
        put("chromaSmoothness", o.chromaKey.smoothness.toDouble())
        put("chromaSpill", o.chromaKey.spillSuppression.toDouble())
        put("blendMode", o.blendMode.name)
        put("keyframes", keyframesToJson(o.keyframes))
    }

    private fun keyframesToJson(list: List<LayerKeyframe>): JSONArray = JSONArray().apply {
        list.forEach { kf ->
            put(JSONObject().apply {
                put("offsetMs", kf.offsetMs)
                put("x", kf.x.toDouble())
                put("y", kf.y.toDouble())
                put("scale", kf.scale.toDouble())
                put("rotationDeg", kf.rotationDeg.toDouble())
            })
        }
    }

    private fun effectToJson(e: EffectLayer): JSONObject = JSONObject().apply {
        put("id", e.id)
        put("type", e.type.name)
        put("startMs", e.startMs)
        put("endMs", e.endMs)
        put("intensity", e.intensity.toDouble())
        put("x", e.x.toDouble())
        put("y", e.y.toDouble())
        put("widthFrac", e.widthFrac.toDouble())
        put("heightFrac", e.heightFrac.toDouble())
    }

    private fun strokeToJson(s: HandwritingStroke): JSONObject = JSONObject().apply {
        put("id", s.id)
        put("colorHex", s.colorHex)
        put("brushWidth", s.brushWidth.toDouble())
        put("startMs", s.startMs)
        put("endMs", s.endMs)
        put("points", JSONArray().apply {
            s.points.forEach { pt ->
                put(JSONArray().put(pt.x.toDouble()).put(pt.y.toDouble()))
            }
        })
    }

    private fun textToJson(t: TextLayer): JSONObject = JSONObject().apply {
        put("id", t.id)
        put("text", t.text)
        put("startMs", t.startMs)
        put("endMs", t.endMs)
        put("x", t.x.toDouble())
        put("y", t.y.toDouble())
        put("scale", t.scale.toDouble())
        put("rotationDeg", t.rotationDeg.toDouble())
        put("textColorHex", t.textColorHex)
        put("strokeColorHex", t.strokeColorHex)
        put("strokeWidth", t.strokeWidth.toDouble())
        put("bgColorHex", t.bgColorHex)
        put("fontStyle", t.fontStyle.name)
        put("animation", t.animation.name)
        put("keyframes", keyframesToJson(t.keyframes))
    }

    private fun stickerToJson(s: StickerLayer): JSONObject = JSONObject().apply {
        put("id", s.id)
        put("emoji", s.emoji)
        put("startMs", s.startMs)
        put("endMs", s.endMs)
        put("x", s.x.toDouble())
        put("y", s.y.toDouble())
        put("scale", s.scale.toDouble())
        put("rotationDeg", s.rotationDeg.toDouble())
        put("opacity", s.opacity.toDouble())
        put("animation", s.animation.name)
        put("flipH", s.flipH)
        put("keyframes", keyframesToJson(s.keyframes))
    }

    private fun audioToJson(a: AudioTrack): JSONObject = JSONObject().apply {
        put("id", a.id)
        put("uriString", a.uriString)
        put("label", a.label)
        put("isVoiceover", a.isVoiceover)
        put("startMs", a.startMs)
        put("endMs", a.endMs)
        put("sourceStartMs", a.sourceStartMs)
        put("sourceDurationMs", a.sourceDurationMs)
        put("volume", a.volume.toDouble())
        put("isMuted", a.isMuted)
        put("fadeInMs", a.fadeInMs)
        put("fadeOutMs", a.fadeOutMs)
    }

    private fun parseProject(j: JSONObject): VideoProject? = runCatching {
        val mainClips = j.optJSONArray("mainClips")?.let { arr ->
            (0 until arr.length()).mapNotNull { parseClip(arr.getJSONObject(it)) }
        } ?: emptyList()
        val overlays = j.optJSONArray("overlays")?.let { arr ->
            (0 until arr.length()).mapNotNull { parseOverlay(arr.getJSONObject(it)) }
        } ?: emptyList()
        val effects = j.optJSONArray("effects")?.let { arr ->
            (0 until arr.length()).mapNotNull { parseEffect(arr.getJSONObject(it)) }
        } ?: emptyList()
        val handwriting = j.optJSONArray("handwriting")?.let { arr ->
            (0 until arr.length()).mapNotNull { parseStroke(arr.getJSONObject(it)) }
        } ?: emptyList()
        val textLayers = j.optJSONArray("textLayers")?.let { arr ->
            (0 until arr.length()).mapNotNull { parseText(arr.getJSONObject(it)) }
        } ?: emptyList()
        val stickers = j.optJSONArray("stickers")?.let { arr ->
            (0 until arr.length()).mapNotNull { parseSticker(arr.getJSONObject(it)) }
        } ?: emptyList()
        val audioTracks = j.optJSONArray("audioTracks")?.let { arr ->
            (0 until arr.length()).mapNotNull { parseAudio(arr.getJSONObject(it)) }
        } ?: emptyList()
        VideoProject(
            id = j.getString("id"),
            title = j.optString("title", "Untitled Project"),
            aspectRatio = enumOrDefault(j.optString("aspectRatio"), AspectRatioMode.PORTRAIT_9_16),
            createdAt = j.optLong("createdAt", System.currentTimeMillis()),
            updatedAt = j.optLong("updatedAt", System.currentTimeMillis()),
            mainClips = mainClips,
            overlays = overlays,
            effects = effects,
            handwriting = handwriting,
            textLayers = textLayers,
            stickers = stickers,
            audioTracks = audioTracks,
            thumbnailPath = if (j.isNull("thumbnailPath")) null else j.optString("thumbnailPath").takeIf { it.isNotBlank() }
        )
    }.getOrNull()

    private fun parseClip(j: JSONObject): VideoClip? = runCatching {
        VideoClip(
            id = j.getString("id"),
            uriString = j.getString("uriString"),
            kind = enumOrDefault(j.optString("kind"), MediaKind.VIDEO),
            label = j.optString("label", "Clip"),
            originalDurationMs = j.optLong("originalDurationMs", 5000L),
            trimStartMs = j.optLong("trimStartMs", 0L),
            trimEndMs = j.optLong("trimEndMs", 5000L),
            speed = j.optDouble("speed", 1.0).toFloat(),
            volume = j.optDouble("volume", 1.0).toFloat(),
            isMuted = j.optBoolean("isMuted", false),
            rotationDeg = j.optInt("rotationDeg", 0),
            flipH = j.optBoolean("flipH", false),
            flipV = j.optBoolean("flipV", false),
            brightness = j.optDouble("brightness", 0.0).toFloat(),
            contrast = j.optDouble("contrast", 1.0).toFloat(),
            saturation = j.optDouble("saturation", 1.0).toFloat(),
            filter = enumOrDefault(j.optString("filter"), VideoFilterPreset.NONE),
            transitionIn = enumOrDefault(j.optString("transitionIn"), TransitionType.NONE),
            transitionDurationMs = j.optLong("transitionDurationMs", 600L),
            scale = j.optDouble("scale", 1.0).toFloat(),
            offsetX = j.optDouble("offsetX", 0.0).toFloat(),
            offsetY = j.optDouble("offsetY", 0.0).toFloat(),
            fitModeFill = j.optBoolean("fitModeFill", false),
            blurBackground = j.optBoolean("blurBackground", false),
            panZoomEnabled = j.optBoolean("panZoomEnabled", false),
            endScale = j.optDouble("endScale", 1.25).toFloat(),
            endOffsetX = j.optDouble("endOffsetX", 0.0).toFloat(),
            endOffsetY = j.optDouble("endOffsetY", 0.0).toFloat(),
            chromaKey = ChromaKeySettings(
                enabled = j.optBoolean("chromaEnabled", false),
                keyColorHex = j.optInt("chromaColor", 0xFF00D100.toInt()),
                similarity = j.optDouble("chromaSimilarity", 0.38).toFloat(),
                smoothness = j.optDouble("chromaSmoothness", 0.16).toFloat(),
                spillSuppression = j.optDouble("chromaSpill", 0.45).toFloat()
            ),
            chromaBgColorHex = j.optInt("chromaBgColorHex", 0xFF0A0C10.toInt()),
            chromaBgImageUri = if (j.isNull("chromaBgImageUri")) null else j.optString("chromaBgImageUri").takeIf { it.isNotBlank() },
            isReversed = j.optBoolean("isReversed", false),
            originalUriString = if (j.isNull("originalUriString")) null else j.optString("originalUriString").takeIf { it.isNotBlank() },
            reversedUriString = if (j.isNull("reversedUriString")) null else j.optString("reversedUriString").takeIf { it.isNotBlank() }
        )
    }.getOrNull()

    private fun parseOverlay(j: JSONObject): OverlayLayer? = runCatching {
        OverlayLayer(
            id = j.getString("id"),
            uriString = j.getString("uriString"),
            kind = enumOrDefault(j.optString("kind"), MediaKind.VIDEO),
            label = j.optString("label", "Overlay"),
            startMs = j.optLong("startMs", 0L),
            endMs = j.optLong("endMs", 5000L),
            sourceTrimStartMs = j.optLong("sourceTrimStartMs", 0L),
            sourceDurationMs = j.optLong("sourceDurationMs", 5000L),
            x = j.optDouble("x", 0.5).toFloat(),
            y = j.optDouble("y", 0.5).toFloat(),
            scale = j.optDouble("scale", 0.55).toFloat(),
            rotationDeg = j.optDouble("rotationDeg", 0.0).toFloat(),
            opacity = j.optDouble("opacity", 1.0).toFloat(),
            volume = j.optDouble("volume", 1.0).toFloat(),
            isMuted = j.optBoolean("isMuted", false),
            flipH = j.optBoolean("flipH", false),
            chromaKey = ChromaKeySettings(
                enabled = j.optBoolean("chromaEnabled", false),
                keyColorHex = j.optInt("chromaColor", 0xFF00D100.toInt()),
                similarity = j.optDouble("chromaSimilarity", 0.38).toFloat(),
                smoothness = j.optDouble("chromaSmoothness", 0.16).toFloat(),
                spillSuppression = j.optDouble("chromaSpill", 0.45).toFloat()
            ),
            blendMode = enumOrDefault(j.optString("blendMode"), OverlayBlendMode.NORMAL),
            keyframes = parseKeyframes(j.optJSONArray("keyframes"))
        )
    }.getOrNull()

    private fun parseKeyframes(arr: JSONArray?): List<LayerKeyframe> {
        if (arr == null) return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            runCatching {
                val o = arr.getJSONObject(i)
                LayerKeyframe(
                    offsetMs = o.optLong("offsetMs", 0L),
                    x = o.optDouble("x", 0.5).toFloat(),
                    y = o.optDouble("y", 0.5).toFloat(),
                    scale = o.optDouble("scale", 1.0).toFloat(),
                    rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat()
                )
            }.getOrNull()
        }.sortedBy { it.offsetMs }
    }

    private fun parseEffect(j: JSONObject): EffectLayer? = runCatching {
        EffectLayer(
            id = j.getString("id"),
            type = enumOrDefault(j.optString("type"), EffectType.BLUR),
            startMs = j.optLong("startMs", 0L),
            endMs = j.optLong("endMs", 4000L),
            intensity = j.optDouble("intensity", 0.6).toFloat(),
            x = j.optDouble("x", 0.5).toFloat(),
            y = j.optDouble("y", 0.5).toFloat(),
            widthFrac = j.optDouble("widthFrac", 0.55).toFloat(),
            heightFrac = j.optDouble("heightFrac", 0.35).toFloat()
        )
    }.getOrNull()

    private fun parseStroke(j: JSONObject): HandwritingStroke? = runCatching {
        val ptsArr = j.optJSONArray("points")
        val pts = if (ptsArr != null) {
            (0 until ptsArr.length()).mapNotNull { i ->
                val pair = ptsArr.optJSONArray(i) ?: return@mapNotNull null
                if (pair.length() >= 2) DrawPoint(pair.optDouble(0).toFloat(), pair.optDouble(1).toFloat()) else null
            }
        } else emptyList()
        HandwritingStroke(
            id = j.getString("id"),
            colorHex = j.optInt("colorHex", 0xFFFF403A.toInt()),
            brushWidth = j.optDouble("brushWidth", 10.0).toFloat(),
            points = pts,
            startMs = j.optLong("startMs", 0L),
            endMs = j.optLong("endMs", 4000L)
        )
    }.getOrNull()

    private fun parseText(j: JSONObject): TextLayer? = runCatching {
        TextLayer(
            id = j.getString("id"),
            text = j.optString("text", "Title"),
            startMs = j.optLong("startMs", 0L),
            endMs = j.optLong("endMs", 4000L),
            x = j.optDouble("x", 0.5).toFloat(),
            y = j.optDouble("y", 0.78).toFloat(),
            scale = j.optDouble("scale", 1.0).toFloat(),
            rotationDeg = j.optDouble("rotationDeg", 0.0).toFloat(),
            textColorHex = j.optInt("textColorHex", 0xFFFFFFFF.toInt()),
            strokeColorHex = j.optInt("strokeColorHex", 0xFF000000.toInt()),
            strokeWidth = j.optDouble("strokeWidth", 4.0).toFloat(),
            bgColorHex = j.optInt("bgColorHex", 0),
            fontStyle = enumOrDefault(j.optString("fontStyle"), TextFontStyle.MODERN),
            animation = enumOrDefault(j.optString("animation"), TextAnimation.POP),
            keyframes = parseKeyframes(j.optJSONArray("keyframes"))
        )
    }.getOrNull()

    private fun parseSticker(j: JSONObject): StickerLayer? = runCatching {
        StickerLayer(
            id = j.getString("id"),
            emoji = j.optString("emoji", "🔥"),
            startMs = j.optLong("startMs", 0L),
            endMs = j.optLong("endMs", 3500L),
            x = j.optDouble("x", 0.5).toFloat(),
            y = j.optDouble("y", 0.28).toFloat(),
            scale = j.optDouble("scale", 1.0).toFloat(),
            rotationDeg = j.optDouble("rotationDeg", 0.0).toFloat(),
            opacity = j.optDouble("opacity", 1.0).toFloat(),
            animation = enumOrDefault(j.optString("animation"), TextAnimation.POP),
            flipH = j.optBoolean("flipH", false),
            keyframes = parseKeyframes(j.optJSONArray("keyframes"))
        )
    }.getOrNull()

    private fun parseAudio(j: JSONObject): AudioTrack? = runCatching {
        AudioTrack(
            id = j.getString("id"),
            uriString = j.getString("uriString"),
            label = j.optString("label", "Audio"),
            isVoiceover = j.optBoolean("isVoiceover", false),
            startMs = j.optLong("startMs", 0L),
            endMs = j.optLong("endMs", 5000L),
            sourceStartMs = j.optLong("sourceStartMs", 0L),
            sourceDurationMs = j.optLong("sourceDurationMs", 5000L),
            volume = j.optDouble("volume", 0.9).toFloat(),
            isMuted = j.optBoolean("isMuted", false),
            fadeInMs = j.optLong("fadeInMs", 300L),
            fadeOutMs = j.optLong("fadeOutMs", 400L)
        )
    }.getOrNull()

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String, default: T): T =
        enumValues<T>().firstOrNull { it.name == name } ?: default
}
