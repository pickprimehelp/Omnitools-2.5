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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.UnfoldLess
import androidx.compose.material.icons.rounded.UnfoldMore
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.model.formatShortDuration
import com.example.ui.components.BlendModePanel
import com.example.ui.components.ChromaKeyPanel
import com.example.ui.components.EffectEditPanel
import com.example.ui.components.FilterAndAdjustPanel
import com.example.ui.components.HandwritingPanel
import com.example.ui.components.KineMediaWheel
import com.example.ui.components.KinePropertiesGrid
import com.example.ui.components.MultiTrackTimeline
import com.example.ui.components.MusicLibraryPanel
import com.example.ui.components.OverlayPropsPanel
import com.example.ui.components.PanZoomPanel
import com.example.ui.components.SpeedPanel
import com.example.ui.components.StickerEditPanel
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
import com.example.ui.theme.KineYellow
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

    var showLayerMenu by remember { mutableStateOf(false) }
    var expandTimeline by remember { mutableStateOf(false) }
    var chromaTargetMain by remember { mutableStateOf(true) }

    BackHandler {
        when {
            state.activePanel != EditorPanel.NONE -> {
                if (state.activePanel == EditorPanel.MUSIC_LIBRARY) viewModel.stopMusicPreview()
                viewModel.closePanel()
            }
            showLayerMenu -> showLayerMenu = false
            state.selectedItem !is SelectedTrackItem.None -> viewModel.selectItem(SelectedTrackItem.None)
            else -> viewModel.goHome()
        }
    }

    val mainMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris ->
        if (uris.isNotEmpty()) viewModel.addMainMedia(uris)
    }

    val overlayMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            chromaTargetMain = false
            viewModel.addOverlayMedia(uri)
        }
    }

    val chromaBgImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.setMainClipChromaBgImage(uri)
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
        showLayerMenu = false
        mainMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }
    val openOverlayPicker = {
        showLayerMenu = false
        overlayMediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
    }
    val triggerRec = {
        showLayerMenu = false
        if (state.isRecordingVoice) {
            viewModel.stopVoiceRecording()
        } else {
            val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
            if (granted) {
                viewModel.setActivePanel(EditorPanel.VOICEOVER)
            } else {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }
    val openChromaQuick = {
        showLayerMenu = false
        when {
            state.selectedItem is SelectedTrackItem.Overlay -> {
                chromaTargetMain = false
                viewModel.setActivePanel(EditorPanel.CHROMA_KEY)
            }
            project.mainClips.isNotEmpty() -> {
                chromaTargetMain = true
                val clipId = (state.selectedItem as? SelectedTrackItem.MainClip)?.id
                    ?: project.mainClips.first().id
                viewModel.selectItem(SelectedTrackItem.MainClip(clipId), EditorPanel.CHROMA_KEY)
            }
            project.overlays.isNotEmpty() -> {
                chromaTargetMain = false
                viewModel.selectItem(SelectedTrackItem.Overlay(project.overlays.first().id), EditorPanel.CHROMA_KEY)
            }
            else -> {
                Toast.makeText(context, "Add your green-screen video first!", Toast.LENGTH_SHORT).show()
                openMainPicker()
            }
        }
    }

    val selectedMainClip = (state.selectedItem as? SelectedTrackItem.MainClip)?.let { sel ->
        project.mainClips.find { it.id == sel.id }
    } ?: project.mainClips.firstOrNull()
    val selectedOverlay = (state.selectedItem as? SelectedTrackItem.Overlay)?.let { sel ->
        project.overlays.find { it.id == sel.id }
    } ?: project.overlays.firstOrNull()
    val selectedEffect = (state.selectedItem as? SelectedTrackItem.Effect)?.let { sel ->
        project.effects.find { it.id == sel.id }
    } ?: project.effects.firstOrNull()
    val selectedText = (state.selectedItem as? SelectedTrackItem.Text)?.let { sel ->
        project.textLayers.find { it.id == sel.id }
    }
    val selectedSticker = (state.selectedItem as? SelectedTrackItem.Sticker)?.let { sel ->
        project.stickers.find { it.id == sel.id }
    } ?: project.stickers.firstOrNull()
    val selectedAudio = (state.selectedItem as? SelectedTrackItem.Audio)?.let { sel ->
        project.audioTracks.find { it.id == sel.id }
    }
    val isDrawingMode = state.activePanel == EditorPanel.HANDWRITING

    val hasSelection = state.selectedItem !is SelectedTrackItem.None
    val canKeyframe = state.selectedItem is SelectedTrackItem.Overlay ||
        state.selectedItem is SelectedTrackItem.Text ||
        state.selectedItem is SelectedTrackItem.Sticker
    val toggleOrientation = {
        val act = context as? android.app.Activity
        if (act != null) {
            act.requestedOrientation = if (act.requestedOrientation == android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE) {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            } else {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            }
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(StudioBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(modifier = Modifier.fillMaxSize()) {
            if (isLandscape) {
                // =========================================================================
                // CLASSIC 3-ZONE LANDSCAPE KINEMASTER LAYOUT
                // [Left Rail] [Center Video Monitor] [Right Media Wheel / 2-Col Properties]
                // [Full-Width Multi-Track Timeline]
                // =========================================================================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(if (expandTimeline) 0.42f else 0.58f)
                        .background(StudioBg)
                ) {
                    KineLeftRail(
                        canUndo = state.canUndo,
                        canRedo = state.canRedo,
                        hasSelection = hasSelection,
                        canKeyframe = canKeyframe,
                        expanded = expandTimeline,
                        ratioLabel = project.aspectRatio.label,
                        onBack = {
                            (context as? android.app.Activity)?.requestedOrientation =
                                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                            viewModel.goHome()
                        },
                        onUndo = { viewModel.undo() },
                        onRedo = { viewModel.redo() },
                        onCaptureFrame = { viewModel.captureCurrentFrame() },
                        onAddKeyframe = { viewModel.addKeyframeForSelectedLayer() },
                        onRotateEditor = toggleOrientation,
                        onToggleRatio = { viewModel.toggleAspectRatio() },
                        onToggleExpand = { expandTimeline = !expandTimeline },
                        onDelete = { viewModel.deleteSelectedItem() }
                    )

                    StudioPreviewCanvas(
                        project = project,
                        previewBitmap = state.previewBitmap,
                        selectedItem = state.selectedItem,
                        currentTimeMs = state.currentTimeMs,
                        isPlaying = state.isPlaying,
                        isImporting = state.isImportingMedia,
                        isDrawingMode = isDrawingMode,
                        drawingColorHex = state.drawingColorHex,
                        drawingBrushWidth = state.drawingBrushWidth,
                        activeStrokePoints = state.activeStrokePoints,
                        onAddMedia = openMainPicker,
                        onSelectLayer = { viewModel.selectItem(it) },
                        onDeleteSelectedLayer = { viewModel.deleteSelectedItem() },
                        onDragLayer = viewModel::moveSelectedLayerOnCanvas,
                        onTransformLayer = viewModel::scaleSelectedLayerOnCanvas,
                        onGestureEnd = { viewModel.finishLayerCanvasGesture() },
                        onDrawStart = viewModel::startHandwritingStroke,
                        onDrawPoint = viewModel::appendHandwritingPoint,
                        onDrawEnd = viewModel::finishHandwritingStroke,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )

                    // Right KineMaster Wheel / Properties Panel
                    Column(
                        modifier = Modifier
                            .width(198.dp)
                            .fillMaxHeight()
                            .background(StudioSurface)
                            .border(width = 1.dp, color = StudioDivider)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top row: Ratio badge + iconic Export button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = project.title,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = StudioTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                color = CinemaCrimson,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { viewModel.openExport() }
                                    .testTag("editor_export_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Rounded.FileUpload, contentDescription = "Export", tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Export", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }

                        if (hasSelection) {
                            KinePropertiesGrid(
                                selectedItem = state.selectedItem,
                                activePanel = state.activePanel,
                                onDeselect = {
                                    viewModel.closePanel()
                                    viewModel.selectItem(SelectedTrackItem.None)
                                },
                                onOpenPanel = { viewModel.setActivePanel(it) },
                                onSplit = { viewModel.splitAtPlayhead() },
                                onDuplicate = { viewModel.duplicateSelectedItem() },
                                onDelete = { viewModel.deleteSelectedItem() },
                                onChromaQuickOpen = openChromaQuick,
                                onMoveClip = { dir -> viewModel.moveSelectedClip(dir) },
                                onAddKeyframe = { viewModel.addKeyframeForSelectedLayer() },
                                onReverseClip = { viewModel.reverseSelectedClip() },
                                onFlipSticker = { viewModel.updateSelectedSticker { it.copy(flipH = !it.flipH) } },
                                isMainClipReversed = selectedMainClip?.isReversed == true,
                                isMainClipChromaEnabled = selectedMainClip?.chromaKey?.enabled == true,
                                modifier = Modifier.fillMaxWidth().weight(1f).padding(vertical = 6.dp)
                            )
                        } else {
                            KineMediaWheel(
                                isPlaying = state.isPlaying,
                                isRecording = state.isRecordingVoice,
                                showLayerMenu = showLayerMenu,
                                wheelSize = 166.dp,
                                onMediaClick = openMainPicker,
                                onLayerClick = { showLayerMenu = !showLayerMenu },
                                onAudioClick = { showLayerMenu = false; viewModel.setActivePanel(EditorPanel.MUSIC_LIBRARY) },
                                onRecClick = triggerRec,
                                onCenterPlayClick = {
                                    if (state.isRecordingVoice) viewModel.stopVoiceRecording()
                                    else viewModel.togglePlayback()
                                },
                                onLayerOverlayMedia = openOverlayPicker,
                                onLayerChromaKey = openChromaQuick,
                                onLayerEffect = { showLayerMenu = false; viewModel.addEffectLayer() },
                                onLayerHandwriting = { showLayerMenu = false; viewModel.openHandwritingPanel() },
                                onLayerText = { showLayerMenu = false; viewModel.addTextLayer() },
                                onLayerSticker = { showLayerMenu = false; viewModel.setActivePanel(EditorPanel.STICKER_PICK) }
                            )
                        }

                        // Compact transport row under wheel
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { viewModel.jumpToStart() }) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Start", tint = StudioTextSecondary, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = formatShortDuration(project.totalDurationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = KineYellow
                            )
                            IconButton(onClick = { viewModel.jumpToEnd() }) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "End", tint = StudioTextSecondary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            } else {
                // =========================================================================
                // PORTRAIT KINEMASTER LAYOUT
                // Top Bar -> Preview Monitor (with left slim rail) ->
                // Iconic Circular Media Wheel / 2-Col Properties Deck ->
                // Full-Width Multi-Track Timeline (Yellow trim handles + Transition '+')
                // =========================================================================
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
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
                    Surface(
                        color = StudioCard,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .border(1.dp, KineYellow.copy(alpha = 0.7f), RoundedCornerShape(50))
                            .clip(RoundedCornerShape(50))
                            .clickable { viewModel.toggleAspectRatio() }
                            .testTag("editor_ratio_toggle")
                    ) {
                        Text(
                            text = project.aspectRatio.label,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = KineYellow,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    // Iconic KineMaster square-arrow Export button
                    Surface(
                        color = CinemaCrimson,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { viewModel.openExport() }
                            .testTag("editor_export_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = "Export video", tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Export", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                HorizontalDivider(color = StudioDivider)

                // Stage Row: Slim Left KineMaster Rail + Preview Monitor
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(if (expandTimeline) 0.42f else 1f)
                        .background(StudioBg)
                ) {
                    KineLeftRail(
                        canUndo = state.canUndo,
                        canRedo = state.canRedo,
                        hasSelection = hasSelection,
                        canKeyframe = canKeyframe,
                        expanded = expandTimeline,
                        ratioLabel = null,
                        onBack = null,
                        onUndo = { viewModel.undo() },
                        onRedo = { viewModel.redo() },
                        onCaptureFrame = { viewModel.captureCurrentFrame() },
                        onAddKeyframe = { viewModel.addKeyframeForSelectedLayer() },
                        onRotateEditor = toggleOrientation,
                        onToggleRatio = { viewModel.toggleAspectRatio() },
                        onToggleExpand = { expandTimeline = !expandTimeline },
                        onDelete = { viewModel.deleteSelectedItem() }
                    )

                    StudioPreviewCanvas(
                        project = project,
                        previewBitmap = state.previewBitmap,
                        selectedItem = state.selectedItem,
                        currentTimeMs = state.currentTimeMs,
                        isPlaying = state.isPlaying,
                        isImporting = state.isImportingMedia,
                        isDrawingMode = isDrawingMode,
                        drawingColorHex = state.drawingColorHex,
                        drawingBrushWidth = state.drawingBrushWidth,
                        activeStrokePoints = state.activeStrokePoints,
                        onAddMedia = openMainPicker,
                        onSelectLayer = { viewModel.selectItem(it) },
                        onDeleteSelectedLayer = { viewModel.deleteSelectedItem() },
                        onDragLayer = viewModel::moveSelectedLayerOnCanvas,
                        onTransformLayer = viewModel::scaleSelectedLayerOnCanvas,
                        onGestureEnd = { viewModel.finishLayerCanvasGesture() },
                        onDrawStart = viewModel::startHandwritingStroke,
                        onDrawPoint = viewModel::appendHandwritingPoint,
                        onDrawEnd = viewModel::finishHandwritingStroke,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }

                // Signature KineMaster Media Wheel / Properties Deck
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(176.dp)
                        .background(StudioSurface)
                        .border(width = 1.dp, color = StudioDivider)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (hasSelection) {
                        KinePropertiesGrid(
                            selectedItem = state.selectedItem,
                            activePanel = state.activePanel,
                            onDeselect = {
                                viewModel.closePanel()
                                viewModel.selectItem(SelectedTrackItem.None)
                            },
                            onOpenPanel = { viewModel.setActivePanel(it) },
                            onSplit = { viewModel.splitAtPlayhead() },
                            onDuplicate = { viewModel.duplicateSelectedItem() },
                            onDelete = { viewModel.deleteSelectedItem() },
                            onChromaQuickOpen = openChromaQuick,
                            onMoveClip = { dir -> viewModel.moveSelectedClip(dir) },
                            onAddKeyframe = { viewModel.addKeyframeForSelectedLayer() },
                            onReverseClip = { viewModel.reverseSelectedClip() },
                            onFlipSticker = { viewModel.updateSelectedSticker { it.copy(flipH = !it.flipH) } },
                            isMainClipReversed = selectedMainClip?.isReversed == true,
                            isMainClipChromaEnabled = selectedMainClip?.chromaKey?.enabled == true,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        // Left mini quick-controls beside the wheel
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(end = 10.dp),
                            verticalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF0E2B1D))
                                    .border(1.dp, Color(0xFF22C55E).copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                    .clickable(onClick = openChromaQuick)
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("quick_chroma_key_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Chroma Key", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF86EFAC))
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(onClick = { viewModel.jumpToStart() }) {
                                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Start", tint = StudioTextSecondary)
                                }
                                IconButton(onClick = { viewModel.togglePlayback() }, modifier = Modifier.testTag("editor_play_pause_button")) {
                                    Icon(
                                        imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = if (state.isPlaying) "Pause" else "Play",
                                        tint = KineYellow
                                    )
                                }
                                IconButton(onClick = { viewModel.jumpToEnd() }) {
                                    Icon(Icons.Rounded.SkipNext, contentDescription = "End", tint = StudioTextSecondary)
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Total ${formatShortDuration(project.totalDurationMs)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = StudioTextSecondary
                                )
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
                                    Icon(Icons.Rounded.ZoomIn, contentDescription = "Zoom timeline", tint = ChromaTeal, modifier = Modifier.size(20.dp))
                                }
                            }
                        }

                        // THE ICONIC KINEMASTER CIRCULAR MEDIA WHEEL
                        KineMediaWheel(
                            isPlaying = state.isPlaying,
                            isRecording = state.isRecordingVoice,
                            showLayerMenu = showLayerMenu,
                            wheelSize = 162.dp,
                            onMediaClick = openMainPicker,
                            onLayerClick = { showLayerMenu = !showLayerMenu },
                            onAudioClick = { showLayerMenu = false; viewModel.setActivePanel(EditorPanel.MUSIC_LIBRARY) },
                            onRecClick = triggerRec,
                            onCenterPlayClick = {
                                if (state.isRecordingVoice) viewModel.stopVoiceRecording()
                                else viewModel.togglePlayback()
                            },
                            onLayerOverlayMedia = openOverlayPicker,
                            onLayerChromaKey = openChromaQuick,
                            onLayerEffect = { showLayerMenu = false; viewModel.addEffectLayer() },
                            onLayerHandwriting = { showLayerMenu = false; viewModel.openHandwritingPanel() },
                            onLayerText = { showLayerMenu = false; viewModel.addTextLayer() },
                            onLayerSticker = { showLayerMenu = false; viewModel.setActivePanel(EditorPanel.STICKER_PICK) }
                        )
                    }
                }
            }

            // Contextual Inspector Drawer (Chroma Key w/ Show Mask, Filter, Speed, Trim, Transition, Text, Voiceover)
            AnimatedVisibility(visible = state.activePanel != EditorPanel.NONE) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = if (isLandscape) 180.dp else 235.dp)
                        .border(width = 1.dp, color = KineYellow.copy(alpha = 0.45f))
                ) {
                    when (state.activePanel) {
                        EditorPanel.CHROMA_KEY -> ChromaKeyPanel(
                            mainClip = selectedMainClip,
                            overlay = selectedOverlay,
                            targetMainClip = chromaTargetMain,
                            onSelectTargetMain = { chromaTargetMain = it },
                            onAddOverlayMedia = openOverlayPicker,
                            onPickBgImage = {
                                chromaBgImagePicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            onClearBgImage = { viewModel.clearMainClipChromaBgImage() },
                            onUpdateMainChroma = { ck ->
                                viewModel.updateSelectedMainClip(recordUndo = false) { it.copy(chromaKey = ck) }
                            },
                            onUpdateMainBgColor = { col ->
                                viewModel.updateSelectedMainClip(recordUndo = false) {
                                    it.copy(
                                        chromaKey = it.chromaKey.copy(enabled = true),
                                        chromaBgColorHex = col,
                                        chromaBgImageUri = null
                                    )
                                }
                            },
                            onUpdateOverlayChroma = { ck ->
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
                            onTrimLeft = { viewModel.trimClipToLeftOfPlayhead() },
                            onTrimRight = { viewModel.trimClipToRightOfPlayhead() },
                            onSplit = { viewModel.splitAtPlayhead() },
                            onFreezeFrame = { viewModel.insertFreezeFrameAtPlayhead() },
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
                            onClose = viewModel::closePanel,
                            onOpenBlendMode = { viewModel.setActivePanel(EditorPanel.BLEND_MODE) },
                            onAddKeyframe = viewModel::addKeyframeForSelectedLayer,
                            onClearKeyframes = viewModel::clearKeyframesForSelectedLayer
                        )
                        EditorPanel.TEXT_EDIT -> TextEditorPanel(
                            layer = selectedText,
                            onUpdateText = viewModel::updateSelectedText,
                            onClose = viewModel::closePanel,
                            onAddKeyframe = viewModel::addKeyframeForSelectedLayer,
                            onClearKeyframes = viewModel::clearKeyframesForSelectedLayer
                        )
                        EditorPanel.STICKER_PICK -> StickerPickerPanel(
                            onPickSticker = viewModel::addSticker,
                            onClose = viewModel::closePanel,
                            onPickBadge = viewModel::addCreatorBadge
                        )
                        EditorPanel.STICKER_EDIT -> StickerEditPanel(
                            sticker = selectedSticker,
                            onUpdateSticker = viewModel::updateSelectedSticker,
                            onAddKeyframe = viewModel::addKeyframeForSelectedLayer,
                            onClearKeyframes = viewModel::clearKeyframesForSelectedLayer,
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
                        EditorPanel.EFFECT_EDIT -> EffectEditPanel(
                            effect = selectedEffect,
                            onUpdateEffect = viewModel::updateSelectedEffect,
                            onClose = viewModel::closePanel
                        )
                        EditorPanel.HANDWRITING -> HandwritingPanel(
                            colorHex = state.drawingColorHex,
                            brushWidth = state.drawingBrushWidth,
                            strokeCount = project.handwriting.size,
                            onBrushChange = { col, w -> viewModel.setHandwritingBrush(col, w) },
                            onUndoStroke = viewModel::undoLastHandwritingStroke,
                            onClearAll = viewModel::clearAllHandwriting,
                            onClose = viewModel::closePanel
                        )
                        EditorPanel.BLEND_MODE -> BlendModePanel(
                            overlay = selectedOverlay,
                            onUpdateOverlay = { fn -> viewModel.updateSelectedOverlay(false, fn) },
                            onClose = viewModel::closePanel
                        )
                        EditorPanel.PAN_ZOOM -> PanZoomPanel(
                            clip = selectedMainClip,
                            onUpdateClip = { fn -> viewModel.updateSelectedMainClip(false, fn) },
                            onClose = viewModel::closePanel
                        )
                        EditorPanel.MUSIC_LIBRARY -> MusicLibraryPanel(
                            previewingId = state.previewingMusicId,
                            busyId = state.busyMusicId,
                            onTogglePreview = viewModel::togglePreviewRoyaltyFreeTrack,
                            onAddTrack = viewModel::addRoyaltyFreeTrack,
                            onPickDeviceAudio = {
                                viewModel.stopMusicPreview()
                                audioPicker.launch("audio/*")
                            },
                            onClose = {
                                viewModel.stopMusicPreview()
                                viewModel.closePanel()
                            }
                        )
                        EditorPanel.NONE -> Unit
                    }
                }
            }

            // Full-Width KineMaster Multi-Track Timeline
            MultiTrackTimeline(
                project = project,
                currentTimeMs = state.currentTimeMs,
                isPlaying = state.isPlaying,
                zoom = state.timelineZoom,
                selectedItem = state.selectedItem,
                filmstrips = state.filmstrips,
                onSeek = viewModel::seekTo,
                onSelectItem = { item ->
                    showLayerMenu = false
                    viewModel.selectItem(item)
                },
                onOpenTransitionForClip = { clipId ->
                    showLayerMenu = false
                    viewModel.selectItem(SelectedTrackItem.MainClip(clipId), EditorPanel.TRANSITION)
                },
                onTrimClip = { clipId, isStart, deltaMs ->
                    viewModel.trimMainClipByHandle(clipId, isStart, deltaMs)
                },
                onTrimLayer = viewModel::trimLayerByHandle,
                onAddMainMedia = openMainPicker,
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        when {
                            isLandscape -> Modifier.weight(if (expandTimeline) 0.58f else 0.42f)
                            expandTimeline -> Modifier.height(270.dp)
                            else -> Modifier.height(190.dp)
                        }
                    )
            )
        }
    }

    if (state.isReversing) {
        AlertDialog(
            onDismissRequest = {},
            containerColor = StudioSurface,
            title = {
                Text(
                    text = "Reversing Video",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = state.reverseStage.ifBlank { "Processing frames..." },
                        style = MaterialTheme.typography.bodySmall,
                        color = StudioTextSecondary
                    )
                    LinearProgressIndicator(
                        progress = { state.reverseProgress.coerceIn(0f, 1f) },
                        color = KineYellow,
                        trackColor = StudioCard,
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                    )
                    Text(
                        text = "${(state.reverseProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = KineYellow
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.cancelReverse() }) {
                    Text("Cancel", color = CinemaCrimson, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun KineLeftRail(
    canUndo: Boolean,
    canRedo: Boolean,
    hasSelection: Boolean,
    canKeyframe: Boolean,
    expanded: Boolean,
    ratioLabel: String?,
    onBack: (() -> Unit)?,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onCaptureFrame: () -> Unit,
    onAddKeyframe: () -> Unit,
    onRotateEditor: () -> Unit,
    onToggleRatio: () -> Unit,
    onToggleExpand: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(48.dp)
            .fillMaxHeight()
            .background(StudioSurface)
            .border(width = 1.dp, color = StudioDivider)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        if (onBack != null) {
            RailIconBtn(Icons.AutoMirrored.Rounded.ArrowBack, "Back", Color.White, onClick = onBack)
        }
        RailIconBtn(Icons.AutoMirrored.Rounded.Undo, "Undo", if (canUndo) Color.White else StudioTextSecondary.copy(alpha = 0.35f), enabled = canUndo, onClick = onUndo)
        RailIconBtn(Icons.AutoMirrored.Rounded.Redo, "Redo", if (canRedo) Color.White else StudioTextSecondary.copy(alpha = 0.35f), enabled = canRedo, onClick = onRedo)
        RailIconBtn(Icons.Rounded.CameraAlt, "Capture frame", ChromaTeal, onClick = onCaptureFrame)
        if (canKeyframe) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onAddKeyframe),
                contentAlignment = Alignment.Center
            ) {
                Text("◆+", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = KineYellow)
            }
        }
        RailIconBtn(Icons.Rounded.ScreenRotation, "Rotate editor", StudioTextSecondary, onClick = onRotateEditor)
        if (ratioLabel != null) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable(onClick = onToggleRatio),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = ratioLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 10.sp),
                    color = KineYellow
                )
            }
        }
        RailIconBtn(
            if (expanded) Icons.Rounded.UnfoldLess else Icons.Rounded.UnfoldMore,
            "Expand timeline",
            if (expanded) KineYellow else StudioTextSecondary,
            onClick = onToggleExpand
        )
        if (hasSelection) {
            RailIconBtn(Icons.Rounded.DeleteOutline, "Delete selected", CinemaCrimson, onClick = onDelete)
        }
    }
}

@Composable
private fun RailIconBtn(
    icon: ImageVector,
    description: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(20.dp))
    }
}
