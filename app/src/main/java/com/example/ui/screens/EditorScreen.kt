package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.FilterVintage
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RotateRight
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.EditorPanel
import com.example.model.SelectedTrackItem
import com.example.model.formatTimecode
import com.example.ui.components.ChromaKeyPanel
import com.example.ui.components.FilterAndAdjustPanel
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.OverlayPropsPanel
import com.example.ui.components.SpeedPanel
import com.example.ui.components.StickerPickerPanel
import com.example.ui.components.StudioPreviewCanvas
import com.example.ui.components.TextEditorPanel
import com.example.ui.components.TransformPanel
import com.example.ui.components.TransitionPanel
import com.example.ui.components.TrimPanel
import com.example.ui.components.VoiceoverPanel
import com.example.ui.components.VolumePanel
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioDivider
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.VideoEditorViewModel

@Composable
fun EditorScreen(
    state: StudioUiState,
    viewModel: VideoEditorViewModel
) {
    val context = LocalContext.current
    val project = state.activeProject ?: return

    BackHandler {
        if (state.activePanel != EditorPanel.NONE) {
            viewModel.closePanel()
        } else {
            viewModel.goHome()
        }
    }

    // Zero-permission Android Photo Pickers (Google Play compliant!)
    val mainMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.addMainMedia(uris)
    }

    val overlayMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.addOverlayMedia(uri)
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) viewModel.addAudioTrack(uri)
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setActivePanel(EditorPanel.VOICEOVER)
        } else {
            Toast.makeText(context, "Microphone permission is needed to record voiceover.", Toast.LENGTH_SHORT).show()
        }
    }

    val openMainPicker = {
        mainMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }
    val openOverlayPicker = {
        overlayMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }

    val selectedMainClip = (state.selectedItem as? SelectedTrackItem.MainClip)?.let { sel ->
        project.mainClips.find { it.id == sel.id }
    } ?: project.mainClips.firstOrNull()

    val selectedOverlay = (state.selectedItem as? SelectedTrackItem.Overlay)?.let { sel ->
        project.overlays.find { it.id == sel.id }
    } ?: project.overlays.firstOrNull()

    val selectedText = (state.selectedItem as? SelectedTrackItem.Text)?.let { sel ->
        project.textLayers.find { it.id == sel.id }
    }

    val selectedAudio = (state.selectedItem as? SelectedTrackItem.Audio)?.let { sel ->
        project.audioTracks.find { it.id == sel.id }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // 1. Top Studio Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(StudioSurface)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { viewModel.goHome() }, modifier = Modifier.testTag("editor_back_button")) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = project.title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = StudioTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            // Live 9:16 / 16:9 Toggle Pill
            Surface(
                color = StudioCard,
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .border(1.dp, ChromaTeal.copy(alpha = 0.55f), RoundedCornerShape(50))
                    .clip(RoundedCornerShape(50))
                    .clickable { viewModel.toggleAspectRatio() }
                    .testTag("editor_ratio_toggle")
            ) {
                Text(
                    text = project.aspectRatio.label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = ChromaTeal,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }

            IconButton(onClick = { viewModel.undo() }, enabled = state.canUndo) {
                Icon(
                    Icons.AutoMirrored.Rounded.Undo,
                    contentDescription = "Undo",
                    tint = if (state.canUndo) Color.White else StudioTextSecondary.copy(alpha = 0.35f),
                    modifier = Modifier.size(20.dp)
                )
            }
            IconButton(onClick = { viewModel.redo() }, enabled = state.canRedo) {
                Icon(
                    Icons.AutoMirrored.Rounded.Redo,
                    contentDescription = "Redo",
                    tint = if (state.canRedo) Color.White else StudioTextSecondary.copy(alpha = 0.35f),
                    modifier = Modifier.size(20.dp)
                )
            }

            Button(
                onClick = { viewModel.openExport() },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .padding(end = 6.dp)
                    .height(38.dp)
                    .testTag("editor_export_button")
            ) {
                Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        HorizontalDivider(color = StudioDivider)

        // 2. Preview Canvas (takes remaining flexible space cleanly!)
        StudioPreviewCanvas(
            project = project,
            previewBitmap = state.previewBitmap,
            selectedItem = state.selectedItem,
            isImporting = state.isImportingMedia,
            onAddMedia = openMainPicker,
            onDragLayer = viewModel::moveSelectedLayerOnCanvas,
            onTransformLayer = viewModel::scaleSelectedLayerOnCanvas,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        // 3. Playback Transport Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .background(StudioSurface)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "${formatTimecode(state.currentTimeMs)} / ${formatTimecode(project.totalDurationMs)}",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.5.sp
                ),
                color = StudioTextPrimary
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { viewModel.jumpToStart() }) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Jump to start", tint = StudioTextSecondary)
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(CinemaCrimson)
                        .clickable { viewModel.togglePlayback() }
                        .testTag("editor_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = { viewModel.jumpToEnd() }) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Jump to end", tint = StudioTextSecondary)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        val nextZoom = when {
                            state.timelineZoom < 1.3f -> 1.6f
                            state.timelineZoom < 2.0f -> 2.3f
                            else -> 0.8f
                        }
                        viewModel.setTimelineZoom(nextZoom)
                    }
                ) {
                    Icon(Icons.Rounded.ZoomIn, contentDescription = "Toggle timeline zoom", tint = StudioTextSecondary, modifier = Modifier.size(20.dp))
                }
            }
        }

        // 4. Multi-Track Timeline
        MultiTrackTimeline(
            project = project,
            currentTimeMs = state.currentTimeMs,
            isPlaying = state.isPlaying,
            zoom = state.timelineZoom,
            selectedItem = state.selectedItem,
            filmstrips = state.filmstrips,
            onSeek = viewModel::seekTo,
            onSelectItem = { item -> viewModel.selectItem(item) },
            onAddMainMedia = openMainPicker,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (state.activePanel == EditorPanel.NONE) 186.dp else 132.dp)
        )

        // 5. Contextual Inspector Panel
        AnimatedVisibility(visible = state.activePanel != EditorPanel.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .border(width = 1.dp, color = StudioBorder)
            ) {
                when (state.activePanel) {
                    EditorPanel.CHROMA_KEY -> ChromaKeyPanel(
                        overlay = selectedOverlay,
                        onAddOverlayMedia = openOverlayPicker,
                        onUpdateChroma = { ck ->
                            viewModel.updateSelectedOverlay(recordUndo = false) { it.copy(chromaKey = ck) }
                        },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.FILTER_ADJUST -> FilterAndAdjustPanel(
                        clip = selectedMainClip,
                        onUpdateClip = { fn -> viewModel.updateSelectedMainClip(false, fn) },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.SPEED -> SpeedPanel(
                        clip = selectedMainClip,
                        onUpdateClip = { fn -> viewModel.updateSelectedMainClip(false, fn) },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.TRIM -> TrimPanel(
                        clip = selectedMainClip,
                        onUpdateClip = { fn -> viewModel.updateSelectedMainClip(false, fn) },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.TRANSFORM -> TransformPanel(
                        clip = selectedMainClip,
                        onUpdateClip = { fn -> viewModel.updateSelectedMainClip(true, fn) },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.TRANSITION -> TransitionPanel(
                        clip = selectedMainClip,
                        onUpdateClip = { fn -> viewModel.updateSelectedMainClip(false, fn) },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.VOLUME -> VolumePanel(
                        clip = if (state.selectedItem is SelectedTrackItem.MainClip || state.selectedItem is SelectedTrackItem.None) selectedMainClip else null,
                        audio = selectedAudio,
                        overlay = if (state.selectedItem is SelectedTrackItem.Overlay) selectedOverlay else null,
                        onUpdateClip = { fn -> viewModel.updateSelectedMainClip(false, fn) },
                        onUpdateAudio = { fn -> viewModel.updateSelectedAudio(false, fn) },
                        onUpdateOverlay = { fn -> viewModel.updateSelectedOverlay(false, fn) },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.OVERLAY_PROPS -> OverlayPropsPanel(
                        overlay = selectedOverlay,
                        onOpenChromaKey = { viewModel.setActivePanel(EditorPanel.CHROMA_KEY) },
                        onUpdateOverlay = { fn -> viewModel.updateSelectedOverlay(false, fn) },
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.TEXT_EDIT -> TextEditorPanel(
                        layer = selectedText,
                        onUpdateText = viewModel::updateSelectedText,
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.STICKER_PICK -> StickerPickerPanel(
                        onPickSticker = viewModel::addSticker,
                        onClose = viewModel::closePanel
                    )
                    EditorPanel.VOICEOVER -> VoiceoverPanel(
                        isRecording = state.isRecordingVoice,
                        amplitude = state.voiceAmplitude,
                        elapsedMs = state.voiceElapsedMs,
                        onStartRecord = viewModel::startVoiceRecording,
                        onStopRecord = viewModel::stopVoiceRecording,
                        onClose = {
                            viewModel.cancelVoiceRecording()
                            viewModel.closePanel()
                        }
                    )
                    EditorPanel.NONE -> Unit
                }
            }
        }

        // 6. KineMaster-Style Quick Tool Strip
        HorizontalDivider(color = StudioDivider)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(StudioSurface)
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ToolActionButton(Icons.Rounded.AddPhotoAlternate, "Media", CinemaCrimson) { openMainPicker() }
            ToolActionButton(Icons.Rounded.Layers, "Overlay", ChromaTeal) { openOverlayPicker() }
            ToolActionButton(
                Icons.Rounded.AutoAwesome,
                "Chroma",
                Color(0xFF4ADE80),
                active = state.activePanel == EditorPanel.CHROMA_KEY
            ) {
                if (project.overlays.isEmpty()) {
                    openOverlayPicker()
                } else {
                    if (state.selectedItem !is SelectedTrackItem.Overlay) {
                        viewModel.selectItem(SelectedTrackItem.Overlay(project.overlays.first().id), EditorPanel.CHROMA_KEY)
                    } else {
                        viewModel.setActivePanel(EditorPanel.CHROMA_KEY)
                    }
                }
            }
            ToolActionButton(Icons.Rounded.TextFields, "Text", Color(0xFFF59E0B)) { viewModel.addTextLayer() }
            ToolActionButton(
                Icons.Rounded.EmojiEmotions,
                "Sticker",
                Color(0xFFA78BFA),
                active = state.activePanel == EditorPanel.STICKER_PICK
            ) { viewModel.setActivePanel(EditorPanel.STICKER_PICK) }
            ToolActionButton(Icons.Rounded.MusicNote, "Audio", Color(0xFF34D399)) { audioPicker.launch("audio/*") }
            ToolActionButton(
                Icons.Rounded.Mic,
                "Voice",
                Color(0xFFFB7185),
                active = state.activePanel == EditorPanel.VOICEOVER || state.isRecordingVoice
            ) {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
                if (granted) {
                    viewModel.setActivePanel(EditorPanel.VOICEOVER)
                } else {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
            }
            ToolActionButton(Icons.Rounded.ContentCut, "Split", StudioTextPrimary) { viewModel.splitAtPlayhead() }
            ToolActionButton(
                Icons.Rounded.Tune,
                "Trim",
                StudioTextPrimary,
                active = state.activePanel == EditorPanel.TRIM
            ) { viewModel.setActivePanel(EditorPanel.TRIM) }
            ToolActionButton(
                Icons.Rounded.Speed,
                "Speed",
                StudioTextPrimary,
                active = state.activePanel == EditorPanel.SPEED
            ) { viewModel.setActivePanel(EditorPanel.SPEED) }
            ToolActionButton(
                Icons.Rounded.FilterVintage,
                "Filter",
                StudioTextPrimary,
                active = state.activePanel == EditorPanel.FILTER_ADJUST
            ) { viewModel.setActivePanel(EditorPanel.FILTER_ADJUST) }
            ToolActionButton(
                Icons.Rounded.SwapHoriz,
                "Transition",
                StudioTextPrimary,
                active = state.activePanel == EditorPanel.TRANSITION
            ) { viewModel.setActivePanel(EditorPanel.TRANSITION) }
            ToolActionButton(
                Icons.Rounded.RotateRight,
                "Rotate",
                StudioTextPrimary,
                active = state.activePanel == EditorPanel.TRANSFORM
            ) { viewModel.setActivePanel(EditorPanel.TRANSFORM) }
            ToolActionButton(
                Icons.Rounded.VolumeUp,
                "Volume",
                StudioTextPrimary,
                active = state.activePanel == EditorPanel.VOLUME
            ) { viewModel.setActivePanel(EditorPanel.VOLUME) }
            ToolActionButton(Icons.Rounded.ContentCopy, "Copy", StudioTextPrimary) { viewModel.duplicateSelectedItem() }
            ToolActionButton(Icons.Rounded.DeleteOutline, "Delete", CinemaCrimson) { viewModel.deleteSelectedItem() }
        }
    }
}

@Composable
private fun ToolActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    active: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (active) tint.copy(alpha = 0.2f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
            .height(48.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
            ),
            color = if (active) tint else StudioTextSecondary,
            maxLines = 1
        )
    }
}
