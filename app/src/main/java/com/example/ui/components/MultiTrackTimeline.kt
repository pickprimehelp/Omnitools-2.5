package com.example.ui.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AudioTrack
import com.example.model.EffectLayer
import com.example.model.HandwritingStroke
import com.example.model.OverlayLayer
import com.example.model.SelectedTrackItem
import com.example.model.StickerLayer
import com.example.model.TextLayer
import com.example.model.TransitionType
import com.example.model.VideoClip
import com.example.model.VideoProject
import com.example.model.formatShortDuration
import com.example.model.formatTimecode
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextSecondary
import com.example.ui.theme.TrackAudioEmerald
import com.example.ui.theme.TrackOverlayTeal
import com.example.ui.theme.TrackStickerViolet
import com.example.ui.theme.TrackTextAmber
import com.example.ui.theme.TrackVideoBlue
import com.example.ui.theme.TrackVoiceCoral
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlin.math.ceil
import kotlin.math.roundToInt

/**
 * Authentic KineMaster Multi-Track Timeline featuring:
 * - Signature Golden Yellow (#FFD600) selection box with thick trim grip handles
 * - White Transition "+" boxes between every two main clips
 * - Fixed center Crimson playhead needle with live timecode pill
 * - Color-coded Overlay/Chroma, Text, Sticker, Audio & Voiceover tracks
 */
@Composable
fun MultiTrackTimeline(
    project: VideoProject,
    currentTimeMs: Long,
    isPlaying: Boolean,
    zoom: Float,
    selectedItem: SelectedTrackItem,
    filmstrips: Map<String, List<Bitmap>>,
    onSeek: (Long) -> Unit,
    onSelectItem: (SelectedTrackItem) -> Unit,
    onOpenTransitionForClip: (String) -> Unit,
    onTrimClip: (clipId: String, isStartHandle: Boolean, deltaOutputMs: Long) -> Unit = { _, _, _ -> },
    onTrimLayer: (SelectedTrackItem, isStartHandle: Boolean, deltaMs: Long) -> Unit = { _, _, _ -> },
    onAddMainMedia: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pxPerSecDp = (64f * zoom.coerceIn(0.6f, 2.5f)).dp
    val density = LocalDensity.current
    val pxPerSec = with(density) { pxPerSecDp.toPx() }
    val scrollState = rememberScrollState()

    val totalDurMs = project.totalDurationMs.coerceAtLeast(10_000L)
    val totalSecs = ceil(totalDurMs / 1000.0).toInt().coerceAtLeast(10)
    val timelineContentWidth = pxPerSecDp * totalSecs + 120.dp

    LaunchedEffect(currentTimeMs, isPlaying, pxPerSec) {
        if (isPlaying) {
            val targetPx = ((currentTimeMs / 1000f) * pxPerSec).roundToInt()
            scrollState.scrollTo(targetPx.coerceIn(0, scrollState.maxValue))
        }
    }

    LaunchedEffect(scrollState, isPlaying, pxPerSec) {
        snapshotFlow { scrollState.value to scrollState.isScrollInProgress }
            .distinctUntilChanged()
            .collect { (scrollPx, scrolling) ->
                if (scrolling && !isPlaying && pxPerSec > 0f) {
                    val ms = ((scrollPx / pxPerSec) * 1000f).toLong().coerceIn(0L, project.totalDurationMs)
                    onSeek(ms)
                }
            }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioBgTimeline)
            .border(width = 1.dp, color = StudioDivider)
            .testTag("multitrack_timeline")
    ) {
        val halfViewport = maxWidth / 2f

        Row(
            modifier = Modifier
                .fillMaxSize()
                .horizontalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.width(halfViewport))

            Column(
                modifier = Modifier
                    .width(timelineContentWidth)
                    .fillMaxHeight()
                    .padding(top = 18.dp, bottom = 6.dp)
            ) {
                // Time Ruler
                TimeRulerRow(totalSecs = totalSecs, secWidth = pxPerSecDp)

                Spacer(Modifier.height(4.dp))

                // 1. Main Video Track with KineMaster Transition "+" boxes between clips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    project.mainClips.forEachIndexed { index, clip ->
                        if (index > 0) {
                            val hasTrans = clip.transitionIn != TransitionType.NONE
                            // Iconic KineMaster white transition square between clips
                            Box(
                                modifier = Modifier
                                    .padding(horizontal = 1.dp)
                                    .size(width = 20.dp, height = 24.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(if (hasTrans) KineYellow else Color.White)
                                    .border(1.dp, Color(0xFF18181D), RoundedCornerShape(4.dp))
                                    .clickable { onOpenTransitionForClip(clip.id) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (hasTrans) Icons.Rounded.SwapHoriz else Icons.Rounded.Add,
                                    contentDescription = "Clip transition",
                                    tint = Color.Black,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        val widthDp = (pxPerSecDp * (clip.outputDurationMs / 1000f)).coerceAtLeast(54.dp)
                        val isSelected = selectedItem is SelectedTrackItem.MainClip && selectedItem.id == clip.id
                        MainClipBlock(
                            clip = clip,
                            width = widthDp,
                            pxPerSec = pxPerSec,
                            isSelected = isSelected,
                            frames = filmstrips[clip.id].orEmpty(),
                            onClick = { onSelectItem(SelectedTrackItem.MainClip(clip.id)) },
                            onTrim = { isStart, deltaMs -> onTrimClip(clip.id, isStart, deltaMs) }
                        )
                    }

                    Spacer(Modifier.width(6.dp))
                    // Trailing Add Media "+" tile
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(StudioCard)
                            .border(1.dp, CinemaCrimson.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                            .clickable(onClick = onAddMainMedia)
                            .testTag("timeline_add_media_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Add media", tint = CinemaCrimson, modifier = Modifier.size(24.dp))
                    }
                }

                Spacer(Modifier.height(5.dp))

                // 2. Overlay / Chroma Key Layer Track
                if (project.overlays.isNotEmpty()) {
                    TimelineLayerRow(height = 30.dp) {
                        project.overlays.forEach { layer ->
                            val startX = pxPerSecDp * (layer.startMs / 1000f)
                            val widthDp = (pxPerSecDp * (layer.durationMs / 1000f)).coerceAtLeast(56.dp)
                            val isSelected = selectedItem is SelectedTrackItem.Overlay && selectedItem.id == layer.id
                            OverlayTrackChip(
                                layer = layer,
                                startX = startX,
                                width = widthDp,
                                pxPerSec = pxPerSec,
                                isSelected = isSelected,
                                onClick = { onSelectItem(SelectedTrackItem.Overlay(layer.id)) },
                                onTrim = { isStart, deltaMs -> onTrimLayer(SelectedTrackItem.Overlay(layer.id), isStart, deltaMs) }
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                }

                // 2b. FX Effect Track (Blue-Violet)
                if (project.effects.isNotEmpty()) {
                    TimelineLayerRow(height = 26.dp) {
                        project.effects.forEach { fx ->
                            val startX = pxPerSecDp * (fx.startMs / 1000f)
                            val widthDp = (pxPerSecDp * (fx.durationMs / 1000f)).coerceAtLeast(52.dp)
                            val isSelected = selectedItem is SelectedTrackItem.Effect && selectedItem.id == fx.id
                            EffectTrackChip(
                                effect = fx,
                                startX = startX,
                                width = widthDp,
                                isSelected = isSelected,
                                onClick = { onSelectItem(SelectedTrackItem.Effect(fx.id)) }
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                }

                // 2c. Handwriting Draw Track (Coral-Orange)
                if (project.handwriting.isNotEmpty()) {
                    TimelineLayerRow(height = 24.dp) {
                        project.handwriting.forEach { st ->
                            val startX = pxPerSecDp * (st.startMs / 1000f)
                            val widthDp = (pxPerSecDp * (st.durationMs / 1000f)).coerceAtLeast(48.dp)
                            val isSelected = selectedItem is SelectedTrackItem.Drawing && selectedItem.id == st.id
                            DrawingTrackChip(
                                stroke = st,
                                startX = startX,
                                width = widthDp,
                                isSelected = isSelected,
                                onClick = { onSelectItem(SelectedTrackItem.Drawing(st.id)) }
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                }

                // 3. Text Track (KineMaster signature Yellow!)
                if (project.textLayers.isNotEmpty()) {
                    TimelineLayerRow(height = 28.dp) {
                        project.textLayers.forEach { layer ->
                            val startX = pxPerSecDp * (layer.startMs / 1000f)
                            val widthDp = (pxPerSecDp * (layer.durationMs / 1000f)).coerceAtLeast(54.dp)
                            val isSelected = selectedItem is SelectedTrackItem.Text && selectedItem.id == layer.id
                            TextTrackChip(
                                layer = layer,
                                startX = startX,
                                width = widthDp,
                                pxPerSec = pxPerSec,
                                isSelected = isSelected,
                                onClick = { onSelectItem(SelectedTrackItem.Text(layer.id)) },
                                onTrim = { isStart, deltaMs -> onTrimLayer(SelectedTrackItem.Text(layer.id), isStart, deltaMs) }
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                }

                // 4. Sticker Track
                if (project.stickers.isNotEmpty()) {
                    TimelineLayerRow(height = 26.dp) {
                        project.stickers.forEach { layer ->
                            val startX = pxPerSecDp * (layer.startMs / 1000f)
                            val widthDp = (pxPerSecDp * (layer.durationMs / 1000f)).coerceAtLeast(48.dp)
                            val isSelected = selectedItem is SelectedTrackItem.Sticker && selectedItem.id == layer.id
                            StickerTrackChip(
                                layer = layer,
                                startX = startX,
                                width = widthDp,
                                pxPerSec = pxPerSec,
                                isSelected = isSelected,
                                onClick = { onSelectItem(SelectedTrackItem.Sticker(layer.id)) },
                                onTrim = { isStart, deltaMs -> onTrimLayer(SelectedTrackItem.Sticker(layer.id), isStart, deltaMs) }
                            )
                        }
                    }
                    Spacer(Modifier.height(3.dp))
                }

                // 5. Audio / Voiceover Track
                if (project.audioTracks.isNotEmpty()) {
                    TimelineLayerRow(height = 28.dp) {
                        project.audioTracks.forEach { track ->
                            val startX = pxPerSecDp * (track.startMs / 1000f)
                            val widthDp = (pxPerSecDp * (track.durationMs / 1000f)).coerceAtLeast(56.dp)
                            val isSelected = selectedItem is SelectedTrackItem.Audio && selectedItem.id == track.id
                            AudioTrackChip(
                                track = track,
                                startX = startX,
                                width = widthDp,
                                pxPerSec = pxPerSec,
                                isSelected = isSelected,
                                onClick = { onSelectItem(SelectedTrackItem.Audio(track.id)) },
                                onTrim = { isStart, deltaMs -> onTrimLayer(SelectedTrackItem.Audio(track.id), isStart, deltaMs) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(halfViewport))
        }

        // Fixed Center KineMaster Crimson Playhead Needle + Live Timecode Pill
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                color = CinemaCrimson,
                shape = RoundedCornerShape(bottomStart = 6.dp, bottomEnd = 6.dp)
            ) {
                Text(
                    text = formatTimecode(currentTimeMs),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(2.dp)
                    .background(CinemaCrimson)
            )
        }
    }
}

private val StudioBgTimeline = Color(0xFF141418)

@Composable
private fun TimeRulerRow(totalSecs: Int, secWidth: Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(18.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        for (sec in 0..totalSecs) {
            Box(modifier = Modifier.width(secWidth).fillMaxHeight()) {
                if (sec % 2 == 0) {
                    Text(
                        text = formatShortDuration(sec * 1000L),
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                        color = StudioTextSecondary,
                        modifier = Modifier.align(Alignment.TopStart)
                    )
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .width(1.dp)
                        .height(if (sec % 2 == 0) 7.dp else 4.dp)
                        .background(if (sec % 2 == 0) StudioBorder else StudioDivider)
                )
            }
        }
    }
}

@Composable
private fun MainClipBlock(
    clip: VideoClip,
    width: Dp,
    pxPerSec: Float,
    isSelected: Boolean,
    frames: List<Bitmap>,
    onClick: () -> Unit,
    onTrim: (isStartHandle: Boolean, deltaOutputMs: Long) -> Unit
) {
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(TrackVideoBlue.copy(alpha = 0.4f))
            .border(
                width = if (isSelected) 3.dp else 1.dp,
                color = if (isSelected) KineYellow else Color(0xFF3E3E48),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
    ) {
        if (frames.isNotEmpty()) {
            Row(modifier = Modifier.fillMaxSize()) {
                val count = ((width / 46.dp).toInt().coerceAtLeast(1)).coerceAtMost(14)
                for (i in 0 until count) {
                    val bmp = frames[i % frames.size]
                    if (!bmp.isRecycled) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = clip.label,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.weight(1f).fillMaxHeight()
                        )
                    }
                }
            }
        }
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.18f)))

        // KineMaster interactive draggable Golden Yellow Left & Right Trim Grip Handles!
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(16.dp)
                    .background(KineYellow)
                    .pointerInput(clip.id, pxPerSec) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            if (pxPerSec > 0f) {
                                val deltaMs = ((dragAmount / pxPerSec) * 1000f).toLong()
                                if (deltaMs != 0L) onTrim(true, deltaMs)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.width(2.5.dp).height(18.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)))
            }
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .fillMaxHeight()
                    .width(16.dp)
                    .background(KineYellow)
                    .pointerInput(clip.id, pxPerSec) {
                        detectHorizontalDragGestures { change, dragAmount ->
                            change.consume()
                            if (pxPerSec > 0f) {
                                val deltaMs = ((dragAmount / pxPerSec) * 1000f).toLong()
                                if (deltaMs != 0L) onTrim(false, deltaMs)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Box(modifier = Modifier.width(2.5.dp).height(18.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.65f)))
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = if (isSelected) 12.dp else 5.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = clip.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                if (clip.chromaKey.enabled) {
                    Text(
                        "CK",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFF4ADE80)
                    )
                }
                if (clip.isReversed) {
                    Text(
                        "REV",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, fontWeight = FontWeight.ExtraBold),
                        color = Color(0xFFFF8A65)
                    )
                }
                if (clip.isMuted) {
                    Icon(Icons.Rounded.VolumeOff, contentDescription = "Muted", tint = Color(0xFFFF8A80), modifier = Modifier.size(11.dp))
                } else if (clip.speed != 1f) {
                    Text("${clip.speed}x", style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.Bold), color = KineYellow)
                }
            }
        }
    }
}

@Composable
private fun TimelineLayerRow(height: Dp, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .background(StudioSurface.copy(alpha = 0.7f))
    ) {
        content()
    }
}

@Composable
private fun OverlayTrackChip(
    layer: OverlayLayer,
    startX: Dp,
    width: Dp,
    pxPerSec: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    onTrim: (isStartHandle: Boolean, deltaMs: Long) -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = startX)
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(if (layer.chromaKey.enabled) Color(0xFF0B6E4F) else TrackOverlayTeal.copy(alpha = 0.7f))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) KineYellow else Color(0xFF26C6DA),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isSelected) 14.dp else 6.dp)
        ) {
            Icon(
                imageVector = if (layer.chromaKey.enabled) Icons.Rounded.AutoAwesome else Icons.Rounded.Layers,
                contentDescription = null,
                tint = if (layer.chromaKey.enabled) Color(0xFF69F0AE) else Color.White,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = if (layer.chromaKey.enabled) "CHROMA • ${layer.label}" else layer.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (layer.keyframes.isNotEmpty()) {
                Spacer(Modifier.width(3.dp))
                Text("◆${layer.keyframes.size}", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = KineYellow)
            }
        }
        if (isSelected) {
            LayerTrimHandles(key = layer.id, pxPerSec = pxPerSec, onTrim = onTrim)
        }
    }
}

@Composable
private fun TextTrackChip(
    layer: TextLayer,
    startX: Dp,
    width: Dp,
    pxPerSec: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    onTrim: (isStartHandle: Boolean, deltaMs: Long) -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = startX)
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(TrackTextAmber.copy(alpha = 0.88f))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) Color.White else Color(0xFFFBC02D),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isSelected) 14.dp else 6.dp)
        ) {
            Icon(Icons.Rounded.TextFields, contentDescription = null, tint = Color.Black, modifier = Modifier.size(13.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = layer.text,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (layer.keyframes.isNotEmpty()) {
                Spacer(Modifier.width(3.dp))
                Text("◆${layer.keyframes.size}", fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = CinemaCrimson)
            }
        }
        if (isSelected) {
            LayerTrimHandles(key = layer.id, pxPerSec = pxPerSec, onTrim = onTrim)
        }
    }
}

@Composable
private fun StickerTrackChip(
    layer: StickerLayer,
    startX: Dp,
    width: Dp,
    pxPerSec: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    onTrim: (isStartHandle: Boolean, deltaMs: Long) -> Unit
) {
    Box(
        modifier = Modifier
            .offset(x = startX)
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(TrackStickerViolet.copy(alpha = 0.8f))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) KineYellow else Color(0xFFCE93D8),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = if (isSelected) 14.dp else 6.dp)
        ) {
            Icon(Icons.Rounded.EmojiEmotions, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(4.dp))
            Text(layer.emoji, fontSize = 11.sp)
            if (layer.keyframes.isNotEmpty()) {
                Spacer(Modifier.width(4.dp))
                Text(
                    text = "◆${layer.keyframes.size}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp, fontWeight = FontWeight.ExtraBold),
                    color = KineYellow
                )
            }
        }
        if (isSelected) {
            LayerTrimHandles(key = layer.id, pxPerSec = pxPerSec, onTrim = onTrim)
        }
    }
}

@Composable
private fun AudioTrackChip(
    track: AudioTrack,
    startX: Dp,
    width: Dp,
    pxPerSec: Float,
    isSelected: Boolean,
    onClick: () -> Unit,
    onTrim: (isStartHandle: Boolean, deltaMs: Long) -> Unit
) {
    val baseColor = if (track.isVoiceover) TrackVoiceCoral else TrackAudioEmerald
    Box(
        modifier = Modifier
            .offset(x = startX)
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(baseColor.copy(alpha = 0.45f))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) KineYellow else baseColor,
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 2.dp, vertical = 4.dp)) {
            val bars = (size.width / 6f).toInt().coerceIn(4, 100)
            val step = size.width / bars
            for (i in 0 until bars) {
                val hRatio = 0.2f + ((i * 37 + track.label.length * 13) % 75) / 100f
                val bh = size.height * hRatio
                val x = i * step + step * 0.5f
                drawLine(
                    color = baseColor.copy(alpha = 0.85f),
                    start = Offset(x, (size.height - bh) / 2f),
                    end = Offset(x, (size.height + bh) / 2f),
                    strokeWidth = 2f
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(horizontal = if (isSelected) 14.dp else 6.dp)
        ) {
            Icon(
                imageVector = if (track.isVoiceover) Icons.Rounded.Mic else Icons.Rounded.MusicNote,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = track.label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (isSelected) {
            LayerTrimHandles(key = track.id, pxPerSec = pxPerSec, onTrim = onTrim)
        }
    }
}

@Composable
private fun androidx.compose.foundation.layout.BoxScope.LayerTrimHandles(
    key: String,
    pxPerSec: Float,
    onTrim: (isStartHandle: Boolean, deltaMs: Long) -> Unit
) {
    Box(
        modifier = Modifier
            .align(Alignment.CenterStart)
            .fillMaxHeight()
            .width(12.dp)
            .background(KineYellow)
            .pointerInput(key, pxPerSec) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    if (pxPerSec > 0f) {
                        val deltaMs = ((dragAmount / pxPerSec) * 1000f).toLong()
                        if (deltaMs != 0L) onTrim(true, deltaMs)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.width(2.dp).height(12.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.7f)))
    }
    Box(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .fillMaxHeight()
            .width(12.dp)
            .background(KineYellow)
            .pointerInput(key, pxPerSec) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    if (pxPerSec > 0f) {
                        val deltaMs = ((dragAmount / pxPerSec) * 1000f).toLong()
                        if (deltaMs != 0L) onTrim(false, deltaMs)
                    }
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Box(modifier = Modifier.width(2.dp).height(12.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.7f)))
    }
}

@Composable
private fun EffectTrackChip(
    effect: EffectLayer,
    startX: Dp,
    width: Dp,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .offset(x = startX)
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFF5E35B1).copy(alpha = 0.85f))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) KineYellow else Color(0xFFB388FF),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp)
    ) {
        Icon(Icons.Rounded.BlurOn, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = "FX • ${effect.type.label}",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DrawingTrackChip(
    stroke: HandwritingStroke,
    startX: Dp,
    width: Dp,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .offset(x = startX)
            .width(width)
            .fillMaxHeight()
            .clip(RoundedCornerShape(4.dp))
            .background(Color(0xFFE65100).copy(alpha = 0.82f))
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) KineYellow else Color(0xFFFFAB91),
                shape = RoundedCornerShape(4.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp)
    ) {
        Icon(Icons.Rounded.Brush, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(4.dp))
        Text(
            text = "Draw",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

