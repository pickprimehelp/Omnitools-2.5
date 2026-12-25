package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EditorPanel
import com.example.model.SelectedTrackItem
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaCrimsonDark
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

/**
 * The iconic KineMaster circular Media Wheel:
 *  - TOP: Media (Video/Photo)
 *  - LEFT: Layer (Overlay, Chroma Key, Text, Sticker)
 *  - RIGHT: Audio (Music)
 *  - BOTTOM: REC (Voiceover)
 *  - CENTER: Signature glowing coral-red Play/Pause/Stop button
 */
@Composable
fun KineMediaWheel(
    isPlaying: Boolean,
    isRecording: Boolean,
    showLayerMenu: Boolean,
    wheelSize: Dp,
    onMediaClick: () -> Unit,
    onLayerClick: () -> Unit,
    onAudioClick: () -> Unit,
    onRecClick: () -> Unit,
    onCenterPlayClick: () -> Unit,
    onLayerOverlayMedia: () -> Unit,
    onLayerChromaKey: () -> Unit,
    onLayerEffect: () -> Unit,
    onLayerHandwriting: () -> Unit,
    onLayerText: () -> Unit,
    onLayerSticker: () -> Unit,
    modifier: Modifier = Modifier
) {
    val centerSize = (wheelSize * 0.36f).coerceAtLeast(48.dp)
    val quadSize = (wheelSize * 0.30f).coerceAtLeast(48.dp)

    Box(
        modifier = modifier.size(wheelSize),
        contentAlignment = Alignment.Center
    ) {
        if (showLayerMenu) {
            // Iconic KineMaster Layer submenu drawer right inside the wheel panel!
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp))
                    .background(StudioPanel)
                    .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                    .padding(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Layer",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = KineYellow,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                    IconButton(onClick = onLayerClick) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Close layer menu",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    LayerMenuItem(Icons.Rounded.PermMedia, "Media", ChromaTeal, onLayerOverlayMedia)
                    LayerMenuItem(Icons.Rounded.AutoAwesome, "Chroma Key", Color(0xFF4ADE80), onLayerChromaKey)
                    LayerMenuItem(Icons.Rounded.BlurOn, "FX Effect", Color(0xFFB388FF), onLayerEffect)
                    LayerMenuItem(Icons.Rounded.TextFields, "Text", KineYellow, onLayerText)
                    LayerMenuItem(Icons.Rounded.EmojiEmotions, "Sticker", Color(0xFFCE93D8), onLayerSticker)
                    LayerMenuItem(Icons.Rounded.Brush, "Handwriting", Color(0xFFFF8A65), onLayerHandwriting)
                }
            }
            return@Box
        }

        // Outer metallic matte ring
        Canvas(modifier = Modifier.fillMaxSize()) {
            val r = size.minDimension / 2f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF2B2B33), Color(0xFF1A1A1F), Color(0xFF141418))
                ),
                radius = r
            )
            drawCircle(
                color = Color(0xFF3E3E48),
                radius = r - 1.5f,
                style = Stroke(width = 2.5f)
            )
            drawCircle(
                color = Color(0xFF26262E),
                radius = r * 0.44f,
                style = Stroke(width = 2f)
            )
            // Subtle diagonal KineMaster quadrant dividers
            val c = center
            val inner = r * 0.44f
            val outer = r * 0.96f
            val d = 0.7071f
            listOf(
                Offset(d, d), Offset(-d, d), Offset(d, -d), Offset(-d, -d)
            ).forEach { dir ->
                drawLine(
                    color = Color(0xFF32323B),
                    start = Offset(c.x + dir.x * inner, c.y + dir.y * inner),
                    end = Offset(c.x + dir.x * outer, c.y + dir.y * outer),
                    strokeWidth = 1.6f
                )
            }
        }

        // TOP — Media
        WheelSegmentButton(
            icon = Icons.Rounded.PermMedia,
            label = "Media",
            tint = Color.White,
            onClick = onMediaClick,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 2.dp)
                .size(quadSize)
                .testTag("wheel_media_button")
        )

        // LEFT — Layer
        WheelSegmentButton(
            icon = Icons.Rounded.Layers,
            label = "Layer",
            tint = ChromaTeal,
            onClick = onLayerClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 2.dp)
                .size(quadSize)
                .testTag("wheel_layer_button")
        )

        // RIGHT — Audio
        WheelSegmentButton(
            icon = Icons.Rounded.MusicNote,
            label = "Audio",
            tint = Color(0xFF66BB6A),
            onClick = onAudioClick,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 2.dp)
                .size(quadSize)
                .testTag("wheel_audio_button")
        )

        // BOTTOM — Voice REC
        WheelSegmentButton(
            icon = Icons.Rounded.Mic,
            label = "REC",
            tint = if (isRecording) CinemaCrimson else Color(0xFFFF80AB),
            onClick = onRecClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 2.dp)
                .size(quadSize)
                .testTag("wheel_rec_button")
        )

        // CENTER — Iconic glowing coral-red circle Play/Pause/Stop button
        Box(
            modifier = Modifier
                .size(centerSize)
                .shadow(10.dp, CircleShape, ambientColor = CinemaCrimson, spotColor = CinemaCrimson)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFF5A52), CinemaCrimson, CinemaCrimsonDark)
                    )
                )
                .border(2.5.dp, Color(0xFFFF9A95).copy(alpha = 0.7f), CircleShape)
                .clickable(onClick = onCenterPlayClick)
                .testTag("wheel_center_play_button"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    isRecording -> Icons.Rounded.Stop
                    isPlaying -> Icons.Rounded.Pause
                    else -> Icons.Rounded.PlayArrow
                },
                contentDescription = if (isPlaying) "Pause" else "Play",
                tint = Color.White,
                modifier = Modifier.size(centerSize * 0.48f)
            )
        }
    }
}

@Composable
private fun WheelSegmentButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(CircleShape)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Bold
            ),
            color = StudioTextPrimary,
            maxLines = 1
        )
    }
}

@Composable
private fun LayerMenuItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(StudioCard)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            maxLines = 1
        )
    }
}

/**
 * Iconic KineMaster 2-column properties grid shown in the RIGHT panel whenever a clip/layer is selected.
 */
@Composable
fun KinePropertiesGrid(
    selectedItem: SelectedTrackItem,
    activePanel: EditorPanel,
    onDeselect: () -> Unit,
    onOpenPanel: (EditorPanel) -> Unit,
    onSplit: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    onChromaQuickOpen: () -> Unit,
    onMoveClip: (Int) -> Unit = {},
    onAddKeyframe: () -> Unit = {},
    onReverseClip: () -> Unit = {},
    onFlipSticker: () -> Unit = {},
    isMainClipReversed: Boolean = false,
    isMainClipChromaEnabled: Boolean = false,
    modifier: Modifier = Modifier
) {
    val headerTitle = when (selectedItem) {
        is SelectedTrackItem.MainClip -> "Video Clip"
        is SelectedTrackItem.Overlay -> "Overlay"
        is SelectedTrackItem.Effect -> "FX Effect"
        is SelectedTrackItem.Drawing -> "Handwriting"
        is SelectedTrackItem.Text -> "Text"
        is SelectedTrackItem.Sticker -> "Sticker"
        is SelectedTrackItem.Audio -> "Audio"
        SelectedTrackItem.None -> "Properties"
    }

    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioSurface)
            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
            .padding(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onDeselect) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to Media Wheel",
                        tint = KineYellow,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = headerTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = KineYellow,
                    maxLines = 1
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            when (selectedItem) {
                is SelectedTrackItem.MainClip -> {
                    PropRow(
                        PropItem(Icons.Rounded.ContentCut, "Split", onSplit, false),
                        PropItem(Icons.Rounded.Tune, "Trim", { onOpenPanel(EditorPanel.TRIM) }, activePanel == EditorPanel.TRIM)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.AutoAwesome, "Chroma", onChromaQuickOpen, activePanel == EditorPanel.CHROMA_KEY || isMainClipChromaEnabled, Color(0xFF4ADE80)),
                        PropItem(Icons.Rounded.Replay, if (isMainClipReversed) "Normal" else "Reverse", onReverseClip, isMainClipReversed, if (isMainClipReversed) KineYellow else Color(0xFFFF8A65))
                    )
                    PropRow(
                        PropItem(Icons.Rounded.Speed, "Speed", { onOpenPanel(EditorPanel.SPEED) }, activePanel == EditorPanel.SPEED),
                        PropItem(Icons.Rounded.VolumeUp, "Mixer", { onOpenPanel(EditorPanel.VOLUME) }, activePanel == EditorPanel.VOLUME)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.FilterVintage, "Filter", { onOpenPanel(EditorPanel.FILTER_ADJUST) }, activePanel == EditorPanel.FILTER_ADJUST),
                        PropItem(Icons.Rounded.RotateRight, "Rotate", { onOpenPanel(EditorPanel.TRANSFORM) }, activePanel == EditorPanel.TRANSFORM)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.SwapHoriz, "Trans", { onOpenPanel(EditorPanel.TRANSITION) }, activePanel == EditorPanel.TRANSITION),
                        PropItem(Icons.Rounded.ZoomOutMap, "PanZoom", { onOpenPanel(EditorPanel.PAN_ZOOM) }, activePanel == EditorPanel.PAN_ZOOM, KineYellow)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.ContentCopy, "Copy", onDuplicate, false),
                        PropItem(Icons.AutoMirrored.Rounded.ArrowBack, "Move L", { onMoveClip(-1) }, false, ChromaTeal)
                    )
                    PropRow(
                        PropItem(Icons.AutoMirrored.Rounded.ArrowForward, "Move R", { onMoveClip(1) }, false, ChromaTeal),
                        PropItem(Icons.Rounded.DeleteOutline, "Delete", onDelete, false, CinemaCrimson)
                    )
                }
                is SelectedTrackItem.Overlay -> {
                    PropRow(
                        PropItem(Icons.Rounded.AutoAwesome, "Chroma", onChromaQuickOpen, activePanel == EditorPanel.CHROMA_KEY, Color(0xFF4ADE80)),
                        PropItem(Icons.Rounded.Layers, "Blend", { onOpenPanel(EditorPanel.BLEND_MODE) }, activePanel == EditorPanel.BLEND_MODE, ChromaTeal)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.Tune, "Alpha", { onOpenPanel(EditorPanel.OVERLAY_PROPS) }, activePanel == EditorPanel.OVERLAY_PROPS),
                        PropItem(Icons.Rounded.VolumeUp, "Mixer", { onOpenPanel(EditorPanel.VOLUME) }, activePanel == EditorPanel.VOLUME)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.AutoAwesome, "Key ◆", onAddKeyframe, false, KineYellow),
                        PropItem(Icons.Rounded.ContentCopy, "Copy", onDuplicate, false)
                    )
                }
                is SelectedTrackItem.Effect -> {
                    PropRow(
                        PropItem(Icons.Rounded.BlurOn, "FX Edit", { onOpenPanel(EditorPanel.EFFECT_EDIT) }, activePanel == EditorPanel.EFFECT_EDIT, Color(0xFFB388FF)),
                        PropItem(Icons.Rounded.DeleteOutline, "Delete", onDelete, false, CinemaCrimson)
                    )
                }
                is SelectedTrackItem.Drawing -> {
                    PropRow(
                        PropItem(Icons.Rounded.Brush, "Brush", { onOpenPanel(EditorPanel.HANDWRITING) }, activePanel == EditorPanel.HANDWRITING, Color(0xFFFF8A65)),
                        PropItem(Icons.Rounded.DeleteOutline, "Delete", onDelete, false, CinemaCrimson)
                    )
                }
                is SelectedTrackItem.Text -> {
                    PropRow(
                        PropItem(Icons.Rounded.TextFields, "Edit", { onOpenPanel(EditorPanel.TEXT_EDIT) }, activePanel == EditorPanel.TEXT_EDIT, KineYellow),
                        PropItem(Icons.Rounded.AutoAwesome, "Key ◆", onAddKeyframe, false, KineYellow)
                    )
                }
                is SelectedTrackItem.Sticker -> {
                    PropRow(
                        PropItem(Icons.Rounded.Tune, "Adjust", { onOpenPanel(EditorPanel.STICKER_EDIT) }, activePanel == EditorPanel.STICKER_EDIT, Color(0xFFCE93D8)),
                        PropItem(Icons.Rounded.EmojiEmotions, "Add", { onOpenPanel(EditorPanel.STICKER_PICK) }, activePanel == EditorPanel.STICKER_PICK, KineYellow)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.Flip, "Flip", onFlipSticker, false, ChromaTeal),
                        PropItem(Icons.Rounded.AutoAwesome, "Key ◆", onAddKeyframe, false, KineYellow)
                    )
                    PropRow(
                        PropItem(Icons.Rounded.ContentCopy, "Copy", onDuplicate, false),
                        PropItem(Icons.Rounded.DeleteOutline, "Delete", onDelete, false, CinemaCrimson)
                    )
                }
                is SelectedTrackItem.Audio -> {
                    PropRow(
                        PropItem(Icons.Rounded.VolumeUp, "Mixer", { onOpenPanel(EditorPanel.VOLUME) }, activePanel == EditorPanel.VOLUME, Color(0xFF66BB6A)),
                        PropItem(Icons.Rounded.DeleteOutline, "Delete", onDelete, false, CinemaCrimson)
                    )
                }
                else -> Unit
            }

            if (selectedItem !is SelectedTrackItem.Audio &&
                selectedItem !is SelectedTrackItem.MainClip &&
                selectedItem !is SelectedTrackItem.Effect &&
                selectedItem !is SelectedTrackItem.Drawing &&
                selectedItem !is SelectedTrackItem.Sticker
            ) {
                Surface(
                    color = CinemaCrimson.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .border(1.dp, CinemaCrimson.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .clickable(onClick = onDelete)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete", tint = CinemaCrimson, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = CinemaCrimson)
                    }
                }
            }
        }
    }
}

private data class PropItem(
    val icon: ImageVector,
    val label: String,
    val onClick: () -> Unit,
    val active: Boolean,
    val accent: Color = Color.White
)

@Composable
private fun PropRow(left: PropItem, right: PropItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        PropTile(left, Modifier.weight(1f))
        PropTile(right, Modifier.weight(1f))
    }
}

@Composable
private fun PropTile(item: PropItem, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(if (item.active) KineYellow.copy(alpha = 0.18f) else StudioCard)
            .border(
                width = 1.dp,
                color = if (item.active) KineYellow else StudioBorder,
                shape = RoundedCornerShape(9.dp)
            )
            .clickable(onClick = item.onClick)
            .padding(2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            item.icon,
            contentDescription = item.label,
            tint = if (item.active) KineYellow else item.accent,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = item.label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Medium),
            color = if (item.active) KineYellow else StudioTextSecondary,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}
