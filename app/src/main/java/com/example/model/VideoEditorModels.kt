package com.example.model

import java.util.UUID

enum class AspectRatioMode(
    val label: String,
    val subtitle: String,
    val widthRatio: Int,
    val heightRatio: Int
) {
    PORTRAIT_9_16("9:16", "Reels / Shorts / Status", 9, 16),
    LANDSCAPE_16_9("16:9", "YouTube / Full HD", 16, 9);

    val ratio: Float get() = widthRatio.toFloat() / heightRatio.toFloat()

    fun exportDimensions(resolution: ExportResolution): Pair<Int, Int> {
        val shortSide = resolution.shortSide
        val longSide = (shortSide * 16f / 9f).toInt().let { if (it % 2 == 0) it else it + 1 }
        return when (this) {
            PORTRAIT_9_16 -> shortSide to longSide
            LANDSCAPE_16_9 -> longSide to shortSide
        }
    }
}

enum class MediaKind { VIDEO, IMAGE }

enum class VideoFilterPreset(val label: String) {
    NONE("Original"),
    VIVID("Vivid"),
    CINEMA("Cinema"),
    WARM("Warm"),
    COOL("Cool"),
    VINTAGE("Vintage"),
    BW("B&W"),
    MOODY("Moody"),
    MATTE("Matte"),
    GOLDEN("Golden"),
    CYBER("Cyber"),
    DRAMATIC("Dramatic"),
    SEPIA("Sepia")
}

enum class TransitionType(val label: String) {
    NONE("None"),
    FADE("Fade Black"),
    DISSOLVE("Dissolve"),
    SLIDE_LEFT("Slide Left"),
    ZOOM_IN("Zoom In"),
    WIPE_UP("Wipe Up"),
    FLASH_WHITE("Flash"),
    GLITCH_ZOOM("Pop Zoom")
}

enum class OverlayBlendMode(val label: String) {
    NORMAL("Normal"),
    SCREEN("Screen"),
    MULTIPLY("Multiply"),
    OVERLAY("Overlay"),
    DARKEN("Darken"),
    LIGHTEN("Lighten")
}

data class LayerKeyframe(
    val offsetMs: Long,
    val x: Float,
    val y: Float,
    val scale: Float,
    val rotationDeg: Float
)

enum class TextAnimation(val label: String) {
    NONE("Static"),
    FADE("Fade"),
    POP("Pop"),
    SLIDE_UP("Slide Up"),
    SLIDE_LEFT("Slide Left"),
    SPIN_IN("Spin"),
    PULSE("Pulse")
}

enum class TextFontStyle(val label: String) {
    MODERN("Modern"),
    BOLD("Impact"),
    SERIF("Classic"),
    MONO("Typewriter")
}

enum class ExportResolution(val label: String, val badge: String, val shortSide: Int, val bitrateMbps: Int) {
    P480("480p", "SD", 480, 4),
    P720("720p", "HD", 720, 8),
    P1080("1080p", "Full HD", 1080, 14)
}

enum class ExportQuality(val label: String, val multiplier: Float) {
    STANDARD("Balanced", 0.8f),
    HIGH("High Quality", 1.25f)
}

data class ChromaKeySettings(
    val enabled: Boolean = false,
    val keyColorHex: Int = 0xFF00D100.toInt(),
    val similarity: Float = 0.38f,      // 0.05..0.95
    val smoothness: Float = 0.16f,      // 0.01..0.5
    val spillSuppression: Float = 0.45f, // 0..1
    val showMask: Boolean = false       // KineMaster-style B&W alpha matte preview
)

data class VideoClip(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val kind: MediaKind = MediaKind.VIDEO,
    val label: String = "Clip",
    val originalDurationMs: Long = 5000L,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = 5000L,
    val speed: Float = 1f,
    val volume: Float = 1f,
    val isMuted: Boolean = false,
    val rotationDeg: Int = 0,
    val flipH: Boolean = false,
    val flipV: Boolean = false,
    val brightness: Float = 0f,     // -0.5..0.5
    val contrast: Float = 1f,       // 0.5..1.8
    val saturation: Float = 1f,     // 0..2
    val filter: VideoFilterPreset = VideoFilterPreset.NONE,
    val transitionIn: TransitionType = TransitionType.NONE,
    val transitionDurationMs: Long = 600L,
    val scale: Float = 1f,          // 1..3
    val offsetX: Float = 0f,        // -1..1
    val offsetY: Float = 0f,        // -1..1
    val fitModeFill: Boolean = false,
    val blurBackground: Boolean = false,
    val panZoomEnabled: Boolean = false,
    val endScale: Float = 1.25f,
    val endOffsetX: Float = 0f,
    val endOffsetY: Float = 0f,
    val chromaKey: ChromaKeySettings = ChromaKeySettings(),
    val chromaBgColorHex: Int = 0xFF0A0C10.toInt(),
    val chromaBgImageUri: String? = null,
    val isReversed: Boolean = false,
    val originalUriString: String? = null,
    val reversedUriString: String? = null
) {
    val trimmedSourceDurationMs: Long
        get() = (trimEndMs - trimStartMs).coerceAtLeast(300L)

    val outputDurationMs: Long
        get() = (trimmedSourceDurationMs / speed.coerceIn(0.25f, 4f)).toLong().coerceAtLeast(300L)
}

data class OverlayLayer(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val kind: MediaKind = MediaKind.VIDEO,
    val label: String = "Overlay",
    val startMs: Long = 0L,
    val endMs: Long = 5000L,
    val sourceTrimStartMs: Long = 0L,
    val sourceDurationMs: Long = 5000L,
    val x: Float = 0.5f,            // 0..1 normalized center
    val y: Float = 0.5f,            // 0..1 normalized center
    val scale: Float = 0.55f,       // relative to preview width
    val rotationDeg: Float = 0f,
    val opacity: Float = 1f,
    val volume: Float = 1f,
    val isMuted: Boolean = false,
    val flipH: Boolean = false,
    val chromaKey: ChromaKeySettings = ChromaKeySettings(),
    val blendMode: OverlayBlendMode = OverlayBlendMode.NORMAL,
    val keyframes: List<LayerKeyframe> = emptyList()
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(300L)
}

data class TextLayer(
    val id: String = UUID.randomUUID().toString(),
    val text: String = "Your Title",
    val startMs: Long = 0L,
    val endMs: Long = 4000L,
    val x: Float = 0.5f,
    val y: Float = 0.78f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val textColorHex: Int = 0xFFFFFFFF.toInt(),
    val strokeColorHex: Int = 0xFF000000.toInt(),
    val strokeWidth: Float = 4f,
    val bgColorHex: Int = 0x00000000,
    val fontStyle: TextFontStyle = TextFontStyle.MODERN,
    val animation: TextAnimation = TextAnimation.POP,
    val keyframes: List<LayerKeyframe> = emptyList()
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(300L)
}

data class StickerLayer(
    val id: String = UUID.randomUUID().toString(),
    val emoji: String = "🔥",
    val startMs: Long = 0L,
    val endMs: Long = 3500L,
    val x: Float = 0.5f,
    val y: Float = 0.28f,
    val scale: Float = 1f,
    val rotationDeg: Float = 0f,
    val opacity: Float = 1f,
    val animation: TextAnimation = TextAnimation.POP,
    val flipH: Boolean = false,
    val keyframes: List<LayerKeyframe> = emptyList()
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(300L)
}

data class AudioTrack(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val label: String = "Audio",
    val isVoiceover: Boolean = false,
    val startMs: Long = 0L,
    val endMs: Long = 5000L,
    val sourceStartMs: Long = 0L,
    val sourceDurationMs: Long = 5000L,
    val volume: Float = 0.9f,
    val isMuted: Boolean = false,
    val fadeInMs: Long = 300L,
    val fadeOutMs: Long = 400L
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(300L)
}

enum class EffectType(val label: String) {
    BLUR("Mosaic Blur"),
    PIXELATE("Pixelate"),
    VIGNETTE("Vignette"),
    WARM_GLOW("Warm Glow")
}

data class EffectLayer(
    val id: String = UUID.randomUUID().toString(),
    val type: EffectType = EffectType.BLUR,
    val startMs: Long = 0L,
    val endMs: Long = 4000L,
    val intensity: Float = 0.6f,    // 0.1..1.0
    val x: Float = 0.5f,            // 0..1 normalized center
    val y: Float = 0.5f,            // 0..1 normalized center
    val widthFrac: Float = 0.55f,   // 0.15..1.0
    val heightFrac: Float = 0.35f   // 0.15..1.0
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(300L)
}

data class DrawPoint(val x: Float, val y: Float)

data class HandwritingStroke(
    val id: String = UUID.randomUUID().toString(),
    val colorHex: Int = 0xFFFF403A.toInt(),
    val brushWidth: Float = 10f,    // relative brush size 4..36
    val points: List<DrawPoint> = emptyList(),
    val startMs: Long = 0L,
    val endMs: Long = 4000L
) {
    val durationMs: Long get() = (endMs - startMs).coerceAtLeast(300L)
}

data class VideoProject(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "Untitled Project",
    val aspectRatio: AspectRatioMode = AspectRatioMode.PORTRAIT_9_16,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val mainClips: List<VideoClip> = emptyList(),
    val overlays: List<OverlayLayer> = emptyList(),
    val effects: List<EffectLayer> = emptyList(),
    val handwriting: List<HandwritingStroke> = emptyList(),
    val textLayers: List<TextLayer> = emptyList(),
    val stickers: List<StickerLayer> = emptyList(),
    val audioTracks: List<AudioTrack> = emptyList(),
    val thumbnailPath: String? = null
) {
    val mainDurationMs: Long
        get() = mainClips.sumOf { it.outputDurationMs }

    val totalDurationMs: Long
        get() = maxOf(
            mainDurationMs,
            overlays.maxOfOrNull { it.endMs } ?: 0L,
            effects.maxOfOrNull { it.endMs } ?: 0L,
            handwriting.maxOfOrNull { it.endMs } ?: 0L,
            textLayers.maxOfOrNull { it.endMs } ?: 0L,
            stickers.maxOfOrNull { it.endMs } ?: 0L,
            audioTracks.maxOfOrNull { it.endMs } ?: 0L
        )
}

data class ExportSettings(
    val resolution: ExportResolution = ExportResolution.P720,
    val fps: Int = 30,
    val quality: ExportQuality = ExportQuality.STANDARD,
    val removeWatermark: Boolean = false
)

sealed class ExportState {
    data object Idle : ExportState()
    data class Exporting(
        val progress: Float,
        val stage: String,
        val etaSeconds: Int = -1,
        val elapsedSeconds: Int = 0
    ) : ExportState()
    data class Success(
        val outputUriString: String,
        val fileName: String,
        val sizeBytes: Long,
        val durationMs: Long,
        val watermarkRemoved: Boolean
    ) : ExportState()
    data class Error(val message: String) : ExportState()
}

sealed class SelectedTrackItem {
    data object None : SelectedTrackItem()
    data class MainClip(val id: String) : SelectedTrackItem()
    data class Overlay(val id: String) : SelectedTrackItem()
    data class Effect(val id: String) : SelectedTrackItem()
    data class Drawing(val id: String) : SelectedTrackItem()
    data class Text(val id: String) : SelectedTrackItem()
    data class Sticker(val id: String) : SelectedTrackItem()
    data class Audio(val id: String) : SelectedTrackItem()
}

enum class EditorPanel {
    NONE,
    CHROMA_KEY,
    FILTER_ADJUST,
    SPEED,
    TRANSFORM,
    TRIM,
    TRANSITION,
    VOLUME,
    TEXT_EDIT,
    STICKER_PICK,
    VOICEOVER,
    OVERLAY_PROPS,
    EFFECT_EDIT,
    HANDWRITING,
    BLEND_MODE,
    PAN_ZOOM,
    STICKER_EDIT,
    MUSIC_LIBRARY
}

fun formatTimecode(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalSeconds = clamped / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    val tenths = (clamped % 1000L) / 100L
    return String.format("%02d:%02d.%d", minutes, seconds, tenths)
}

fun formatShortDuration(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalSeconds = clamped / 1000L
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format("%02d:%02d", minutes, seconds)
}
