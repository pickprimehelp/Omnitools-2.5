package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.media.MediaPlayer
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.analytics.AnalyticsLogger
import com.example.data.ProjectRepository
import com.example.engine.FrameCompositor
import com.example.engine.MediaInspector
import com.example.engine.RoyaltyFreeMusicLibrary
import com.example.engine.RoyaltyFreeTrack
import com.example.engine.VideoExportEngine
import com.example.engine.VideoReverseEngine
import com.example.engine.VoiceoverRecorder
import com.example.model.AspectRatioMode
import com.example.model.AudioTrack
import com.example.model.ChromaKeySettings
import com.example.model.DrawPoint
import com.example.model.EditorPanel
import com.example.model.EffectLayer
import com.example.model.EffectType
import com.example.model.ExportSettings
import com.example.model.ExportState
import com.example.model.HandwritingStroke
import com.example.model.LayerKeyframe
import com.example.model.MediaKind
import com.example.model.OverlayLayer
import com.example.model.SelectedTrackItem
import com.example.model.StickerLayer
import com.example.model.TextAnimation
import com.example.model.TextFontStyle
import com.example.model.TextLayer
import com.example.model.TransitionType
import com.example.model.VideoClip
import com.example.model.VideoFilterPreset
import com.example.model.VideoProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicLong

enum class StudioDestination { HOME, EDITOR, EXPORT, SEO_TOOLS, ALL_TOOLS }

data class StudioUiState(
    val destination: StudioDestination = StudioDestination.HOME,
    val projects: List<VideoProject> = emptyList(),
    val activeProject: VideoProject? = null,
    val currentTimeMs: Long = 0L,
    val isPlaying: Boolean = false,
    val selectedItem: SelectedTrackItem = SelectedTrackItem.None,
    val activePanel: EditorPanel = EditorPanel.NONE,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val timelineZoom: Float = 1f, // 0.6f..2.5f
    val previewBitmap: Bitmap? = null,
    val filmstrips: Map<String, List<Bitmap>> = emptyMap(),
    val isImportingMedia: Boolean = false,
    val exportSettings: ExportSettings = ExportSettings(),
    val exportState: ExportState = ExportState.Idle,
    val watermarkUnlocked: Boolean = false,
    val isRecordingVoice: Boolean = false,
    val voiceAmplitude: Float = 0f,
    val voiceElapsedMs: Long = 0L,
    val drawingColorHex: Int = 0xFFFF403A.toInt(),
    val drawingBrushWidth: Float = 12f,
    val activeStrokePoints: List<DrawPoint> = emptyList(),
    val isReversing: Boolean = false,
    val reverseProgress: Float = 0f,
    val reverseStage: String = "",
    val previewingMusicId: String? = null,
    val busyMusicId: String? = null,
    val statusMessage: String? = null
)

class VideoEditorViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = ProjectRepository(appContext)
    private val voiceRecorder = VoiceoverRecorder(appContext)

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()

    private var playbackJob: Job? = null
    private var previewRenderJob: Job? = null
    private var exportJob: Job? = null
    private var reverseJob: Job? = null
    private var voicePollJob: Job? = null
    private var saveJob: Job? = null

    private val previewExecutor = Executors.newSingleThreadExecutor { r ->
        Thread(r, "yt-preview-render").apply { isDaemon = true }
    }
    private val previewDispatcher = previewExecutor.asCoroutineDispatcher()
    private val previewRenderSeq = AtomicLong(0L)
    @Volatile private var isCleared = false

    private var previewCompositor: FrameCompositor? = null
    private val activeAudioPlayers = HashMap<String, MediaPlayer>()
    private val preparingAudioKeys = HashSet<String>()
    private val failedAudioKeys = HashSet<String>()
    private var playbackSessionId = 0L
    private var musicPreviewPlayer: MediaPlayer? = null
    private var musicPreviewJob: Job? = null
    private var musicPreviewSessionId = 0L
    private var lastThrottledRenderWallMs: Long = 0L

    init {
        viewModelScope.launch {
            val saved = repository.loadProjects()
            _uiState.update { it.copy(projects = saved) }
        }
    }

    override fun onCleared() {
        isCleared = true
        stopPlayback()
        stopMusicPreview()
        reverseJob?.cancel()
        exportJob?.cancel()
        previewRenderJob?.cancel()
        voicePollJob?.cancel()
        voiceRecorder.cancel()
        releaseAudioPlayers()
        runCatching {
            previewExecutor.execute {
                runCatching { previewCompositor?.release() }
                previewCompositor = null
            }
            previewExecutor.shutdown()
        }
        super.onCleared()
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun showToastStatus(msg: String) {
        _uiState.update { it.copy(statusMessage = msg) }
    }

    // ---------- Navigation & Projects ----------

    fun createNewProject(title: String, aspectRatio: AspectRatioMode) {
        val project = VideoProject(
            title = title.trim().ifBlank { "Studio Project" },
            aspectRatio = aspectRatio
        )
        undoStack.clear()
        redoStack.clear()
        val updatedList = listOf(project) + _uiState.value.projects
        _uiState.update {
            it.copy(
                projects = updatedList,
                activeProject = project,
                destination = StudioDestination.EDITOR,
                currentTimeMs = 0L,
                isPlaying = false,
                selectedItem = SelectedTrackItem.None,
                activePanel = EditorPanel.NONE,
                canUndo = false,
                canRedo = false,
                exportSettings = ExportSettings(removeWatermark = false),
                exportState = ExportState.Idle,
                watermarkUnlocked = false,
                previewBitmap = null
            )
        }
        persistProjectsSoon(updatedList)
        AnalyticsLogger.logProjectCreated(appContext, aspectRatio.label)
        requestPreviewFrame()
    }

    fun openProject(project: VideoProject) {
        stopPlayback()
        undoStack.clear()
        redoStack.clear()
        failedAudioKeys.clear()
        _uiState.update {
            it.copy(
                activeProject = project,
                destination = StudioDestination.EDITOR,
                currentTimeMs = 0L,
                isPlaying = false,
                selectedItem = project.mainClips.firstOrNull()?.let { c -> SelectedTrackItem.MainClip(c.id) }
                    ?: SelectedTrackItem.None,
                activePanel = EditorPanel.NONE,
                canUndo = false,
                canRedo = false,
                exportSettings = ExportSettings(removeWatermark = false),
                exportState = ExportState.Idle,
                watermarkUnlocked = false,
                previewBitmap = null
            )
        }
        loadFilmstripsForProject(project)
        requestPreviewFrame()
    }

    fun deleteProject(projectId: String) {
        val updated = _uiState.value.projects.filterNot { it.id == projectId }
        _uiState.update { it.copy(projects = updated) }
        persistProjectsSoon(updated)
        runCatching { repository.getThumbnailFile(projectId).delete() }
    }

    fun duplicateProject(project: VideoProject) {
        val copy = project.copy(
            id = UUID.randomUUID().toString(),
            title = "${project.title} Copy",
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val updated = listOf(copy) + _uiState.value.projects
        _uiState.update { it.copy(projects = updated) }
        persistProjectsSoon(updated)
        showToastStatus("Project duplicated")
    }

    fun renameProjectById(projectId: String, newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        val updated = _uiState.value.projects.map {
            if (it.id == projectId) it.copy(title = clean, updatedAt = System.currentTimeMillis()) else it
        }
        _uiState.update {
            it.copy(
                projects = updated,
                activeProject = if (it.activeProject?.id == projectId) it.activeProject.copy(title = clean) else it.activeProject
            )
        }
        persistProjectsSoon(updated)
        showToastStatus("Project renamed")
    }

    fun goHome() {
        stopPlayback()
        cancelVoiceRecording()
        saveActiveProjectThumbnail()
        _uiState.update {
            it.copy(
                destination = StudioDestination.HOME,
                activePanel = EditorPanel.NONE,
                exportState = ExportState.Idle
            )
        }
    }

    fun openExport() {
        stopPlayback()
        cancelVoiceRecording()
        val project = _uiState.value.activeProject ?: return
        if (project.mainClips.isEmpty()) {
            showToastStatus("Add at least one video or photo first")
            return
        }
        _uiState.update {
            it.copy(
                destination = StudioDestination.EXPORT,
                activePanel = EditorPanel.NONE,
                exportState = ExportState.Idle,
                exportSettings = it.exportSettings.copy(removeWatermark = it.watermarkUnlocked)
            )
        }
    }

    fun backFromExportToEditor() {
        exportJob?.cancel()
        exportJob = null
        _uiState.update {
            it.copy(
                destination = StudioDestination.EDITOR,
                exportState = ExportState.Idle
            )
        }
        requestPreviewFrame()
    }

    fun openSeoTools() {
        stopPlayback()
        stopMusicPreview()
        _uiState.update {
            it.copy(destination = StudioDestination.SEO_TOOLS, activePanel = EditorPanel.NONE)
        }
    }

    fun openAllTools() {
        stopPlayback()
        stopMusicPreview()
        _uiState.update {
            it.copy(destination = StudioDestination.ALL_TOOLS, activePanel = EditorPanel.NONE)
        }
    }

    // ---------- Undo / Redo & State Mutator ----------

    private fun updateProject(recordUndo: Boolean = true, transform: (VideoProject) -> VideoProject) {
        val current = _uiState.value.activeProject ?: return
        val next = transform(current).copy(updatedAt = System.currentTimeMillis())
        if (recordUndo && next != current) {
            undoStack.addLast(current)
            if (undoStack.size > 30) undoStack.removeFirst()
            redoStack.clear()
        }
        val list = _uiState.value.projects.map { if (it.id == next.id) next else it }
            .let { mapped -> if (mapped.any { it.id == next.id }) mapped else listOf(next) + mapped }
            .sortedByDescending { it.updatedAt }
        _uiState.update {
            it.copy(
                activeProject = next,
                projects = list,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            )
        }
        persistProjectsSoon(list)
        requestPreviewFrame()
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = _uiState.value.activeProject ?: return
        val prev = undoStack.removeLast()
        redoStack.addLast(current)
        applyRestoredProject(prev)
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = _uiState.value.activeProject ?: return
        val next = redoStack.removeLast()
        undoStack.addLast(current)
        applyRestoredProject(next)
    }

    private fun applyRestoredProject(project: VideoProject) {
        val list = _uiState.value.projects.map { if (it.id == project.id) project else it }
        _uiState.update {
            it.copy(
                activeProject = project,
                projects = list,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                currentTimeMs = it.currentTimeMs.coerceAtMost(project.totalDurationMs)
            )
        }
        persistProjectsSoon(list)
        requestPreviewFrame()
    }

    private fun persistProjectsSoon(list: List<VideoProject>) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(350L)
            repository.saveProjects(list)
        }
    }

    fun toggleAspectRatio() {
        val current = _uiState.value.activeProject ?: return
        val nextMode = if (current.aspectRatio == AspectRatioMode.PORTRAIT_9_16) {
            AspectRatioMode.LANDSCAPE_16_9
        } else AspectRatioMode.PORTRAIT_9_16
        updateProject { it.copy(aspectRatio = nextMode) }
        showToastStatus("Canvas switched to ${nextMode.label}")
    }

    fun renameActiveProject(newTitle: String) {
        val clean = newTitle.trim()
        if (clean.isEmpty()) return
        updateProject { it.copy(title = clean) }
    }

    // ---------- Selection & Inspector ----------

    fun selectItem(item: SelectedTrackItem, openPanel: EditorPanel? = null) {
        val prev = _uiState.value.selectedItem
        _uiState.update {
            it.copy(
                selectedItem = item,
                activePanel = openPanel ?: when (item) {
                    is SelectedTrackItem.None -> EditorPanel.NONE
                    is SelectedTrackItem.Overlay -> if (it.activePanel == EditorPanel.CHROMA_KEY) EditorPanel.CHROMA_KEY else EditorPanel.OVERLAY_PROPS
                    is SelectedTrackItem.Effect -> EditorPanel.EFFECT_EDIT
                    is SelectedTrackItem.Drawing -> EditorPanel.HANDWRITING
                    is SelectedTrackItem.Text -> EditorPanel.TEXT_EDIT
                    is SelectedTrackItem.Sticker -> EditorPanel.STICKER_EDIT
                    is SelectedTrackItem.Audio -> EditorPanel.VOLUME
                    else -> it.activePanel
                }
            )
        }
        if (prev is SelectedTrackItem.Sticker || item is SelectedTrackItem.Sticker) {
            requestPreviewFrame()
        }
    }

    fun setActivePanel(panel: EditorPanel) {
        val next = if (_uiState.value.activePanel == panel) EditorPanel.NONE else panel
        if (_uiState.value.activePanel == EditorPanel.MUSIC_LIBRARY && next != EditorPanel.MUSIC_LIBRARY) {
            stopMusicPreview()
        }
        _uiState.update { it.copy(activePanel = next) }
    }

    fun closePanel() {
        if (_uiState.value.activePanel == EditorPanel.MUSIC_LIBRARY) {
            stopMusicPreview()
        }
        _uiState.update { it.copy(activePanel = EditorPanel.NONE) }
    }

    fun setTimelineZoom(zoom: Float) {
        _uiState.update { it.copy(timelineZoom = zoom.coerceIn(0.6f, 2.5f)) }
    }

    // ---------- Media Import ----------

    fun addMainMedia(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingMedia = true) }
            try {
                val newClips = mutableListOf<VideoClip>()
                for (uri in uris) {
                    runCatching {
                        val mime = runCatching { appContext.contentResolver.getType(uri).orEmpty() }.getOrDefault("")
                        val isVideo = mime.startsWith("video/")
                        val kind = if (isVideo) MediaKind.VIDEO else MediaKind.IMAGE
                        val (localUri, name) = repository.importMediaToAppStorage(uri, if (isVideo) "mp4" else "jpg")
                        val info = MediaInspector.inspect(appContext, localUri, kind)
                        VideoClip(
                            uriString = localUri,
                            kind = kind,
                            label = name,
                            originalDurationMs = info.durationMs,
                            trimStartMs = 0L,
                            trimEndMs = info.durationMs
                        ) to kind
                    }.onSuccess { (clip, kind) ->
                        newClips += clip
                        AnalyticsLogger.logMediaAdded(appContext, kind.name, isOverlay = false)
                    }
                }
                if (newClips.isNotEmpty()) {
                    updateProject { p -> p.copy(mainClips = p.mainClips + newClips) }
                    _uiState.update {
                        it.copy(selectedItem = SelectedTrackItem.MainClip(newClips.first().id))
                    }
                    newClips.forEach { loadFilmstrip(it) }
                    saveActiveProjectThumbnail()
                } else {
                    showToastStatus("Could not import selected media")
                }
            } finally {
                _uiState.update { it.copy(isImportingMedia = false) }
            }
        }
    }

    fun addOverlayMedia(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingMedia = true) }
            try {
                val mime = runCatching { appContext.contentResolver.getType(uri).orEmpty() }.getOrDefault("")
                val isVideo = mime.startsWith("video/")
                val kind = if (isVideo) MediaKind.VIDEO else MediaKind.IMAGE
                val (localUri, name) = repository.importMediaToAppStorage(uri, if (isVideo) "mp4" else "jpg")
                val info = MediaInspector.inspect(appContext, localUri, kind)
                val startAt = _uiState.value.currentTimeMs
                val projectDur = _uiState.value.activeProject?.mainDurationMs?.coerceAtLeast(5000L) ?: 5000L
                val dur = info.durationMs.coerceAtMost(projectDur.coerceAtLeast(info.durationMs))
                val safeStart = startAt.coerceAtLeast(0L)
                val safeEnd = (safeStart + dur.coerceAtLeast(1500L)).coerceAtLeast(safeStart + 500L)
                val overlay = OverlayLayer(
                    uriString = localUri,
                    kind = kind,
                    label = name,
                    startMs = safeStart,
                    endMs = safeEnd,
                    sourceTrimStartMs = 0L,
                    sourceDurationMs = info.durationMs.coerceAtLeast(500L),
                    chromaKey = ChromaKeySettings(enabled = false)
                )
                updateProject { p -> p.copy(overlays = p.overlays + overlay) }
                _uiState.update {
                    it.copy(
                        selectedItem = SelectedTrackItem.Overlay(overlay.id),
                        activePanel = if (kind == MediaKind.VIDEO) EditorPanel.CHROMA_KEY else EditorPanel.OVERLAY_PROPS
                    )
                }
                requestPreviewFrame()
                AnalyticsLogger.logMediaAdded(appContext, kind.name, isOverlay = true)
                showToastStatus(
                    if (kind == MediaKind.VIDEO) "Overlay added — enable Chroma Key below!"
                    else "Photo layer added — drag or resize on screen!"
                )
            } catch (_: Throwable) {
                showToastStatus("Could not add media layer")
            } finally {
                _uiState.update { it.copy(isImportingMedia = false) }
            }
        }
    }

    fun addAudioTrack(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingMedia = true) }
            try {
                val (localUri, name) = repository.importMediaToAppStorage(uri, "mp3")
                val dur = MediaInspector.inspectAudioDurationMs(appContext, localUri)
                val startAt = _uiState.value.currentTimeMs
                val maxDur = _uiState.value.activeProject?.mainDurationMs?.takeIf { it > 1000L } ?: dur
                val track = AudioTrack(
                    uriString = localUri,
                    label = name,
                    isVoiceover = false,
                    startMs = startAt,
                    endMs = startAt + dur.coerceAtMost(maxDur.coerceAtLeast(5000L)),
                    sourceStartMs = 0L,
                    sourceDurationMs = dur,
                    volume = 0.7f
                )
                updateProject { p -> p.copy(audioTracks = p.audioTracks + track) }
                _uiState.update {
                    it.copy(
                        selectedItem = SelectedTrackItem.Audio(track.id),
                        activePanel = EditorPanel.VOLUME
                    )
                }
                showToastStatus("Audio track added")
            } catch (_: Throwable) {
                showToastStatus("Could not import audio track")
            } finally {
                _uiState.update { it.copy(isImportingMedia = false) }
            }
        }
    }

    // ---------- Royalty-Free Music & SFX Library ----------

    fun togglePreviewRoyaltyFreeTrack(track: RoyaltyFreeTrack) {
        if (_uiState.value.previewingMusicId == track.id) {
            stopMusicPreview()
            return
        }
        stopPlayback()
        stopMusicPreview()
        val session = ++musicPreviewSessionId
        musicPreviewJob = viewModelScope.launch {
            _uiState.update { it.copy(busyMusicId = track.id) }
            val result = runCatching { RoyaltyFreeMusicLibrary.getOrGenerateTrackFile(appContext, track) }
            if (isCleared || session != musicPreviewSessionId) return@launch
            _uiState.update { it.copy(busyMusicId = null) }
            val file = result.getOrNull() ?: run {
                showToastStatus("Could not preview track")
                return@launch
            }
            val prepared = withContext(Dispatchers.IO) {
                var mp: MediaPlayer? = null
                runCatching {
                    mp = MediaPlayer().apply {
                        setOnErrorListener { _, _, _ -> true }
                        setDataSource(file.absolutePath)
                        prepare()
                    }
                    mp
                }.onFailure {
                    runCatching { mp?.release() }
                }.getOrNull()
            }
            if (prepared == null) {
                if (session == musicPreviewSessionId) showToastStatus("Audio preview failed")
                return@launch
            }
            if (isCleared || session != musicPreviewSessionId) {
                runCatching { prepared.release() }
                return@launch
            }
            runCatching {
                prepared.setOnCompletionListener {
                    if (session == musicPreviewSessionId) stopMusicPreview()
                }
                prepared.start()
                musicPreviewPlayer = prepared
                _uiState.update { it.copy(previewingMusicId = track.id) }
            }.onFailure {
                runCatching { prepared.release() }
                showToastStatus("Audio preview failed")
            }
        }
    }

    fun stopMusicPreview() {
        musicPreviewSessionId++
        musicPreviewJob?.cancel()
        musicPreviewJob = null
        val mp = musicPreviewPlayer
        musicPreviewPlayer = null
        if (mp != null) {
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
        _uiState.update { it.copy(previewingMusicId = null, busyMusicId = null) }
    }

    fun addRoyaltyFreeTrack(track: RoyaltyFreeTrack) {
        stopMusicPreview()
        viewModelScope.launch {
            _uiState.update { it.copy(busyMusicId = track.id) }
            val result = runCatching { RoyaltyFreeMusicLibrary.getOrGenerateTrackFile(appContext, track) }
            _uiState.update { it.copy(busyMusicId = null) }
            val file = result.getOrNull() ?: run {
                showToastStatus("Could not add music track")
                return@launch
            }
            val uriStr = RoyaltyFreeMusicLibrary.uriForFile(file)
            val durMs = MediaInspector.inspectAudioDurationMs(appContext, uriStr)
                .coerceAtLeast(if (track.isSfx) 500L else 2000L)
            val startAt = _uiState.value.currentTimeMs
            val projMain = _uiState.value.activeProject?.mainDurationMs ?: 0L
            val targetDur = if (!track.isSfx && projMain > 1500L) {
                durMs.coerceAtMost(projMain)
            } else durMs
            val audioTrack = AudioTrack(
                uriString = uriStr,
                label = if (track.isSfx) "SFX: ${track.title}" else track.title,
                isVoiceover = false,
                startMs = startAt,
                endMs = startAt + targetDur.coerceAtLeast(500L),
                sourceStartMs = 0L,
                sourceDurationMs = durMs,
                volume = if (track.isSfx) 0.95f else 0.65f
            )
            updateProject { p -> p.copy(audioTracks = p.audioTracks + audioTrack) }
            _uiState.update {
                it.copy(
                    selectedItem = SelectedTrackItem.Audio(audioTrack.id),
                    activePanel = EditorPanel.VOLUME
                )
            }
            showToastStatus("Added '${track.title}' to timeline!")
        }
    }

    // ---------- Voiceover Recording ----------

    fun startVoiceRecording() {
        stopPlayback()
        if (voiceRecorder.startRecording()) {
            _uiState.update { it.copy(isRecordingVoice = true, voiceElapsedMs = 0L, voiceAmplitude = 0f) }
            val t0 = System.currentTimeMillis()
            voicePollJob?.cancel()
            voicePollJob = viewModelScope.launch {
                while (isActive && voiceRecorder.isRecording) {
                    _uiState.update {
                        it.copy(
                            voiceElapsedMs = System.currentTimeMillis() - t0,
                            voiceAmplitude = voiceRecorder.getAmplitudeNormalized()
                        )
                    }
                    delay(80L)
                }
            }
        } else {
            showToastStatus("Could not start microphone recorder")
        }
    }

    fun stopVoiceRecording() {
        voicePollJob?.cancel()
        voicePollJob = null
        val result = voiceRecorder.stopRecording()
        _uiState.update { it.copy(isRecordingVoice = false, voiceAmplitude = 0f, voiceElapsedMs = 0L) }
        if (result != null) {
            val (uriStr, durMs) = result
            val startAt = _uiState.value.currentTimeMs
            val track = AudioTrack(
                uriString = uriStr,
                label = "Voiceover",
                isVoiceover = true,
                startMs = startAt,
                endMs = startAt + durMs,
                sourceStartMs = 0L,
                sourceDurationMs = durMs,
                volume = 1f
            )
            updateProject { p -> p.copy(audioTracks = p.audioTracks + track) }
            _uiState.update {
                it.copy(
                    selectedItem = SelectedTrackItem.Audio(track.id),
                    activePanel = EditorPanel.VOLUME
                )
            }
            showToastStatus("Voiceover saved to timeline")
        }
    }

    fun cancelVoiceRecording() {
        voicePollJob?.cancel()
        voicePollJob = null
        voiceRecorder.cancel()
        _uiState.update { it.copy(isRecordingVoice = false, voiceAmplitude = 0f, voiceElapsedMs = 0L) }
    }

    // ---------- Text & Sticker Actions ----------

    fun addTextLayer(initialText: String = "Your Title") {
        val startAt = _uiState.value.currentTimeMs
        val layer = TextLayer(
            text = initialText,
            startMs = startAt,
            endMs = startAt + 4000L
        )
        updateProject { p -> p.copy(textLayers = p.textLayers + layer) }
        _uiState.update {
            it.copy(
                selectedItem = SelectedTrackItem.Text(layer.id),
                activePanel = EditorPanel.TEXT_EDIT
            )
        }
    }

    fun addCreatorBadge(badgeText: String, bgColorHex: Int, textColorHex: Int) {
        val startAt = _uiState.value.currentTimeMs
        val layer = TextLayer(
            text = badgeText,
            startMs = startAt,
            endMs = startAt + 3500L,
            x = 0.5f,
            y = 0.82f,
            scale = 1.05f,
            textColorHex = textColorHex,
            bgColorHex = bgColorHex,
            strokeWidth = 0f,
            fontStyle = TextFontStyle.BOLD,
            animation = TextAnimation.POP
        )
        updateProject { p -> p.copy(textLayers = p.textLayers + layer) }
        _uiState.update {
            it.copy(
                selectedItem = SelectedTrackItem.Text(layer.id),
                activePanel = EditorPanel.TEXT_EDIT
            )
        }
    }

    fun updateSelectedText(transform: (TextLayer) -> TextLayer) {
        val sel = _uiState.value.selectedItem as? SelectedTrackItem.Text ?: return
        updateProject(recordUndo = false) { p ->
            p.copy(textLayers = p.textLayers.map { if (it.id == sel.id) transform(it) else it })
        }
    }

    fun addSticker(emoji: String) {
        val startAt = _uiState.value.currentTimeMs
        val layer = StickerLayer(
            emoji = emoji,
            startMs = startAt,
            endMs = startAt + 3500L
        )
        updateProject { p -> p.copy(stickers = p.stickers + layer) }
        _uiState.update {
            it.copy(
                selectedItem = SelectedTrackItem.Sticker(layer.id),
                activePanel = EditorPanel.STICKER_EDIT
            )
        }
        showToastStatus("Sticker added — drag/pinch on video or adjust below")
    }

    fun updateSelectedSticker(transform: (StickerLayer) -> StickerLayer) {
        val sel = _uiState.value.selectedItem as? SelectedTrackItem.Sticker ?: return
        updateProject(recordUndo = false) { p ->
            p.copy(stickers = p.stickers.map { if (it.id == sel.id) transform(it) else it })
        }
    }

    fun setMainClipChromaBgImage(uri: Uri) {
        viewModelScope.launch {
            _uiState.update { it.copy(isImportingMedia = true) }
            try {
                val (localUri, _) = repository.importMediaToAppStorage(uri, "jpg")
                updateSelectedMainClip(recordUndo = true) { clip ->
                    clip.copy(
                        chromaKey = clip.chromaKey.copy(enabled = true),
                        chromaBgImageUri = localUri
                    )
                }
                showToastStatus("Background photo applied behind green screen!")
            } catch (_: Throwable) {
                showToastStatus("Could not apply background photo")
            } finally {
                _uiState.update { it.copy(isImportingMedia = false) }
            }
        }
    }

    fun clearMainClipChromaBgImage() {
        updateSelectedMainClip(recordUndo = true) { it.copy(chromaBgImageUri = null) }
        showToastStatus("Background photo removed")
    }

    fun reverseSelectedClip() {
        val project = _uiState.value.activeProject ?: return
        val targetId = (_uiState.value.selectedItem as? SelectedTrackItem.MainClip)?.id
            ?: activeMainClipIdAt(_uiState.value.currentTimeMs)
            ?: project.mainClips.firstOrNull()?.id
            ?: run {
                showToastStatus("Select a video clip to reverse")
                return
            }
        val clip = project.mainClips.find { it.id == targetId } ?: return
        if (clip.kind != MediaKind.VIDEO) {
            showToastStatus("Reverse works on video clips only")
            return
        }

        // Fast instant toggle back to forward original if already reversed
        if (clip.isReversed) {
            val origUri = clip.originalUriString ?: return
            updateProject(recordUndo = true) { p ->
                p.copy(mainClips = p.mainClips.map {
                    if (it.id == clip.id) it.copy(uriString = origUri, isReversed = false) else it
                })
            }
            _uiState.update { it.copy(filmstrips = it.filmstrips - clip.id) }
            _uiState.value.activeProject?.mainClips?.find { it.id == clip.id }?.let { loadFilmstrip(it) }
            showToastStatus("Restored normal forward playback")
            return
        }

        // Fast instant toggle to cached reversed MP4 if already generated once
        val cachedRev = clip.reversedUriString
        if (!cachedRev.isNullOrBlank() && File(Uri.parse(cachedRev).path ?: "").exists()) {
            updateProject(recordUndo = true) { p ->
                p.copy(mainClips = p.mainClips.map {
                    if (it.id == clip.id) it.copy(uriString = cachedRev, isReversed = true) else it
                })
            }
            _uiState.update { it.copy(filmstrips = it.filmstrips - clip.id) }
            _uiState.value.activeProject?.mainClips?.find { it.id == clip.id }?.let { loadFilmstrip(it) }
            showToastStatus("Video reversed!")
            return
        }

        stopPlayback()
        reverseJob?.cancel()
        reverseJob = viewModelScope.launch {
            _uiState.update { it.copy(isReversing = true, reverseProgress = 0.02f, reverseStage = "Preparing reverse engine...") }
            val result = VideoReverseEngine.reverseClip(
                context = appContext,
                clip = clip,
                onProgress = { pct, stage ->
                    _uiState.update { it.copy(reverseProgress = pct, reverseStage = stage) }
                }
            )
            when (result) {
                is VideoReverseEngine.ReverseResult.Success -> {
                    val orig = clip.originalUriString ?: clip.uriString
                    updateProject(recordUndo = true) { p ->
                        p.copy(mainClips = p.mainClips.map {
                            if (it.id == clip.id) it.copy(
                                uriString = result.reversedUriString,
                                originalUriString = orig,
                                reversedUriString = result.reversedUriString,
                                isReversed = true,
                                originalDurationMs = result.durationMs,
                                trimStartMs = 0L,
                                trimEndMs = result.durationMs
                            ) else it
                        })
                    }
                    _uiState.update {
                        it.copy(
                            isReversing = false,
                            reverseProgress = 0f,
                            reverseStage = "",
                            filmstrips = it.filmstrips - clip.id
                        )
                    }
                    _uiState.value.activeProject?.mainClips?.find { it.id == clip.id }?.let { loadFilmstrip(it) }
                    showToastStatus("Video reversed successfully!")
                }
                is VideoReverseEngine.ReverseResult.Error -> {
                    _uiState.update { it.copy(isReversing = false, reverseProgress = 0f, reverseStage = "") }
                    showToastStatus(result.message)
                }
            }
        }
    }

    fun cancelReverse() {
        reverseJob?.cancel()
        reverseJob = null
        _uiState.update { it.copy(isReversing = false, reverseProgress = 0f, reverseStage = "", statusMessage = "Reverse cancelled") }
    }

    // ---------- FX Effect & Handwriting Actions ----------

    fun addEffectLayer(type: EffectType = EffectType.BLUR) {
        val startAt = _uiState.value.currentTimeMs
        val layer = EffectLayer(
            type = type,
            startMs = startAt,
            endMs = startAt + 4000L
        )
        updateProject { p -> p.copy(effects = p.effects + layer) }
        _uiState.update {
            it.copy(
                selectedItem = SelectedTrackItem.Effect(layer.id),
                activePanel = EditorPanel.EFFECT_EDIT
            )
        }
        showToastStatus("${type.label} FX added — drag on preview to position")
    }

    fun updateSelectedEffect(transform: (EffectLayer) -> EffectLayer) {
        val sel = _uiState.value.selectedItem as? SelectedTrackItem.Effect ?: return
        updateProject(recordUndo = false) { p ->
            p.copy(effects = p.effects.map { if (it.id == sel.id) transform(it) else it })
        }
    }

    fun openHandwritingPanel() {
        _uiState.update {
            it.copy(
                activePanel = EditorPanel.HANDWRITING,
                selectedItem = SelectedTrackItem.None,
                activeStrokePoints = emptyList()
            )
        }
    }

    fun setHandwritingBrush(colorHex: Int? = null, width: Float? = null) {
        _uiState.update {
            it.copy(
                drawingColorHex = colorHex ?: it.drawingColorHex,
                drawingBrushWidth = width?.coerceIn(4f, 36f) ?: it.drawingBrushWidth
            )
        }
    }

    fun startHandwritingStroke(normX: Float, normY: Float) {
        val pt = DrawPoint(normX.coerceIn(0f, 1f), normY.coerceIn(0f, 1f))
        _uiState.update { it.copy(activeStrokePoints = listOf(pt)) }
    }

    fun appendHandwritingPoint(normX: Float, normY: Float) {
        val pt = DrawPoint(normX.coerceIn(0f, 1f), normY.coerceIn(0f, 1f))
        _uiState.update { state ->
            if (state.activeStrokePoints.size >= 400) state
            else state.copy(activeStrokePoints = state.activeStrokePoints + pt)
        }
    }

    fun finishHandwritingStroke() {
        val pts = _uiState.value.activeStrokePoints
        _uiState.update { it.copy(activeStrokePoints = emptyList()) }
        if (pts.size < 2) return
        val startAt = _uiState.value.currentTimeMs
        val dur = 4000L
        val stroke = HandwritingStroke(
            colorHex = _uiState.value.drawingColorHex,
            brushWidth = _uiState.value.drawingBrushWidth,
            points = pts,
            startMs = startAt,
            endMs = startAt + dur
        )
        updateProject(recordUndo = true) { p -> p.copy(handwriting = p.handwriting + stroke) }
    }

    fun undoLastHandwritingStroke() {
        val project = _uiState.value.activeProject ?: return
        if (project.handwriting.isEmpty()) return
        updateProject(recordUndo = true) { p -> p.copy(handwriting = p.handwriting.dropLast(1)) }
    }

    fun clearAllHandwriting() {
        val project = _uiState.value.activeProject ?: return
        if (project.handwriting.isEmpty()) return
        updateProject(recordUndo = true) { p -> p.copy(handwriting = emptyList()) }
        showToastStatus("Handwriting cleared")
    }

    private fun updateKeyframesIfPresent(
        keyframes: List<LayerKeyframe>,
        localOffsetMs: Long,
        newX: Float,
        newY: Float,
        newScale: Float,
        newRot: Float
    ): List<LayerKeyframe> {
        if (keyframes.isEmpty()) return keyframes
        val nearIdx = keyframes.indexOfFirst { kotlin.math.abs(it.offsetMs - localOffsetMs) < 350L }
        val kf = LayerKeyframe(localOffsetMs, newX, newY, newScale, newRot)
        return if (nearIdx >= 0) {
            keyframes.toMutableList().apply { this[nearIdx] = kf }.sortedBy { it.offsetMs }
        } else {
            (keyframes + kf).sortedBy { it.offsetMs }
        }
    }

    private fun schedulePreviewFrameThrottled() {
        val now = System.currentTimeMillis()
        if (now - lastThrottledRenderWallMs >= 65L) {
            lastThrottledRenderWallMs = now
            requestPreviewFrame()
        }
    }

    fun moveSelectedLayerOnCanvas(dxFraction: Float, dyFraction: Float) {
        val sel = _uiState.value.selectedItem
        val t = _uiState.value.currentTimeMs
        val current = _uiState.value.activeProject ?: return
        val next = when (sel) {
            is SelectedTrackItem.Overlay -> current.copy(
                overlays = current.overlays.map {
                    if (it.id != sel.id) it else {
                        val nx = (it.x + dxFraction).coerceIn(0.04f, 0.96f)
                        val ny = (it.y + dyFraction).coerceIn(0.04f, 0.96f)
                        val local = (t - it.startMs).coerceIn(0L, it.durationMs)
                        it.copy(
                            x = nx, y = ny,
                            keyframes = updateKeyframesIfPresent(it.keyframes, local, nx, ny, it.scale, it.rotationDeg)
                        )
                    }
                }
            )
            is SelectedTrackItem.Effect -> current.copy(
                effects = current.effects.map {
                    if (it.id != sel.id) it else it.copy(
                        x = (it.x + dxFraction).coerceIn(0.04f, 0.96f),
                        y = (it.y + dyFraction).coerceIn(0.04f, 0.96f)
                    )
                }
            )
            is SelectedTrackItem.Text -> current.copy(
                textLayers = current.textLayers.map {
                    if (it.id != sel.id) it else {
                        val nx = (it.x + dxFraction).coerceIn(0.04f, 0.96f)
                        val ny = (it.y + dyFraction).coerceIn(0.04f, 0.96f)
                        val local = (t - it.startMs).coerceIn(0L, it.durationMs)
                        it.copy(
                            x = nx, y = ny,
                            keyframes = updateKeyframesIfPresent(it.keyframes, local, nx, ny, it.scale, it.rotationDeg)
                        )
                    }
                }
            )
            is SelectedTrackItem.Sticker -> current.copy(
                stickers = current.stickers.map {
                    if (it.id != sel.id) it else {
                        val nx = (it.x + dxFraction).coerceIn(0.04f, 0.96f)
                        val ny = (it.y + dyFraction).coerceIn(0.04f, 0.96f)
                        val local = (t - it.startMs).coerceIn(0L, it.durationMs)
                        it.copy(
                            x = nx, y = ny,
                            keyframes = updateKeyframesIfPresent(it.keyframes, local, nx, ny, it.scale, it.rotationDeg)
                        )
                    }
                }
            )
            else -> return
        }
        val list = _uiState.value.projects.map { if (it.id == next.id) next else it }
        _uiState.update { it.copy(activeProject = next, projects = list) }
        persistProjectsSoon(list)
        // Stickers render directly in Compose at 60fps while selected — skip expensive video re-decode!
        if (sel !is SelectedTrackItem.Sticker) {
            schedulePreviewFrameThrottled()
        }
    }

    fun scaleSelectedLayerOnCanvas(zoomMul: Float, rotDelta: Float) {
        val sel = _uiState.value.selectedItem
        val t = _uiState.value.currentTimeMs
        val current = _uiState.value.activeProject ?: return
        val next = when (sel) {
            is SelectedTrackItem.Overlay -> current.copy(
                overlays = current.overlays.map {
                    if (it.id != sel.id) it else {
                        val ns = (it.scale * zoomMul).coerceIn(0.15f, 1.85f)
                        val nr = it.rotationDeg + rotDelta
                        val local = (t - it.startMs).coerceIn(0L, it.durationMs)
                        it.copy(
                            scale = ns, rotationDeg = nr,
                            keyframes = updateKeyframesIfPresent(it.keyframes, local, it.x, it.y, ns, nr)
                        )
                    }
                }
            )
            is SelectedTrackItem.Effect -> current.copy(
                effects = current.effects.map {
                    if (it.id != sel.id) it else it.copy(
                        widthFrac = (it.widthFrac * zoomMul).coerceIn(0.15f, 1f),
                        heightFrac = (it.heightFrac * zoomMul).coerceIn(0.15f, 1f)
                    )
                }
            )
            is SelectedTrackItem.Text -> current.copy(
                textLayers = current.textLayers.map {
                    if (it.id != sel.id) it else {
                        val ns = (it.scale * zoomMul).coerceIn(0.35f, 3.2f)
                        val nr = it.rotationDeg + rotDelta
                        val local = (t - it.startMs).coerceIn(0L, it.durationMs)
                        it.copy(
                            scale = ns, rotationDeg = nr,
                            keyframes = updateKeyframesIfPresent(it.keyframes, local, it.x, it.y, ns, nr)
                        )
                    }
                }
            )
            is SelectedTrackItem.Sticker -> current.copy(
                stickers = current.stickers.map {
                    if (it.id != sel.id) it else {
                        val ns = (it.scale * zoomMul).coerceIn(0.25f, 3.5f)
                        val nr = it.rotationDeg + rotDelta
                        val local = (t - it.startMs).coerceIn(0L, it.durationMs)
                        it.copy(
                            scale = ns, rotationDeg = nr,
                            keyframes = updateKeyframesIfPresent(it.keyframes, local, it.x, it.y, ns, nr)
                        )
                    }
                }
            )
            else -> return
        }
        val list = _uiState.value.projects.map { if (it.id == next.id) next else it }
        _uiState.update { it.copy(activeProject = next, projects = list) }
        persistProjectsSoon(list)
        if (sel !is SelectedTrackItem.Sticker) {
            schedulePreviewFrameThrottled()
        }
    }

    fun finishLayerCanvasGesture() {
        // Flush a crisp full-quality frame after dragging/resizing ends
        requestPreviewFrame()
    }

    // ---------- Clip Editing Actions ----------

    fun updateSelectedMainClip(recordUndo: Boolean = false, transform: (VideoClip) -> VideoClip) {
        val project = _uiState.value.activeProject ?: return
        val targetId = (uiState.value.selectedItem as? SelectedTrackItem.MainClip)?.id
            ?: activeMainClipIdAt(_uiState.value.currentTimeMs)
            ?: project.mainClips.firstOrNull()?.id
            ?: return
        updateProject(recordUndo = recordUndo) { p ->
            p.copy(mainClips = p.mainClips.map { if (it.id == targetId) transform(it) else it })
        }
    }

    fun updateSelectedOverlay(recordUndo: Boolean = false, transform: (OverlayLayer) -> OverlayLayer) {
        val sel = _uiState.value.selectedItem as? SelectedTrackItem.Overlay ?: return
        val oldEnabled = _uiState.value.activeProject?.overlays?.find { it.id == sel.id }?.chromaKey?.enabled
        updateProject(recordUndo = recordUndo) { p ->
            p.copy(overlays = p.overlays.map { if (it.id == sel.id) transform(it) else it })
        }
        val newEnabled = _uiState.value.activeProject?.overlays?.find { it.id == sel.id }?.chromaKey?.enabled
        if (oldEnabled != null && newEnabled != null && oldEnabled != newEnabled) {
            AnalyticsLogger.logChromaKeyToggled(appContext, newEnabled)
        }
    }

    fun updateSelectedAudio(recordUndo: Boolean = false, transform: (AudioTrack) -> AudioTrack) {
        val sel = _uiState.value.selectedItem as? SelectedTrackItem.Audio ?: return
        updateProject(recordUndo = recordUndo) { p ->
            p.copy(audioTracks = p.audioTracks.map { if (it.id == sel.id) transform(it) else it })
        }
    }

    fun splitAtPlayhead() {
        val project = _uiState.value.activeProject ?: return
        val t = _uiState.value.currentTimeMs
        var cursor = 0L
        for ((index, clip) in project.mainClips.withIndex()) {
            val end = cursor + clip.outputDurationMs
            if (t > cursor + 250L && t < end - 250L) {
                val localOut = t - cursor
                val splitSource = (clip.trimStartMs + (localOut * clip.speed).toLong())
                    .coerceIn(clip.trimStartMs + 250L, clip.trimEndMs - 250L)
                val first = clip.copy(trimEndMs = splitSource)
                val second = clip.copy(
                    id = UUID.randomUUID().toString(),
                    trimStartMs = splitSource,
                    transitionIn = TransitionType.NONE
                )
                val mutable = project.mainClips.toMutableList()
                mutable[index] = first
                mutable.add(index + 1, second)
                updateProject { it.copy(mainClips = mutable) }
                _uiState.update { it.copy(selectedItem = SelectedTrackItem.MainClip(second.id)) }
                loadFilmstrip(second)
                showToastStatus("Clip split at playhead")
                return
            }
            cursor = end
        }
        showToastStatus("Move playhead inside a clip to split")
    }

    fun trimClipToLeftOfPlayhead() {
        val project = _uiState.value.activeProject ?: return
        val t = _uiState.value.currentTimeMs
        var cursor = 0L
        for ((index, clip) in project.mainClips.withIndex()) {
            val end = cursor + clip.outputDurationMs
            if (t > cursor + 250L && t < end - 250L) {
                val localOut = t - cursor
                val nextStart = (clip.trimStartMs + (localOut * clip.speed).toLong())
                    .coerceIn(clip.trimStartMs, clip.trimEndMs - 300L)
                val mutable = project.mainClips.toMutableList()
                mutable[index] = clip.copy(trimStartMs = nextStart)
                updateProject { it.copy(mainClips = mutable) }
                _uiState.update { it.copy(currentTimeMs = cursor) }
                showToastStatus("Trimmed left of playhead")
                return
            }
            cursor = end
        }
        showToastStatus("Move playhead inside a clip to trim left")
    }

    fun trimClipToRightOfPlayhead() {
        val project = _uiState.value.activeProject ?: return
        val t = _uiState.value.currentTimeMs
        var cursor = 0L
        for ((index, clip) in project.mainClips.withIndex()) {
            val end = cursor + clip.outputDurationMs
            if (t > cursor + 250L && t < end - 250L) {
                val localOut = t - cursor
                val nextEnd = (clip.trimStartMs + (localOut * clip.speed).toLong())
                    .coerceIn(clip.trimStartMs + 300L, clip.trimEndMs)
                val mutable = project.mainClips.toMutableList()
                mutable[index] = clip.copy(trimEndMs = nextEnd)
                updateProject { it.copy(mainClips = mutable) }
                showToastStatus("Trimmed right of playhead")
                return
            }
            cursor = end
        }
        showToastStatus("Move playhead inside a clip to trim right")
    }

    /**
     * KineMaster "Split and Insert Freeze Frame" — saves the current frame as PNG and inserts it as a 3s clip.
     */
    fun insertFreezeFrameAtPlayhead() {
        val project = _uiState.value.activeProject ?: return
        if (project.mainClips.isEmpty()) return
        val t = _uiState.value.currentTimeMs
        viewModelScope.launch(Dispatchers.IO) {
            val comp = FrameCompositor(appContext, isExport = false)
            try {
                val (w, h) = project.aspectRatio.exportDimensions(com.example.model.ExportResolution.P720)
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                comp.renderFrame(Canvas(bmp), w, h, project, t, showWatermark = false, backingBitmap = bmp)
                val freezeDir = File(appContext.filesDir, "imported_media").apply { mkdirs() }
                val freezeFile = File(freezeDir, "freeze_${System.currentTimeMillis()}.png")
                freezeFile.outputStream().use { bmp.compress(Bitmap.CompressFormat.PNG, 95, it) }
                bmp.recycle()

                val freezeClip = VideoClip(
                    uriString = Uri.fromFile(freezeFile).toString(),
                    kind = MediaKind.IMAGE,
                    label = "Freeze Frame",
                    originalDurationMs = 3000L,
                    trimStartMs = 0L,
                    trimEndMs = 3000L
                )

                var cursor = 0L
                val mutable = project.mainClips.toMutableList()
                var inserted = false
                for ((index, clip) in project.mainClips.withIndex()) {
                    val end = cursor + clip.outputDurationMs
                    if (t > cursor + 250L && t < end - 250L) {
                        val localOut = t - cursor
                        val splitSource = (clip.trimStartMs + (localOut * clip.speed).toLong())
                            .coerceIn(clip.trimStartMs + 250L, clip.trimEndMs - 250L)
                        mutable[index] = clip.copy(trimEndMs = splitSource)
                        mutable.add(index + 1, freezeClip)
                        mutable.add(index + 2, clip.copy(id = UUID.randomUUID().toString(), trimStartMs = splitSource, transitionIn = TransitionType.NONE))
                        inserted = true
                        break
                    } else if (t in cursor..end) {
                        mutable.add(index + 1, freezeClip)
                        inserted = true
                        break
                    }
                    cursor = end
                }
                if (!inserted) mutable.add(freezeClip)

                withContext(Dispatchers.Main) {
                    updateProject { it.copy(mainClips = mutable) }
                    _uiState.update { it.copy(selectedItem = SelectedTrackItem.MainClip(freezeClip.id)) }
                    loadFilmstrip(freezeClip)
                    showToastStatus("Freeze frame inserted!")
                }
            } catch (_: Throwable) {
                showToastStatus("Could not insert freeze frame")
            } finally {
                comp.release()
            }
        }
    }

    fun addKeyframeForSelectedLayer() {
        val sel = _uiState.value.selectedItem
        val t = _uiState.value.currentTimeMs
        updateProject(recordUndo = true) { p ->
            when (sel) {
                is SelectedTrackItem.Overlay -> p.copy(
                    overlays = p.overlays.map { o ->
                        if (o.id != sel.id) o else {
                            val offset = (t - o.startMs).coerceIn(0L, o.durationMs)
                            val kf = LayerKeyframe(offset, o.x, o.y, o.scale, o.rotationDeg)
                            val updated = o.keyframes.filterNot { kotlin.math.abs(it.offsetMs - offset) < 120L } + kf
                            o.copy(keyframes = updated.sortedBy { it.offsetMs })
                        }
                    }
                )
                is SelectedTrackItem.Text -> p.copy(
                    textLayers = p.textLayers.map { tx ->
                        if (tx.id != sel.id) tx else {
                            val offset = (t - tx.startMs).coerceIn(0L, tx.durationMs)
                            val kf = LayerKeyframe(offset, tx.x, tx.y, tx.scale, tx.rotationDeg)
                            val updated = tx.keyframes.filterNot { kotlin.math.abs(it.offsetMs - offset) < 120L } + kf
                            tx.copy(keyframes = updated.sortedBy { it.offsetMs })
                        }
                    }
                )
                is SelectedTrackItem.Sticker -> p.copy(
                    stickers = p.stickers.map { st ->
                        if (st.id != sel.id) st else {
                            val offset = (t - st.startMs).coerceIn(0L, st.durationMs)
                            val kf = LayerKeyframe(offset, st.x, st.y, st.scale, st.rotationDeg)
                            val updated = st.keyframes.filterNot { kotlin.math.abs(it.offsetMs - offset) < 120L } + kf
                            st.copy(keyframes = updated.sortedBy { it.offsetMs })
                        }
                    }
                )
                else -> p
            }
        }
        showToastStatus("Keyframe ◆ added at playhead")
    }

    fun clearKeyframesForSelectedLayer() {
        val sel = _uiState.value.selectedItem
        updateProject(recordUndo = true) { p ->
            when (sel) {
                is SelectedTrackItem.Overlay -> p.copy(
                    overlays = p.overlays.map { if (it.id == sel.id) it.copy(keyframes = emptyList()) else it }
                )
                is SelectedTrackItem.Text -> p.copy(
                    textLayers = p.textLayers.map { if (it.id == sel.id) it.copy(keyframes = emptyList()) else it }
                )
                is SelectedTrackItem.Sticker -> p.copy(
                    stickers = p.stickers.map { if (it.id == sel.id) it.copy(keyframes = emptyList()) else it }
                )
                else -> p
            }
        }
        showToastStatus("Keyframes cleared")
    }

    fun moveSelectedClip(direction: Int) {
        val sel = _uiState.value.selectedItem as? SelectedTrackItem.MainClip ?: return
        val project = _uiState.value.activeProject ?: return
        val idx = project.mainClips.indexOfFirst { it.id == sel.id }
        val target = idx + direction
        if (idx < 0 || target !in project.mainClips.indices) return
        val list = project.mainClips.toMutableList()
        val item = list.removeAt(idx)
        list.add(target, item)
        updateProject { it.copy(mainClips = list) }
    }

    fun duplicateSelectedItem() {
        val sel = _uiState.value.selectedItem
        when (sel) {
            is SelectedTrackItem.MainClip -> {
                val project = _uiState.value.activeProject ?: return
                val idx = project.mainClips.indexOfFirst { it.id == sel.id }
                if (idx < 0) return
                val copy = project.mainClips[idx].copy(id = UUID.randomUUID().toString())
                val list = project.mainClips.toMutableList().apply { add(idx + 1, copy) }
                updateProject { it.copy(mainClips = list) }
                _uiState.update { it.copy(selectedItem = SelectedTrackItem.MainClip(copy.id)) }
                loadFilmstrip(copy)
            }
            is SelectedTrackItem.Overlay -> {
                val p = _uiState.value.activeProject ?: return
                val src = p.overlays.find { it.id == sel.id } ?: return
                val copy = src.copy(id = UUID.randomUUID().toString(), x = (src.x + 0.06f).coerceAtMost(0.9f))
                updateProject { it.copy(overlays = it.overlays + copy) }
            }
            is SelectedTrackItem.Text -> {
                val p = _uiState.value.activeProject ?: return
                val src = p.textLayers.find { it.id == sel.id } ?: return
                val copy = src.copy(id = UUID.randomUUID().toString(), y = (src.y - 0.1f).coerceAtLeast(0.15f))
                updateProject { it.copy(textLayers = it.textLayers + copy) }
            }
            is SelectedTrackItem.Sticker -> {
                val p = _uiState.value.activeProject ?: return
                val src = p.stickers.find { it.id == sel.id } ?: return
                val copy = src.copy(id = UUID.randomUUID().toString(), x = (src.x + 0.08f).coerceAtMost(0.9f))
                updateProject { it.copy(stickers = it.stickers + copy) }
                _uiState.update { it.copy(selectedItem = SelectedTrackItem.Sticker(copy.id)) }
            }
            else -> Unit
        }
    }

    fun trimMainClipByHandle(clipId: String, isStartHandle: Boolean, deltaOutputMs: Long) {
        updateProject(recordUndo = false) { p ->
            p.copy(mainClips = p.mainClips.map { clip ->
                if (clip.id != clipId) clip else {
                    val deltaSourceMs = (deltaOutputMs * clip.speed).toLong()
                    if (isStartHandle) {
                        val nextStart = (clip.trimStartMs + deltaSourceMs)
                            .coerceIn(0L, (clip.trimEndMs - 400L).coerceAtLeast(0L))
                        clip.copy(trimStartMs = nextStart)
                    } else {
                        val nextEnd = (clip.trimEndMs + deltaSourceMs)
                            .coerceIn((clip.trimStartMs + 400L).coerceAtMost(clip.originalDurationMs), clip.originalDurationMs)
                        clip.copy(trimEndMs = nextEnd)
                    }
                }
            })
        }
    }

    fun deleteSelectedItem() {
        val sel = _uiState.value.selectedItem
        if (sel is SelectedTrackItem.None) {
            showToastStatus("Select a clip or layer on the timeline first")
            return
        }
        updateProject { p ->
            when (sel) {
                is SelectedTrackItem.MainClip -> p.copy(mainClips = p.mainClips.filterNot { it.id == sel.id })
                is SelectedTrackItem.Overlay -> p.copy(overlays = p.overlays.filterNot { it.id == sel.id })
                is SelectedTrackItem.Effect -> p.copy(effects = p.effects.filterNot { it.id == sel.id })
                is SelectedTrackItem.Drawing -> p.copy(handwriting = p.handwriting.filterNot { it.id == sel.id })
                is SelectedTrackItem.Text -> p.copy(textLayers = p.textLayers.filterNot { it.id == sel.id })
                is SelectedTrackItem.Sticker -> p.copy(stickers = p.stickers.filterNot { it.id == sel.id })
                is SelectedTrackItem.Audio -> p.copy(audioTracks = p.audioTracks.filterNot { it.id == sel.id })
                SelectedTrackItem.None -> p
            }
        }
        _uiState.update {
            it.copy(
                selectedItem = SelectedTrackItem.None,
                activePanel = EditorPanel.NONE
            )
        }
    }

    fun setOverlayStartEnd(overlayId: String, startMs: Long, endMs: Long) {
        updateProject(recordUndo = false) { p ->
            p.copy(overlays = p.overlays.map {
                if (it.id == overlayId) it.copy(
                    startMs = startMs.coerceAtLeast(0L),
                    endMs = endMs.coerceAtLeast(startMs + 500L)
                ) else it
            })
        }
    }

    fun setTextStartEnd(textId: String, startMs: Long, endMs: Long) {
        updateProject(recordUndo = false) { p ->
            p.copy(textLayers = p.textLayers.map {
                if (it.id == textId) it.copy(
                    startMs = startMs.coerceAtLeast(0L),
                    endMs = endMs.coerceAtLeast(startMs + 500L)
                ) else it
            })
        }
    }

    fun trimLayerByHandle(item: SelectedTrackItem, isStartHandle: Boolean, deltaMs: Long) {
        updateProject(recordUndo = false) { p ->
            when (item) {
                is SelectedTrackItem.Overlay -> p.copy(overlays = p.overlays.map { o ->
                    if (o.id != item.id) o else if (isStartHandle) {
                        o.copy(startMs = (o.startMs + deltaMs).coerceIn(0L, (o.endMs - 400L).coerceAtLeast(0L)))
                    } else {
                        o.copy(endMs = (o.endMs + deltaMs).coerceAtLeast(o.startMs + 400L))
                    }
                })
                is SelectedTrackItem.Text -> p.copy(textLayers = p.textLayers.map { t ->
                    if (t.id != item.id) t else if (isStartHandle) {
                        t.copy(startMs = (t.startMs + deltaMs).coerceIn(0L, (t.endMs - 400L).coerceAtLeast(0L)))
                    } else {
                        t.copy(endMs = (t.endMs + deltaMs).coerceAtLeast(t.startMs + 400L))
                    }
                })
                is SelectedTrackItem.Sticker -> p.copy(stickers = p.stickers.map { s ->
                    if (s.id != item.id) s else if (isStartHandle) {
                        s.copy(startMs = (s.startMs + deltaMs).coerceIn(0L, (s.endMs - 400L).coerceAtLeast(0L)))
                    } else {
                        s.copy(endMs = (s.endMs + deltaMs).coerceAtLeast(s.startMs + 400L))
                    }
                })
                is SelectedTrackItem.Audio -> p.copy(audioTracks = p.audioTracks.map { a ->
                    if (a.id != item.id) a else if (isStartHandle) {
                        a.copy(startMs = (a.startMs + deltaMs).coerceIn(0L, (a.endMs - 400L).coerceAtLeast(0L)))
                    } else {
                        a.copy(endMs = (a.endMs + deltaMs).coerceAtLeast(a.startMs + 400L))
                    }
                })
                else -> p
            }
        }
    }

    private fun activeMainClipIdAt(timeMs: Long): String? {
        val p = _uiState.value.activeProject ?: return null
        var cursor = 0L
        for (c in p.mainClips) {
            val end = cursor + c.outputDurationMs
            if (timeMs in cursor..end) return c.id
            cursor = end
        }
        return null
    }

    // ---------- Playback & Scrubbing ----------

    fun seekTo(timeMs: Long) {
        val maxDur = _uiState.value.activeProject?.totalDurationMs ?: 0L
        val target = timeMs.coerceIn(0L, maxDur)
        _uiState.update { it.copy(currentTimeMs = target) }
        if (!_uiState.value.isPlaying) {
            requestPreviewFrame()
        } else {
            val session = ++playbackSessionId
            preparingAudioKeys.clear()
            releaseAudioPlayers()
            syncAudioPlayback(session, target)
            // Keep playback loop aligned to the new session
            playbackJob?.cancel()
            playbackJob = viewModelScope.launch {
                var lastWall = System.currentTimeMillis()
                var pos = target
                while (isActive && _uiState.value.isPlaying && session == playbackSessionId) {
                    val now = System.currentTimeMillis()
                    val dt = (now - lastWall).coerceIn(0L, 120L)
                    lastWall = now
                    pos += dt
                    val curMax = _uiState.value.activeProject?.totalDurationMs ?: maxDur
                    if (pos >= curMax) {
                        _uiState.update { it.copy(currentTimeMs = 0L, isPlaying = false) }
                        playbackSessionId++
                        releaseAudioPlayers()
                        requestPreviewFrame()
                        break
                    }
                    _uiState.update { it.copy(currentTimeMs = pos) }
                    renderPreviewImmediate(pos, seq = previewRenderSeq.incrementAndGet())
                    if (!_uiState.value.isPlaying || session != playbackSessionId) break
                    syncAudioPlayback(session, pos)
                    delay(42L)
                }
            }
        }
    }

    fun togglePlayback() {
        if (_uiState.value.isPlaying) {
            stopPlayback()
        } else {
            startPlayback()
        }
    }

    fun jumpToStart() = seekTo(0L)
    fun jumpToEnd() = seekTo(_uiState.value.activeProject?.totalDurationMs ?: 0L)

    private fun startPlayback() {
        val project = _uiState.value.activeProject ?: return
        val totalDur = project.totalDurationMs
        if (totalDur <= 0L) return

        stopMusicPreview()
        previewRenderJob?.cancel()
        releaseAudioPlayers()
        failedAudioKeys.clear()
        preparingAudioKeys.clear()
        val sessionId = ++playbackSessionId

        var startPos = _uiState.value.currentTimeMs
        if (startPos >= totalDur - 100L) startPos = 0L
        _uiState.update { it.copy(isPlaying = true, currentTimeMs = startPos) }

        syncAudioPlayback(sessionId, startPos)

        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            var lastWall = System.currentTimeMillis()
            var pos = startPos
            while (isActive && _uiState.value.isPlaying && sessionId == playbackSessionId) {
                val now = System.currentTimeMillis()
                val dt = (now - lastWall).coerceIn(0L, 120L)
                lastWall = now
                pos += dt
                val maxDur = _uiState.value.activeProject?.totalDurationMs ?: totalDur
                if (pos >= maxDur) {
                    _uiState.update { it.copy(currentTimeMs = 0L, isPlaying = false) }
                    playbackSessionId++
                    releaseAudioPlayers()
                    requestPreviewFrame()
                    break
                }
                _uiState.update { it.copy(currentTimeMs = pos) }
                renderPreviewImmediate(pos, seq = previewRenderSeq.incrementAndGet())
                if (!_uiState.value.isPlaying || sessionId != playbackSessionId) break
                syncAudioPlayback(sessionId, pos)
                delay(42L)
            }
        }
    }

    fun stopPlayback() {
        playbackSessionId++
        playbackJob?.cancel()
        playbackJob = null
        preparingAudioKeys.clear()
        releaseAudioPlayers()
        _uiState.update { it.copy(isPlaying = false) }
    }

    private fun syncAudioPlayback(sessionId: Long, timeMs: Long) {
        val project = _uiState.value.activeProject ?: return
        val activeIds = mutableSetOf<String>()

        // Main clip audio
        var cursor = 0L
        for (clip in project.mainClips) {
            val end = cursor + clip.outputDurationMs
            if (clip.kind == MediaKind.VIDEO && !clip.isMuted && timeMs in cursor until end) {
                activeIds += clip.id
                ensurePlayerPlaying(
                    sessionId = sessionId,
                    key = clip.id,
                    uriString = clip.uriString,
                    seekMs = clip.trimStartMs + ((timeMs - cursor) * clip.speed).toLong(),
                    volume = clip.volume
                )
            }
            cursor = end
        }
        // Overlay audio
        for (ov in project.overlays) {
            if (ov.kind == MediaKind.VIDEO && !ov.isMuted && timeMs in ov.startMs until ov.endMs) {
                activeIds += ov.id
                ensurePlayerPlaying(
                    sessionId = sessionId,
                    key = ov.id,
                    uriString = ov.uriString,
                    seekMs = ov.sourceTrimStartMs + ((timeMs - ov.startMs) % ov.sourceDurationMs.coerceAtLeast(1L)),
                    volume = ov.volume
                )
            }
        }
        // Music & voiceover tracks
        for (tr in project.audioTracks) {
            if (!tr.isMuted && timeMs in tr.startMs until tr.endMs) {
                activeIds += tr.id
                ensurePlayerPlaying(
                    sessionId = sessionId,
                    key = tr.id,
                    uriString = tr.uriString,
                    seekMs = tr.sourceStartMs + (timeMs - tr.startMs),
                    volume = tr.volume
                )
            }
        }

        val toRemove = activeAudioPlayers.keys.filterNot { it in activeIds }
        toRemove.forEach { key ->
            activeAudioPlayers.remove(key)?.let { mp ->
                runCatching { mp.stop() }
                runCatching { mp.release() }
            }
        }
    }

    private fun ensurePlayerPlaying(
        sessionId: Long,
        key: String,
        uriString: String,
        seekMs: Long,
        volume: Float
    ) {
        val existing = activeAudioPlayers[key]
        if (existing != null) {
            runCatching {
                val v = volume.coerceIn(0f, 1f)
                existing.setVolume(v, v)
                if (!existing.isPlaying) existing.start()
            }.onFailure {
                activeAudioPlayers.remove(key)?.let { mp -> runCatching { mp.release() } }
                failedAudioKeys += key
            }
            return
        }
        if (key in preparingAudioKeys || key in failedAudioKeys) return
        preparingAudioKeys += key
        val requestedAt = System.currentTimeMillis()
        viewModelScope.launch {
            val prepared = withContext(Dispatchers.IO) {
                var mp: MediaPlayer? = null
                runCatching {
                    mp = MediaPlayer().apply {
                        setOnErrorListener { _, _, _ -> true }
                        val uri = Uri.parse(uriString)
                        if (uri.scheme == "file" && uri.path != null) {
                            setDataSource(uri.path)
                        } else {
                            setDataSource(appContext, uri)
                        }
                        prepare()
                    }
                    mp
                }.onFailure {
                    runCatching { mp?.release() }
                }.getOrNull()
            }
            preparingAudioKeys.remove(key)
            if (prepared == null) {
                failedAudioKeys += key
                return@launch
            }
            if (isCleared || sessionId != playbackSessionId || !_uiState.value.isPlaying || activeAudioPlayers.containsKey(key)) {
                runCatching { prepared.release() }
                return@launch
            }
            val elapsed = (System.currentTimeMillis() - requestedAt).coerceIn(0L, 400L)
            val liveSeek = (seekMs + elapsed).toInt().coerceAtLeast(0)
            runCatching {
                val dur = prepared.duration
                if (dur > 0) prepared.seekTo(liveSeek.coerceIn(0, (dur - 50).coerceAtLeast(0)))
                val v = volume.coerceIn(0f, 1f)
                prepared.setVolume(v, v)
                prepared.start()
                activeAudioPlayers[key] = prepared
            }.onFailure {
                runCatching { prepared.release() }
                failedAudioKeys += key
            }
        }
    }

    private fun releaseAudioPlayers() {
        val copy = activeAudioPlayers.values.toList()
        activeAudioPlayers.clear()
        copy.forEach { mp ->
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
    }

    // ---------- Preview Rendering & Filmstrips ----------

    fun requestPreviewFrame() {
        if (isCleared) return
        val seq = previewRenderSeq.incrementAndGet()
        previewRenderJob?.cancel()
        previewRenderJob = viewModelScope.launch {
            renderPreviewImmediate(_uiState.value.currentTimeMs, seq = seq)
        }
    }

    private suspend fun renderPreviewImmediate(timeMs: Long, seq: Long) {
        if (isCleared) return
        val project = _uiState.value.activeProject ?: return
        val showWm = !_uiState.value.watermarkUnlocked
        val activeHiddenSticker = if (!_uiState.value.isPlaying) {
            (_uiState.value.selectedItem as? SelectedTrackItem.Sticker)?.id
        } else null
        val bmp = runCatching {
            withContext(previewDispatcher) {
                if (isCleared || seq != previewRenderSeq.get()) return@withContext null
                val (w, h) = when (project.aspectRatio) {
                    AspectRatioMode.PORTRAIT_9_16 -> 432 to 768
                    AspectRatioMode.LANDSCAPE_16_9 -> 768 to 432
                }
                val comp = previewCompositor ?: FrameCompositor(appContext, isExport = false).also {
                    previewCompositor = it
                }
                val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(out)
                comp.renderFrame(
                    canvas = canvas,
                    width = w,
                    height = h,
                    project = project,
                    timeMs = timeMs,
                    showWatermark = showWm,
                    backingBitmap = out,
                    hiddenStickerId = activeHiddenSticker
                )
                out
            }
        }.getOrNull() ?: return
        if (!isCleared && seq == previewRenderSeq.get()) {
            _uiState.update { it.copy(previewBitmap = bmp) }
        }
    }

    private fun loadFilmstripsForProject(project: VideoProject) {
        project.mainClips.forEach { loadFilmstrip(it) }
    }

    private fun loadFilmstrip(clip: VideoClip) {
        if (_uiState.value.filmstrips.containsKey(clip.id)) return
        viewModelScope.launch {
            val frames = MediaInspector.extractFilmstrip(
                appContext, clip.uriString, clip.kind, clip.trimStartMs, clip.trimEndMs, frameCount = 6
            )
            if (frames.isNotEmpty()) {
                _uiState.update { it.copy(filmstrips = it.filmstrips + (clip.id to frames)) }
            }
        }
    }

    private fun saveActiveProjectThumbnail() {
        val project = _uiState.value.activeProject ?: return
        if (project.mainClips.isEmpty()) return
        viewModelScope.launch(Dispatchers.IO) {
            val comp = FrameCompositor(appContext, isExport = false)
            try {
                val (w, h) = when (project.aspectRatio) {
                    AspectRatioMode.PORTRAIT_9_16 -> 270 to 480
                    AspectRatioMode.LANDSCAPE_16_9 -> 480 to 270
                }
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                comp.renderFrame(Canvas(bmp), w, h, project, 0L, showWatermark = false)
                val file: File = repository.getThumbnailFile(project.id)
                file.outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 82, it) }
                bmp.recycle()
                val updated = project.copy(thumbnailPath = file.absolutePath)
                val list = _uiState.value.projects.map { if (it.id == updated.id) updated else it }
                _uiState.update {
                    it.copy(
                        projects = list,
                        activeProject = if (it.activeProject?.id == updated.id) updated else it.activeProject
                    )
                }
                repository.saveProjects(list)
            } finally {
                comp.release()
            }
        }
    }

    // ---------- Export & Rewarded Watermark Removal ----------

    fun updateExportSettings(transform: (ExportSettings) -> ExportSettings) {
        _uiState.update {
            val updated = transform(it.exportSettings)
            // Keep watermark unlocked flag strictly enforced
            it.copy(exportSettings = updated.copy(removeWatermark = if (it.watermarkUnlocked) updated.removeWatermark else false))
        }
    }

    fun onWatermarkRewardEarned() {
        _uiState.update {
            it.copy(
                watermarkUnlocked = true,
                exportSettings = it.exportSettings.copy(removeWatermark = true),
                statusMessage = "Watermark removed for this export!"
            )
        }
        AnalyticsLogger.logWatermarkRewardUnlocked(appContext)
        requestPreviewFrame()
    }

    fun startExport() {
        val project = _uiState.value.activeProject ?: return
        val settings = _uiState.value.exportSettings.copy(
            removeWatermark = _uiState.value.watermarkUnlocked
        )
        exportJob?.cancel()
        exportJob = viewModelScope.launch {
            _uiState.update { it.copy(exportState = ExportState.Exporting(0f, "Starting fast encoder...", -1, 0)) }
            val result = VideoExportEngine.exportProject(
                context = appContext,
                project = project,
                settings = settings,
                onProgress = { pct, stage, etaSec, elapsedSec ->
                    _uiState.update { it.copy(exportState = ExportState.Exporting(pct, stage, etaSec, elapsedSec)) }
                }
            )
            _uiState.update { it.copy(exportState = result) }
            if (result is ExportState.Success) {
                AnalyticsLogger.logExportCompleted(
                    appContext,
                    settings.resolution.label,
                    project.aspectRatio.label,
                    settings.removeWatermark
                )
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        _uiState.update { it.copy(exportState = ExportState.Idle, statusMessage = "Export cancelled") }
    }

    /**
     * Capture and Save — saves the current playhead frame as PNG to Pictures/YTVideoEditor
     * (zero storage permissions on Android 10+).
     */
    fun captureCurrentFrame() {
        val project = _uiState.value.activeProject ?: return
        if (project.mainClips.isEmpty()) {
            showToastStatus("Add media before capturing a frame")
            return
        }
        val t = _uiState.value.currentTimeMs
        viewModelScope.launch(Dispatchers.IO) {
            val comp = FrameCompositor(appContext, isExport = true)
            try {
                val (w, h) = project.aspectRatio.exportDimensions(com.example.model.ExportResolution.P720)
                val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                comp.renderFrame(Canvas(bmp), w, h, project, t, showWatermark = !_uiState.value.watermarkUnlocked, backingBitmap = bmp)
                val fileName = "YTVideoEditor_Frame_${System.currentTimeMillis()}.png"
                var saved = false
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
                    val values = android.content.ContentValues().apply {
                        put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, fileName)
                        put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/png")
                        put(
                            android.provider.MediaStore.Images.Media.RELATIVE_PATH,
                            "${android.os.Environment.DIRECTORY_PICTURES}/YTVideoEditor"
                        )
                    }
                    val uri = appContext.contentResolver.insert(
                        android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        values
                    )
                    if (uri != null) {
                        appContext.contentResolver.openOutputStream(uri)?.use { out ->
                            saved = bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                        }
                    }
                } else {
                    val dir = File(appContext.cacheDir, "captures").apply { mkdirs() }
                    val f = File(dir, fileName)
                    f.outputStream().use { saved = bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
                }
                bmp.recycle()
                showToastStatus(if (saved) "Frame captured & saved!" else "Could not save frame")
            } catch (_: Throwable) {
                showToastStatus("Frame capture failed")
            } finally {
                comp.release()
            }
        }
    }
}
