package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ChromaKeyProcessor
import com.example.engine.RoyaltyFreeMusicLibrary
import com.example.engine.RoyaltyFreeTrack
import com.example.model.AudioTrack
import com.example.model.ChromaKeySettings
import com.example.model.EffectLayer
import com.example.model.EffectType
import com.example.model.OverlayBlendMode
import com.example.model.OverlayLayer
import com.example.model.StickerLayer
import com.example.model.TextAnimation
import com.example.model.TextFontStyle
import com.example.model.TextLayer
import com.example.model.TransitionType
import com.example.model.VideoClip
import com.example.model.VideoFilterPreset
import com.example.model.formatShortDuration
import com.example.model.formatTimecode
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

@Composable
private fun PanelHeader(title: String, accent: Color = ChromaTeal, onClose: () -> Unit, trailing: (@Composable () -> Unit)? = null) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(width = 4.dp, height = 16.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = StudioTextPrimary)
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            trailing?.invoke()
            IconButton(onClick = onClose, modifier = Modifier.testTag("panel_close_button")) {
                Icon(Icons.Rounded.Close, contentDescription = "Close panel", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
            }
        }
    }
}

@Composable
private fun LabeledSlider(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accent: Color = ChromaTeal
) {
    val safeStart = range.start.takeIf { it.isFinite() } ?: 0f
    val safeEnd = range.endInclusive.takeIf { it.isFinite() && it > safeStart } ?: (safeStart + 1f)
    val safeRange = safeStart..safeEnd
    val safeValue = value.takeIf { it.isFinite() }?.coerceIn(safeStart, safeEnd) ?: safeStart
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Text(valueText, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent)
        }
        Slider(
            value = safeValue,
            onValueChange = { next ->
                if (next.isFinite()) onValueChange(next.coerceIn(safeStart, safeEnd))
            },
            valueRange = safeRange,
            colors = SliderDefaults.colors(
                thumbColor = accent,
                activeTrackColor = accent,
                inactiveTrackColor = StudioBorder
            )
        )
    }
}

@Composable
fun ChromaKeyPanel(
    mainClip: VideoClip?,
    overlay: OverlayLayer?,
    targetMainClip: Boolean,
    onSelectTargetMain: (Boolean) -> Unit,
    onAddOverlayMedia: () -> Unit,
    onPickBgImage: () -> Unit,
    onClearBgImage: () -> Unit,
    onUpdateMainChroma: (ChromaKeySettings) -> Unit,
    onUpdateMainBgColor: (Int) -> Unit,
    onUpdateOverlayChroma: (ChromaKeySettings) -> Unit,
    onClose: () -> Unit
) {
    val activeCk: ChromaKeySettings? = if (targetMainClip) mainClip?.chromaKey else overlay?.chromaKey
    val updateActive: (ChromaKeySettings) -> Unit = { next ->
        if (targetMainClip) onUpdateMainChroma(next) else onUpdateOverlayChroma(next)
    }

    val bgPresets = listOf(
        0xFF0A0C10.toInt() to "Dark",
        0xFF000000.toInt() to "Black",
        0xFFFFFFFF.toInt() to "White",
        0xFF0047AB.toInt() to "Studio",
        0xFF0EA5E9.toInt() to "Sky",
        0xFF7C3AED.toInt() to "Purple",
        0xFFDC2626.toInt() to "Red",
        0xFFF59E0B.toInt() to "Gold"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("chroma_key_panel")
    ) {
        PanelHeader(
            title = "Chroma Key (Green Screen)",
            accent = Color(0xFF4ADE80),
            onClose = onClose,
            trailing = {
                if (activeCk != null) {
                    IconButton(onClick = { updateActive(ChromaKeySettings(enabled = activeCk.enabled)) }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset chroma key", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        )

        // Target Switcher: Main Video vs Overlay Layer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = targetMainClip,
                onClick = { onSelectTargetMain(true) },
                label = { Text("Main Video", maxLines = 1, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF16A34A).copy(alpha = 0.35f),
                    selectedLabelColor = Color(0xFF86EFAC)
                ),
                modifier = Modifier.weight(1f).testTag("chroma_target_main")
            )
            FilterChip(
                selected = !targetMainClip,
                onClick = { onSelectTargetMain(false) },
                label = { Text("Overlay Layer", maxLines = 1, fontWeight = FontWeight.Bold) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = ChromaTeal.copy(alpha = 0.32f),
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.weight(1f).testTag("chroma_target_overlay")
            )
        }
        Spacer(Modifier.height(6.dp))

        if (activeCk == null) {
            Text(
                if (targetMainClip) "Add a green-screen video to the main timeline first."
                else "Import a green-screen overlay video or photo to place over your main video.",
                style = MaterialTheme.typography.bodySmall,
                color = StudioTextSecondary
            )
            if (!targetMainClip) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onAddOverlayMedia,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                    modifier = Modifier.fillMaxWidth().testTag("chroma_import_overlay_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Import Green Screen Overlay", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(8.dp))
            return@Column
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioCard)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    if (targetMainClip) "Remove Green Screen (Main)" else "Enable Chroma Key (Overlay)",
                    style = MaterialTheme.typography.titleSmall,
                    color = Color.White
                )
                Text("Remove green/blue background cleanly", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
            }
            Switch(
                checked = activeCk.enabled,
                onCheckedChange = { updateActive(activeCk.copy(enabled = it)) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Color(0xFF16A34A)
                ),
                modifier = Modifier.testTag("chroma_enable_switch")
            )
        }

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioCard)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Show Mask", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text("White = visible subject, Black = removed", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
            }
            Switch(
                checked = activeCk.showMask,
                enabled = activeCk.enabled,
                onCheckedChange = { updateActive(activeCk.copy(showMask = it)) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = Color.White
                ),
                modifier = Modifier.testTag("chroma_show_mask_switch")
            )
        }

        // Background Changer (shown for Main Video green-screen replacement!)
        if (targetMainClip && mainClip != null) {
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Replace Green Background", style = MaterialTheme.typography.labelMedium, color = Color(0xFF86EFAC), fontWeight = FontWeight.Bold)
                if (!mainClip.chromaBgImageUri.isNullOrBlank()) {
                    Text(
                        "Clear Photo",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = CinemaCrimson,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable(onClick = onClearBgImage)
                            .padding(horizontal = 4.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPickBgImage,
                    modifier = Modifier.height(48.dp).testTag("chroma_pick_bg_photo_button")
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("BG Photo", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                bgPresets.forEach { (colorInt, name) ->
                    val selected = mainClip.chromaBgImageUri.isNullOrBlank() && mainClip.chromaBgColorHex == colorInt
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(colorInt))
                                .border(if (selected) 2.5.dp else 1.dp, if (selected) Color(0xFFFFD600) else StudioBorder, RoundedCornerShape(8.dp))
                                .clickable { onUpdateMainBgColor(colorInt) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(
                                    Icons.Rounded.Check,
                                    contentDescription = name,
                                    tint = if (colorInt == 0xFFFFFFFF.toInt() || colorInt == 0xFFF59E0B.toInt()) Color.Black else Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        Text(name, style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp), color = StudioTextSecondary)
                    }
                }
            }
        }

        Spacer(Modifier.height(8.dp))
        Text("Key Color", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChromaKeyProcessor.PRESET_COLORS.forEach { (colorInt, name) ->
                val selected = activeCk.keyColorHex == colorInt
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(colorInt))
                            .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else StudioBorder, CircleShape)
                            .clickable { updateActive(activeCk.copy(keyColorHex = colorInt, enabled = true)) },
                        contentAlignment = Alignment.Center
                    ) {
                        if (selected) {
                            Icon(
                                Icons.Rounded.Check,
                                contentDescription = name,
                                tint = if (colorInt == 0xFFFFFFFF.toInt()) Color.Black else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Text(name, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp), color = StudioTextSecondary)
                }
            }
        }

        Spacer(Modifier.height(6.dp))
        LabeledSlider(
            label = "Similarity / Threshold",
            valueText = "${(activeCk.similarity * 100).toInt()}%",
            value = activeCk.similarity,
            range = 0.05f..0.90f,
            accent = Color(0xFF4ADE80),
            onValueChange = { updateActive(activeCk.copy(similarity = it)) }
        )
        LabeledSlider(
            label = "Edge Smoothness",
            valueText = "${(activeCk.smoothness * 100).toInt()}%",
            value = activeCk.smoothness,
            range = 0.02f..0.50f,
            accent = ChromaTeal,
            onValueChange = { updateActive(activeCk.copy(smoothness = it)) }
        )
        LabeledSlider(
            label = "Spill Suppression",
            valueText = "${(activeCk.spillSuppression * 100).toInt()}%",
            value = activeCk.spillSuppression,
            range = 0f..1f,
            accent = Color(0xFF38BDF8),
            onValueChange = { updateActive(activeCk.copy(spillSuppression = it)) }
        )

        if (targetMainClip) {
            Spacer(Modifier.height(6.dp))
            OutlinedButton(
                onClick = onAddOverlayMedia,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Or Import Green Screen Overlay", fontSize = 11.sp, color = Color(0xFF86EFAC), fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun FilterAndAdjustPanel(
    clip: VideoClip?,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader(
            title = "Color Filters & Adjust",
            accent = CinemaCrimson,
            onClose = onClose,
            trailing = {
                if (clip != null) {
                    IconButton(onClick = {
                        onUpdateClip { it.copy(filter = VideoFilterPreset.NONE, brightness = 0f, contrast = 1f, saturation = 1f) }
                    }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset filter", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        )
        if (clip == null) {
            Text("Select a video or photo clip first.", style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
            return@Column
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            VideoFilterPreset.entries.forEach { preset ->
                FilterChip(
                    selected = clip.filter == preset,
                    onClick = { onUpdateClip { it.copy(filter = preset) } },
                    label = { Text(preset.label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = CinemaCrimson.copy(alpha = 0.25f),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LabeledSlider("Brightness", "${(clip.brightness * 100).toInt()}", clip.brightness, -0.45f..0.45f, { v -> onUpdateClip { it.copy(brightness = v) } })
        LabeledSlider("Contrast", "${(clip.contrast * 100).toInt()}%", clip.contrast, 0.5f..1.7f, { v -> onUpdateClip { it.copy(contrast = v) } })
        LabeledSlider("Saturation", "${(clip.saturation * 100).toInt()}%", clip.saturation, 0f..2f, { v -> onUpdateClip { it.copy(saturation = v) } })
    }
}

@Composable
fun SpeedPanel(
    clip: VideoClip?,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader("Playback Speed", accent = ChromaTeal, onClose = onClose)
        if (clip == null) {
            Text("Select a clip to adjust speed.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(0.25f, 0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f, 3f, 4f).forEach { spd ->
                FilterChip(
                    selected = kotlin.math.abs(clip.speed - spd) < 0.05f,
                    onClick = { onUpdateClip { it.copy(speed = spd) } },
                    label = { Text("${spd}x") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChromaTeal.copy(alpha = 0.28f))
                )
            }
        }
        LabeledSlider(
            label = "Fine Speed",
            valueText = String.format("%.2fx", clip.speed),
            value = clip.speed,
            range = 0.25f..4f,
            onValueChange = { s -> onUpdateClip { it.copy(speed = (s * 20).toInt() / 20f) } }
        )
    }
}

@Composable
fun TrimPanel(
    clip: VideoClip?,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onTrimLeft: () -> Unit = {},
    onTrimRight: () -> Unit = {},
    onSplit: () -> Unit = {},
    onFreezeFrame: () -> Unit = {},
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("trim_scissors_panel")
    ) {
        PanelHeader("Trim / Split (Scissors)", accent = Color(0xFFFFD600), onClose = onClose)
        if (clip == null) {
            Text("Select a main clip first.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        // Iconic KineMaster 4-button scissors actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(onClick = onTrimLeft, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Trim L", maxLines = 1, fontSize = 11.sp, color = Color(0xFFFFD600), fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onTrimRight, modifier = Modifier.weight(1f).height(48.dp)) {
                Text("Trim R", maxLines = 1, fontSize = 11.sp, color = Color(0xFFFFD600), fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onSplit, modifier = Modifier.weight(1f).height(48.dp)) {
                Icon(Icons.Rounded.ContentCut, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                Spacer(Modifier.width(3.dp))
                Text("Split", maxLines = 1, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onFreezeFrame, modifier = Modifier.weight(1f).height(48.dp)) {
                Icon(Icons.Rounded.PauseCircleOutline, contentDescription = null, modifier = Modifier.size(14.dp), tint = ChromaTeal)
                Spacer(Modifier.width(2.dp))
                Text("Freeze", maxLines = 1, fontSize = 11.sp, color = ChromaTeal, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.height(6.dp))
        val maxDur = clip.originalDurationMs.coerceAtLeast(1000L).toFloat()
        LabeledSlider(
            label = "Start Trim",
            valueText = formatTimecode(clip.trimStartMs),
            value = clip.trimStartMs.toFloat().coerceIn(0f, maxDur),
            range = 0f..(clip.trimEndMs - 400L).coerceAtLeast(0L).toFloat(),
            accent = CinemaCrimson,
            onValueChange = { v -> onUpdateClip { it.copy(trimStartMs = v.toLong()) } }
        )
        LabeledSlider(
            label = "End Trim",
            valueText = formatTimecode(clip.trimEndMs),
            value = clip.trimEndMs.toFloat().coerceIn(400f, maxDur),
            range = (clip.trimStartMs + 400L).coerceAtMost(maxDur.toLong()).toFloat()..maxDur,
            accent = ChromaTeal,
            onValueChange = { v -> onUpdateClip { it.copy(trimEndMs = v.toLong()) } }
        )
        Text(
            "Output duration: ${formatTimecode(clip.outputDurationMs)}",
            style = MaterialTheme.typography.labelMedium,
            color = StudioTextSecondary
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun TransformPanel(
    clip: VideoClip?,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader("Rotate, Flip & Zoom", accent = ChromaTeal, onClose = onClose)
        if (clip == null) {
            Text("Select a clip first.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onUpdateClip { it.copy(rotationDeg = (it.rotationDeg + 90) % 360) } },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.RotateRight, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("${clip.rotationDeg}°")
            }
            OutlinedButton(
                onClick = { onUpdateClip { it.copy(flipH = !it.flipH) } },
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Flip H")
            }
            OutlinedButton(
                onClick = { onUpdateClip { it.copy(fitModeFill = !it.fitModeFill) } },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(if (clip.fitModeFill) "Fill" else "Fit", maxLines = 1, fontSize = 11.sp)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onUpdateClip { it.copy(flipV = !it.flipV) } },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text(if (clip.flipV) "Flip V ON" else "Flip V", maxLines = 1, fontSize = 11.sp, color = if (clip.flipV) KineYellow else Color.White)
            }
            OutlinedButton(
                onClick = { onUpdateClip { it.copy(blurBackground = !it.blurBackground, fitModeFill = false) } },
                modifier = Modifier.weight(1.3f).height(48.dp).testTag("transform_blur_bg_button")
            ) {
                Text(
                    text = if (clip.blurBackground) "Blur BG: ON" else "Blur BG: OFF",
                    maxLines = 1,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (clip.blurBackground) ChromaTeal else Color.White
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        LabeledSlider("Zoom / Scale", "${(clip.scale * 100).toInt()}%", clip.scale, 1f..2.6f, { z -> onUpdateClip { it.copy(scale = z) } })
    }
}

@Composable
fun TransitionPanel(
    clip: VideoClip?,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader("Clip Transition", accent = Color(0xFFA78BFA), onClose = onClose)
        if (clip == null) {
            Text("Select a clip first.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            TransitionType.entries.forEach { tr ->
                FilterChip(
                    selected = clip.transitionIn == tr,
                    onClick = { onUpdateClip { it.copy(transitionIn = tr) } },
                    label = { Text(tr.label) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF7C3AED).copy(alpha = 0.35f))
                )
            }
        }
        LabeledSlider(
            label = "Transition Duration",
            valueText = String.format("%.1fs", clip.transitionDurationMs / 1000f),
            value = clip.transitionDurationMs.toFloat(),
            range = 200f..1500f,
            accent = Color(0xFFA78BFA),
            onValueChange = { ms -> onUpdateClip { it.copy(transitionDurationMs = ms.toLong()) } }
        )
    }
}

@Composable
fun VolumePanel(
    clip: VideoClip?,
    audio: AudioTrack?,
    overlay: OverlayLayer?,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onUpdateAudio: ((AudioTrack) -> AudioTrack) -> Unit,
    onUpdateOverlay: ((OverlayLayer) -> OverlayLayer) -> Unit,
    onClose: () -> Unit
) {
    val label = audio?.label ?: overlay?.label ?: clip?.label ?: "Audio"
    val volume = audio?.volume ?: overlay?.volume ?: clip?.volume ?: 1f
    val muted = audio?.isMuted ?: overlay?.isMuted ?: clip?.isMuted ?: false

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("volume_panel")
    ) {
        PanelHeader("Audio Mixer • $label", accent = Color(0xFF34D399), onClose = onClose)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (muted) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                    contentDescription = null,
                    tint = if (muted) CinemaCrimson else Color(0xFF34D399)
                )
                Spacer(Modifier.width(8.dp))
                Text(if (muted) "Muted" else "Active Audio", color = Color.White, style = MaterialTheme.typography.bodyMedium)
            }
            Switch(
                checked = !muted,
                onCheckedChange = { active ->
                    when {
                        audio != null -> onUpdateAudio { it.copy(isMuted = !active) }
                        overlay != null -> onUpdateOverlay { it.copy(isMuted = !active) }
                        clip != null -> onUpdateClip { it.copy(isMuted = !active) }
                    }
                }
            )
        }
        LabeledSlider(
            label = "Volume",
            valueText = "${(volume * 100).toInt()}%",
            value = volume,
            range = 0f..1.5f,
            accent = Color(0xFF34D399),
            onValueChange = { v ->
                when {
                    audio != null -> onUpdateAudio { it.copy(volume = v) }
                    overlay != null -> onUpdateOverlay { it.copy(volume = v) }
                    clip != null -> onUpdateClip { it.copy(volume = v) }
                }
            }
        )
        if (audio != null) {
            val maxDur = audio.sourceDurationMs.coerceAtLeast(1000L).toFloat()
            val curDur = audio.durationMs.toFloat().coerceIn(500f, maxDur)
            LabeledSlider(
                label = "Duration / Trim End",
                valueText = String.format("%.1fs", curDur / 1000f),
                value = curDur,
                range = 500f..maxDur.coerceAtLeast(600f),
                accent = KineYellow,
                onValueChange = { d -> onUpdateAudio { it.copy(endMs = it.startMs + d.toLong()) } }
            )
            LabeledSlider(
                label = "Fade In",
                valueText = String.format("%.1fs", audio.fadeInMs / 1000f),
                value = audio.fadeInMs.toFloat().coerceIn(0f, 3000f),
                range = 0f..3000f,
                accent = ChromaTeal,
                onValueChange = { f -> onUpdateAudio { it.copy(fadeInMs = f.toLong()) } }
            )
            LabeledSlider(
                label = "Fade Out",
                valueText = String.format("%.1fs", audio.fadeOutMs / 1000f),
                value = audio.fadeOutMs.toFloat().coerceIn(0f, 3000f),
                range = 0f..3000f,
                accent = ChromaTeal,
                onValueChange = { f -> onUpdateAudio { it.copy(fadeOutMs = f.toLong()) } }
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun OverlayPropsPanel(
    overlay: OverlayLayer?,
    onOpenChromaKey: () -> Unit,
    onUpdateOverlay: ((OverlayLayer) -> OverlayLayer) -> Unit,
    onClose: () -> Unit,
    onOpenBlendMode: () -> Unit = {},
    onAddKeyframe: () -> Unit = {},
    onClearKeyframes: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("overlay_props_panel")
    ) {
        PanelHeader(
            title = "Adjust Overlay",
            accent = ChromaTeal,
            onClose = onClose,
            trailing = {
                if (overlay != null) {
                    IconButton(onClick = {
                        onUpdateOverlay { it.copy(x = 0.5f, y = 0.5f, scale = 0.55f, rotationDeg = 0f, opacity = 1f, flipH = false) }
                    }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset overlay", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        )
        if (overlay == null) {
            Text("Select an overlay layer.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onOpenChromaKey,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                modifier = Modifier.weight(1.2f).height(48.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (overlay.chromaKey.enabled) "Chroma ON" else "Chroma", maxLines = 1, fontSize = 11.sp)
            }
            OutlinedButton(
                onClick = onOpenBlendMode,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(15.dp), tint = ChromaTeal)
                Spacer(Modifier.width(3.dp))
                Text("Blend", maxLines = 1, fontSize = 11.sp, color = Color.White)
            }
            OutlinedButton(
                onClick = { onUpdateOverlay { it.copy(flipH = !it.flipH) } },
                modifier = Modifier.weight(0.85f).height(48.dp)
            ) {
                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(15.dp), tint = Color.White)
                Spacer(Modifier.width(3.dp))
                Text("Flip", maxLines = 1, fontSize = 11.sp, color = Color.White)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = onAddKeyframe,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Key ◆+", maxLines = 1, fontSize = 11.sp, color = KineYellow, fontWeight = FontWeight.Bold)
            }
            if (overlay.keyframes.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearKeyframes,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Clear ◆", maxLines = 1, fontSize = 11.sp, color = CinemaCrimson)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        LabeledSlider("Opacity", "${(overlay.opacity.coerceIn(0f, 1f) * 100).toInt()}%", overlay.opacity.coerceIn(0.1f, 1f), 0.1f..1f, { o -> onUpdateOverlay { it.copy(opacity = o) } })
        LabeledSlider("Scale", "${(overlay.scale.coerceIn(0.1f, 2f) * 100).toInt()}%", overlay.scale.coerceIn(0.2f, 1.8f), 0.2f..1.8f, { s -> onUpdateOverlay { it.copy(scale = s) } })
        LabeledSlider("Rotation", "${overlay.rotationDeg.takeIf { it.isFinite() }?.toInt() ?: 0}°", overlay.rotationDeg.coerceIn(-180f, 180f), -180f..180f, { r -> onUpdateOverlay { it.copy(rotationDeg = r) } }, accent = KineYellow)
        LabeledSlider("Position X", "${(overlay.x.coerceIn(0f, 1f) * 100).toInt()}%", overlay.x.coerceIn(0.05f, 0.95f), 0.05f..0.95f, { x -> onUpdateOverlay { it.copy(x = x) } }, accent = ChromaTeal)
        LabeledSlider("Position Y", "${(overlay.y.coerceIn(0f, 1f) * 100).toInt()}%", overlay.y.coerceIn(0.05f, 0.95f), 0.05f..0.95f, { y -> onUpdateOverlay { it.copy(y = y) } }, accent = ChromaTeal)
        LabeledSlider(
            label = "Duration",
            valueText = String.format(java.util.Locale.US, "%.1fs", overlay.durationMs.coerceAtLeast(0L) / 1000f),
            value = overlay.durationMs.toFloat().coerceIn(500f, 15000f),
            range = 500f..15000f,
            accent = ChromaTeal,
            onValueChange = { d -> onUpdateOverlay { it.copy(endMs = it.startMs + d.toLong().coerceAtLeast(500L)) } }
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun TextEditorPanel(
    layer: TextLayer?,
    onUpdateText: ((TextLayer) -> TextLayer) -> Unit,
    onClose: () -> Unit,
    onAddKeyframe: () -> Unit = {},
    onClearKeyframes: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("text_editor_panel")
    ) {
        PanelHeader(
            title = "Title & Text Style",
            accent = Color(0xFFF59E0B),
            onClose = onClose,
            trailing = {
                if (layer != null) {
                    IconButton(onClick = {
                        onUpdateText { it.copy(x = 0.5f, y = 0.78f, scale = 1f, rotationDeg = 0f) }
                    }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Center text", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        )
        if (layer == null) {
            Text("Select a text layer on the timeline.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        OutlinedTextField(
            value = layer.text,
            onValueChange = { txt -> onUpdateText { it.copy(text = txt) } },
            label = { Text("Text") },
            singleLine = false,
            maxLines = 2,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFF59E0B),
                unfocusedBorderColor = StudioBorder,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = { onUpdateText { it.copy(x = 0.5f, y = 0.5f) } },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Center", maxLines = 1, fontSize = 11.sp, color = Color.White)
            }
            OutlinedButton(
                onClick = onAddKeyframe,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Key ◆+", maxLines = 1, fontSize = 11.sp, color = KineYellow, fontWeight = FontWeight.Bold)
            }
            if (layer.keyframes.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearKeyframes,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Clear ◆", maxLines = 1, fontSize = 11.sp, color = CinemaCrimson)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TextFontStyle.entries.forEach { f ->
                FilterChip(
                    selected = layer.fontStyle == f,
                    onClick = { onUpdateText { it.copy(fontStyle = f) } },
                    label = { Text(f.label) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TextAnimation.entries.forEach { anim ->
                FilterChip(
                    selected = layer.animation == anim,
                    onClick = { onUpdateText { it.copy(animation = anim) } },
                    label = { Text(anim.label) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Color", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
            listOf(
                0xFFFFFFFF.toInt(), 0xFFFFE600.toInt(), 0xFFFF3B5C.toInt(),
                0xFF00D4B4.toInt(), 0xFF38BDF8.toInt(), 0xFF000000.toInt()
            ).forEach { col ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(col))
                        .border(if (layer.textColorHex == col) 2.5.dp else 1.dp, Color.White, CircleShape)
                        .clickable { onUpdateText { it.copy(textColorHex = col) } }
                )
            }
            Text("BG", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
            listOf(0x00000000, 0xCC000000.toInt(), 0xCCFF3B5C.toInt(), 0xCC00BFA5.toInt()).forEach { bg ->
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (bg == 0) StudioCard else Color(bg))
                        .border(if (layer.bgColorHex == bg) 2.dp else 1.dp, StudioBorder, RoundedCornerShape(6.dp))
                        .clickable { onUpdateText { it.copy(bgColorHex = bg) } },
                    contentAlignment = Alignment.Center
                ) {
                    if (bg == 0) Text("✕", fontSize = 11.sp, color = StudioTextSecondary)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
        LabeledSlider("Size / Scale", "${(layer.scale * 100).toInt()}%", layer.scale.coerceIn(0.35f, 3.2f), 0.35f..3.2f, { s -> onUpdateText { it.copy(scale = s) } }, accent = KineYellow)
        LabeledSlider("Rotation", "${layer.rotationDeg.toInt()}°", layer.rotationDeg.coerceIn(-180f, 180f), -180f..180f, { r -> onUpdateText { it.copy(rotationDeg = r) } }, accent = KineYellow)
        LabeledSlider("Outline Width", "${layer.strokeWidth.toInt()} px", layer.strokeWidth.coerceIn(0f, 14f), 0f..14f, { w -> onUpdateText { it.copy(strokeWidth = w) } }, accent = ChromaTeal)
        LabeledSlider("Position X", "${(layer.x * 100).toInt()}%", layer.x.coerceIn(0.05f, 0.95f), 0.05f..0.95f, { x -> onUpdateText { it.copy(x = x) } }, accent = ChromaTeal)
        LabeledSlider("Position Y", "${(layer.y * 100).toInt()}%", layer.y.coerceIn(0.05f, 0.95f), 0.05f..0.95f, { y -> onUpdateText { it.copy(y = y) } }, accent = ChromaTeal)
        LabeledSlider(
            label = "Duration",
            valueText = String.format("%.1fs", layer.durationMs / 1000f),
            value = layer.durationMs.toFloat().coerceIn(500f, 15000f),
            range = 500f..15000f,
            accent = Color(0xFFF59E0B),
            onValueChange = { d -> onUpdateText { it.copy(endMs = it.startMs + d.toLong()) } }
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun StickerPickerPanel(
    onPickSticker: (String) -> Unit,
    onClose: () -> Unit,
    onPickBadge: (text: String, bgColorHex: Int, textColorHex: Int) -> Unit = { _, _, _ -> }
) {
    val emojis = listOf("🔥", "❤️", "✨", "🎉", "😂", "😍", "💯", "🚀", "⭐", "🎬", "🎧", "👑", "💥", "⚡", "👍", "🔔", "😎", "🥳", "🎶", "💎")
    val badges = listOf(
        Triple("SUBSCRIBE", 0xFFE11D48.toInt(), 0xFFFFFFFF.toInt()),
        Triple("LIKE & SHARE", 0xFF0284C7.toInt(), 0xFFFFFFFF.toInt()),
        Triple("NEW VIDEO", 0xFFFACC15.toInt(), 0xFF000000.toInt()),
        Triple("FOLLOW ME", 0xFF7C3AED.toInt(), 0xFFFFFFFF.toInt()),
        Triple("LINK IN BIO", 0xFF059669.toInt(), 0xFFFFFFFF.toInt()),
        Triple("WAIT FOR IT", 0xFFEA580C.toInt(), 0xFFFFFFFF.toInt()),
        Triple("SHORTS", 0xFFDC2626.toInt(), 0xFFFFFFFF.toInt()),
        Triple("WATCH FULL", 0xFF111827.toInt(), 0xFFFACC15.toInt())
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("sticker_picker_panel")
    ) {
        PanelHeader("Stickers & YT Creator Badges", accent = Color(0xFFA78BFA), onClose = onClose)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            emojis.forEach { emoji ->
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(StudioCard)
                        .clickable { onPickSticker(emoji) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 24.sp)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "1-Tap YT Callout Badges",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = KineYellow
        )
        Spacer(Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            badges.forEach { (label, bg, fg) ->
                Surface(
                    color = Color(bg),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(10.dp))
                        .clickable { onPickBadge(label, bg, fg) }
                        .testTag("yt_badge_${label.lowercase().replace(Regex("[^a-z0-9]+"), "_")}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = Color(fg),
                            maxLines = 1
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun StickerEditPanel(
    sticker: StickerLayer?,
    onUpdateSticker: ((StickerLayer) -> StickerLayer) -> Unit,
    onAddKeyframe: () -> Unit,
    onClearKeyframes: () -> Unit,
    onClose: () -> Unit
) {
    val emojis = listOf("🔥", "❤️", "✨", "🎉", "😂", "😍", "💯", "🚀", "⭐", "🎬", "🎧", "👑", "💥", "⚡", "👍", "🔔", "😎", "🥳", "🎶", "💎")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("sticker_edit_panel")
    ) {
        PanelHeader(
            title = "Adjust Sticker",
            accent = Color(0xFFA78BFA),
            onClose = onClose,
            trailing = {
                if (sticker != null) {
                    IconButton(onClick = {
                        onUpdateSticker { it.copy(x = 0.5f, y = 0.35f, scale = 1f, rotationDeg = 0f, opacity = 1f, flipH = false) }
                    }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset sticker", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        )
        if (sticker == null) {
            Text("Select a sticker on the timeline first.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }

        // Quick swap emoji strip
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            emojis.forEach { emoji ->
                val selected = sticker.emoji == emoji
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (selected) Color(0xFFA78BFA).copy(alpha = 0.32f) else StudioCard)
                        .border(if (selected) 2.dp else 1.dp, if (selected) Color(0xFFFFD600) else StudioBorder, RoundedCornerShape(10.dp))
                        .clickable { onUpdateSticker { it.copy(emoji = emoji) } },
                    contentAlignment = Alignment.Center
                ) {
                    Text(emoji, fontSize = 22.sp)
                }
            }
        }
        Spacer(Modifier.height(6.dp))

        // Quick Flip + Keyframe actions
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedButton(
                onClick = { onUpdateSticker { it.copy(flipH = !it.flipH) } },
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                Spacer(Modifier.width(4.dp))
                Text(if (sticker.flipH) "Flipped" else "Flip H", maxLines = 1, fontSize = 11.sp, color = Color.White)
            }
            OutlinedButton(
                onClick = onAddKeyframe,
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Text("Key ◆+", maxLines = 1, fontSize = 11.sp, color = Color(0xFFFFD600), fontWeight = FontWeight.Bold)
            }
            if (sticker.keyframes.isNotEmpty()) {
                OutlinedButton(
                    onClick = onClearKeyframes,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text("Clear ◆", maxLines = 1, fontSize = 11.sp, color = CinemaCrimson)
                }
            }
        }
        Spacer(Modifier.height(4.dp))

        LabeledSlider(
            label = "Size / Scale",
            valueText = "${(sticker.scale * 100).toInt()}%",
            value = sticker.scale,
            range = 0.25f..3.5f,
            accent = Color(0xFFA78BFA),
            onValueChange = { s -> onUpdateSticker { it.copy(scale = s) } }
        )
        LabeledSlider(
            label = "Position X",
            valueText = "${(sticker.x * 100).toInt()}%",
            value = sticker.x.coerceIn(0.05f, 0.95f),
            range = 0.05f..0.95f,
            accent = ChromaTeal,
            onValueChange = { x -> onUpdateSticker { it.copy(x = x) } }
        )
        LabeledSlider(
            label = "Position Y",
            valueText = "${(sticker.y * 100).toInt()}%",
            value = sticker.y.coerceIn(0.05f, 0.95f),
            range = 0.05f..0.95f,
            accent = ChromaTeal,
            onValueChange = { y -> onUpdateSticker { it.copy(y = y) } }
        )
        LabeledSlider(
            label = "Rotation",
            valueText = "${sticker.rotationDeg.toInt()}°",
            value = sticker.rotationDeg.coerceIn(-180f, 180f),
            range = -180f..180f,
            accent = Color(0xFFFFD600),
            onValueChange = { r -> onUpdateSticker { it.copy(rotationDeg = r) } }
        )
        LabeledSlider(
            label = "Opacity",
            valueText = "${(sticker.opacity * 100).toInt()}%",
            value = sticker.opacity,
            range = 0.1f..1f,
            accent = ChromaTeal,
            onValueChange = { o -> onUpdateSticker { it.copy(opacity = o) } }
        )
        LabeledSlider(
            label = "Duration",
            valueText = String.format("%.1fs", sticker.durationMs / 1000f),
            value = sticker.durationMs.toFloat().coerceIn(500f, 15000f),
            range = 500f..15000f,
            accent = Color(0xFFCE93D8),
            onValueChange = { d -> onUpdateSticker { it.copy(endMs = it.startMs + d.toLong()) } }
        )

        Text("Animation", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TextAnimation.entries.forEach { anim ->
                FilterChip(
                    selected = sticker.animation == anim,
                    onClick = { onUpdateSticker { it.copy(animation = anim) } },
                    label = { Text(anim.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFFA78BFA).copy(alpha = 0.35f),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Text(
            "Tip: Drag, pinch & rotate the sticker directly on the video preview.",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun VoiceoverPanel(
    isRecording: Boolean,
    amplitude: Float,
    elapsedMs: Long,
    onStartRecord: () -> Unit,
    onStopRecord: () -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PanelHeader("Voiceover Recorder", accent = CinemaCrimson, onClose = onClose)
        Text(
            text = if (isRecording) "Recording • ${formatTimecode(elapsedMs)}" else "Tap REC to record voice onto timeline",
            style = MaterialTheme.typography.bodyMedium,
            color = if (isRecording) CinemaCrimson else StudioTextSecondary
        )
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { if (isRecording) amplitude.coerceIn(0.05f, 1f) else 0.02f },
            color = CinemaCrimson,
            trackColor = StudioCard,
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = if (isRecording) onStopRecord else onStartRecord,
            colors = ButtonDefaults.buttonColors(containerColor = if (isRecording) StudioCard else CinemaCrimson),
            shape = RoundedCornerShape(50),
            modifier = Modifier.height(48.dp).testTag("voice_record_toggle_button")
        ) {
            Icon(
                imageVector = if (isRecording) Icons.Rounded.Stop else Icons.Rounded.Mic,
                contentDescription = if (isRecording) "Stop recording" else "Start recording",
                tint = Color.White
            )
            Spacer(Modifier.width(8.dp))
            Text(if (isRecording) "Stop & Add to Track" else "Start Recording", fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun EffectEditPanel(
    effect: EffectLayer?,
    onUpdateEffect: ((EffectLayer) -> EffectLayer) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("effect_edit_panel")
    ) {
        PanelHeader("FX Effect Layer", accent = Color(0xFF7C4DFF), onClose = onClose)
        if (effect == null) {
            Text("Select an FX layer on the timeline.", style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
            return@Column
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            EffectType.entries.forEach { t ->
                FilterChip(
                    selected = effect.type == t,
                    onClick = { onUpdateEffect { it.copy(type = t) } },
                    leadingIcon = { Icon(Icons.Rounded.BlurOn, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(t.label, maxLines = 1) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Color(0xFF7C4DFF).copy(alpha = 0.35f),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        LabeledSlider(
            label = "Intensity",
            valueText = "${(effect.intensity * 100).toInt()}%",
            value = effect.intensity,
            range = 0.15f..1f,
            accent = Color(0xFFB388FF),
            onValueChange = { v -> onUpdateEffect { it.copy(intensity = v) } }
        )
        if (effect.type == EffectType.BLUR || effect.type == EffectType.PIXELATE || effect.type == EffectType.WARM_GLOW) {
            LabeledSlider(
                label = "Area Size",
                valueText = "${(effect.widthFrac * 100).toInt()}%",
                value = effect.widthFrac,
                range = 0.2f..1f,
                accent = ChromaTeal,
                onValueChange = { v -> onUpdateEffect { it.copy(widthFrac = v, heightFrac = (v * 0.72f).coerceIn(0.18f, 1f)) } }
            )
        }
        Text(
            "Tip: Drag or pinch directly on the preview to position the FX box.",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun HandwritingPanel(
    colorHex: Int,
    brushWidth: Float,
    strokeCount: Int,
    onBrushChange: (colorHex: Int?, width: Float?) -> Unit,
    onUndoStroke: () -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit
) {
    val swatches = listOf(
        0xFFFF403A.toInt(),
        0xFFFFD600.toInt(),
        0xFF00E5B8.toInt(),
        0xFF38BDF8.toInt(),
        0xFFFFFFFF.toInt(),
        0xFF000000.toInt(),
        0xFFCE93D8.toInt()
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("handwriting_panel")
    ) {
        PanelHeader(
            title = "Handwriting ($strokeCount strokes)",
            accent = Color(0xFFFF8A65),
            onClose = onClose,
            trailing = {
                IconButton(onClick = onUndoStroke, enabled = strokeCount > 0) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo stroke",
                        tint = if (strokeCount > 0) Color.White else StudioTextSecondary.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onClearAll, enabled = strokeCount > 0) {
                    Icon(
                        Icons.Rounded.DeleteSweep,
                        contentDescription = "Clear drawings",
                        tint = if (strokeCount > 0) CinemaCrimson else StudioTextSecondary.copy(alpha = 0.35f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        )
        Text("Draw directly on the preview monitor with your finger.", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Rounded.Brush, contentDescription = null, tint = Color(colorHex), modifier = Modifier.size(20.dp))
            swatches.forEach { col ->
                val selected = col == colorHex
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color(col))
                        .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else StudioBorder, CircleShape)
                        .clickable { onBrushChange(col, null) }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        LabeledSlider(
            label = "Brush Thickness",
            valueText = "${brushWidth.toInt()} px",
            value = brushWidth,
            range = 4f..36f,
            accent = Color(0xFFFF8A65),
            onValueChange = { w -> onBrushChange(null, w) }
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
fun BlendModePanel(
    overlay: OverlayLayer?,
    onUpdateOverlay: ((OverlayLayer) -> OverlayLayer) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("blend_mode_panel")
    ) {
        PanelHeader("Blending Mode", accent = ChromaTeal, onClose = onClose)
        if (overlay == null) {
            Text("Select an overlay layer first.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OverlayBlendMode.entries.forEach { mode ->
                FilterChip(
                    selected = overlay.blendMode == mode,
                    onClick = { onUpdateOverlay { it.copy(blendMode = mode) } },
                    leadingIcon = { Icon(Icons.Rounded.Layers, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(mode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChromaTeal.copy(alpha = 0.3f),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        LabeledSlider(
            label = "Blend Opacity",
            valueText = "${(overlay.opacity * 100).toInt()}%",
            value = overlay.opacity,
            range = 0.05f..1f,
            accent = ChromaTeal,
            onValueChange = { o -> onUpdateOverlay { it.copy(opacity = o) } }
        )
        Text(
            "Tip: Use 'Screen' for black-screen light leaks, sparks & fire overlays.",
            style = MaterialTheme.typography.labelSmall,
            color = StudioTextSecondary
        )
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun PanZoomPanel(
    clip: VideoClip?,
    onUpdateClip: ((VideoClip) -> VideoClip) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("pan_zoom_panel")
    ) {
        PanelHeader("Pan & Zoom (Ken Burns)", accent = Color(0xFFFFD600), onClose = onClose)
        if (clip == null) {
            Text("Select a video or photo clip first.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioCard)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.ZoomOutMap, contentDescription = null, tint = Color(0xFFFFD600))
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Smooth Pan & Zoom", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Text("Animate camera from Start to End position", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
                }
            }
            Switch(
                checked = clip.panZoomEnabled,
                onCheckedChange = { enabled -> onUpdateClip { it.copy(panZoomEnabled = enabled) } }
            )
        }
        Spacer(Modifier.height(6.dp))
        LabeledSlider("Start Zoom", "${(clip.scale * 100).toInt()}%", clip.scale, 1f..2.5f, { z -> onUpdateClip { it.copy(scale = z) } }, accent = Color(0xFFFFD600))
        LabeledSlider("End Zoom", "${(clip.endScale * 100).toInt()}%", clip.endScale, 1f..2.5f, { z -> onUpdateClip { it.copy(endScale = z, panZoomEnabled = true) } }, accent = ChromaTeal)
        LabeledSlider("End Pan X", "${(clip.endOffsetX * 100).toInt()}%", clip.endOffsetX, -0.5f..0.5f, { x -> onUpdateClip { it.copy(endOffsetX = x, panZoomEnabled = true) } }, accent = ChromaTeal)
        LabeledSlider("End Pan Y", "${(clip.endOffsetY * 100).toInt()}%", clip.endOffsetY, -0.5f..0.5f, { y -> onUpdateClip { it.copy(endOffsetY = y, panZoomEnabled = true) } }, accent = ChromaTeal)
        Spacer(Modifier.height(6.dp))
    }
}

@Composable
fun MusicLibraryPanel(
    previewingId: String?,
    busyId: String?,
    onTogglePreview: (RoyaltyFreeTrack) -> Unit,
    onAddTrack: (RoyaltyFreeTrack) -> Unit,
    onPickDeviceAudio: () -> Unit,
    onClose: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Music, 1 = SFX
    val tracks = if (selectedTab == 0) RoyaltyFreeMusicLibrary.MUSIC_TRACKS else RoyaltyFreeMusicLibrary.SFX_TRACKS

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
            .testTag("music_library_panel")
    ) {
        PanelHeader(
            title = "Royalty-Free Music & SFX",
            accent = Color(0xFF34D399),
            onClose = onClose
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            FilterChip(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                label = { Text("Music (${RoyaltyFreeMusicLibrary.MUSIC_TRACKS.size})", maxLines = 1, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFF34D399).copy(alpha = 0.25f),
                    selectedLabelColor = Color.White
                ),
                modifier = Modifier.testTag("music_tab_songs")
            )
            FilterChip(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                label = { Text("SFX (${RoyaltyFreeMusicLibrary.SFX_TRACKS.size})", maxLines = 1, fontSize = 11.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KineYellow.copy(alpha = 0.22f),
                    selectedLabelColor = KineYellow
                ),
                modifier = Modifier.testTag("music_tab_sfx")
            )
            Spacer(Modifier.weight(1f))
            OutlinedButton(
                onClick = onPickDeviceAudio,
                modifier = Modifier.height(48.dp).testTag("music_pick_device_button")
            ) {
                Icon(Icons.Rounded.FolderOpen, contentDescription = null, tint = ChromaTeal, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Device", maxLines = 1, fontSize = 11.sp, color = Color.White)
            }
        }

        Spacer(Modifier.height(6.dp))

        tracks.forEach { track ->
            val isPreviewing = previewingId == track.id
            val isBusy = busyId == track.id
            val accent = Color(track.accentColorHex)

            Surface(
                color = if (isPreviewing) accent.copy(alpha = 0.14f) else StudioCard,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 3.dp)
                    .border(
                        width = 1.dp,
                        color = if (isPreviewing) accent else StudioBorder,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .testTag("music_track_${track.id}")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { onTogglePreview(track) },
                        enabled = !isBusy,
                        modifier = Modifier.testTag("music_preview_${track.id}")
                    ) {
                        if (isBusy) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = accent,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPreviewing) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPreviewing) "Stop preview" else "Preview track",
                                    tint = accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${track.mood} • ${formatShortDuration(track.durationSec * 1000L)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Button(
                        onClick = { onAddTrack(track) },
                        enabled = !isBusy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0E7A56),
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(48.dp).testTag("music_add_${track.id}")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(2.dp))
                        Text("Add", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                text = "100% offline, copyright-free loops & SFX — safe for Reels & YouTube.",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary
            )
        }
        Spacer(Modifier.height(6.dp))
    }
}



