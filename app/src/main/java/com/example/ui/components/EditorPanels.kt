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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Flip
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PauseCircleOutline
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ZoomOutMap
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.engine.ChromaKeyProcessor
import com.example.model.AudioTrack
import com.example.model.ChromaKeySettings
import com.example.model.EffectLayer
import com.example.model.EffectType
import com.example.model.OverlayBlendMode
import com.example.model.OverlayLayer
import com.example.model.TextAnimation
import com.example.model.TextFontStyle
import com.example.model.TextLayer
import com.example.model.TransitionType
import com.example.model.VideoClip
import com.example.model.VideoFilterPreset
import com.example.model.formatTimecode
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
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
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Text(valueText, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = accent)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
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
    overlay: OverlayLayer?,
    onAddOverlayMedia: () -> Unit,
    onUpdateChroma: (ChromaKeySettings) -> Unit,
    onClose: () -> Unit
) {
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
                if (overlay != null) {
                    IconButton(onClick = { onUpdateChroma(ChromaKeySettings(enabled = overlay.chromaKey.enabled)) }) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = "Reset chroma key", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
                    }
                }
            }
        )

        if (overlay == null) {
            Text(
                "Select an Overlay video/image layer on the timeline, or import a green-screen clip now.",
                style = MaterialTheme.typography.bodySmall,
                color = StudioTextSecondary
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onAddOverlayMedia,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                modifier = Modifier.fillMaxWidth().testTag("chroma_import_overlay_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Import Green Screen Overlay", fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            return@Column
        }

        val ck = overlay.chromaKey
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(StudioCard)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Enable Chroma Key", style = MaterialTheme.typography.titleSmall, color = Color.White)
                Text("Remove green/blue background cleanly", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
            }
            Switch(
                checked = ck.enabled,
                onCheckedChange = { onUpdateChroma(ck.copy(enabled = it)) },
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
                checked = ck.showMask,
                enabled = ck.enabled,
                onCheckedChange = { onUpdateChroma(ck.copy(showMask = it)) },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.Black,
                    checkedTrackColor = Color.White
                ),
                modifier = Modifier.testTag("chroma_show_mask_switch")
            )
        }

        Spacer(Modifier.height(8.dp))
        Text("Key Color", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ChromaKeyProcessor.PRESET_COLORS.forEach { (colorInt, name) ->
                val selected = ck.keyColorHex == colorInt
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(colorInt))
                            .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else StudioBorder, CircleShape)
                            .clickable { onUpdateChroma(ck.copy(keyColorHex = colorInt, enabled = true)) },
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
            valueText = "${(ck.similarity * 100).toInt()}%",
            value = ck.similarity,
            range = 0.05f..0.90f,
            accent = Color(0xFF4ADE80),
            onValueChange = { onUpdateChroma(ck.copy(similarity = it)) }
        )
        LabeledSlider(
            label = "Edge Smoothness",
            valueText = "${(ck.smoothness * 100).toInt()}%",
            value = ck.smoothness,
            range = 0.02f..0.50f,
            accent = ChromaTeal,
            onValueChange = { onUpdateChroma(ck.copy(smoothness = it)) }
        )
        LabeledSlider(
            label = "Spill Suppression",
            valueText = "${(ck.spillSuppression * 100).toInt()}%",
            value = ck.spillSuppression,
            range = 0f..1f,
            accent = Color(0xFF38BDF8),
            onValueChange = { onUpdateChroma(ck.copy(spillSuppression = it)) }
        )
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
                modifier = Modifier.weight(1f)
            ) {
                Text(if (clip.fitModeFill) "Fill" else "Fit")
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
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader("Audio Mixer • $label", accent = Color(0xFF34D399), onClose = onClose)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (muted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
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
    }
}

@Composable
fun OverlayPropsPanel(
    overlay: OverlayLayer?,
    onOpenChromaKey: () -> Unit,
    onUpdateOverlay: ((OverlayLayer) -> OverlayLayer) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader("Overlay Layer", accent = ChromaTeal, onClose = onClose)
        if (overlay == null) {
            Text("Select an overlay layer.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
            return@Column
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = onOpenChromaKey,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                modifier = Modifier.weight(1f)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (overlay.chromaKey.enabled) "Chroma ON" else "Chroma Key")
            }
            OutlinedButton(
                onClick = { onUpdateOverlay { it.copy(flipH = !it.flipH) } },
                modifier = Modifier.weight(0.6f)
            ) {
                Icon(Icons.Rounded.Flip, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Flip")
            }
        }
        Spacer(Modifier.height(4.dp))
        LabeledSlider("Opacity", "${(overlay.opacity * 100).toInt()}%", overlay.opacity, 0.1f..1f, { o -> onUpdateOverlay { it.copy(opacity = o) } })
        LabeledSlider("Scale", "${(overlay.scale * 100).toInt()}%", overlay.scale, 0.2f..1.4f, { s -> onUpdateOverlay { it.copy(scale = s) } })
    }
}

@Composable
fun TextEditorPanel(
    layer: TextLayer?,
    onUpdateText: ((TextLayer) -> TextLayer) -> Unit,
    onClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader("Title & Text Style", accent = Color(0xFFF59E0B), onClose = onClose)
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
    }
}

@Composable
fun StickerPickerPanel(
    onPickSticker: (String) -> Unit,
    onClose: () -> Unit
) {
    val emojis = listOf("🔥", "❤️", "✨", "🎉", "😂", "😍", "💯", "🚀", "⭐", "🎬", "🎧", "👑", "💥", "⚡", "👍", "🔔")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(StudioPanel)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    ) {
        PanelHeader("Stickers & Reactions", accent = Color(0xFFA78BFA), onClose = onClose)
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
        Spacer(Modifier.height(10.dp))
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
                        Icons.Rounded.Undo,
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


