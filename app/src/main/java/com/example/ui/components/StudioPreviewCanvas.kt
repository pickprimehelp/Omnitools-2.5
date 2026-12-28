package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.OpenInFull
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AspectRatioMode
import com.example.model.DrawPoint
import com.example.model.SelectedTrackItem
import com.example.model.VideoProject
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextSecondary
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
fun StudioPreviewCanvas(
    project: VideoProject,
    previewBitmap: android.graphics.Bitmap?,
    currentTimeMs: Long = 0L,
    isPlaying: Boolean = false,
    selectedItem: SelectedTrackItem,
    isImporting: Boolean,
    isDrawingMode: Boolean = false,
    drawingColorHex: Int = 0xFFFF403A.toInt(),
    drawingBrushWidth: Float = 12f,
    activeStrokePoints: List<DrawPoint> = emptyList(),
    onAddMedia: () -> Unit,
    onSelectLayer: (SelectedTrackItem) -> Unit = {},
    onDeleteSelectedLayer: () -> Unit = {},
    onDragLayer: (dxFraction: Float, dyFraction: Float) -> Unit,
    onTransformLayer: (zoom: Float, rotationDeg: Float) -> Unit,
    onGestureEnd: () -> Unit = {},
    onDrawStart: (Float, Float) -> Unit = { _, _ -> },
    onDrawPoint: (Float, Float) -> Unit = { _, _ -> },
    onDrawEnd: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val canManipulateLayer = !isDrawingMode && (
        selectedItem is SelectedTrackItem.Overlay ||
            selectedItem is SelectedTrackItem.Effect ||
            selectedItem is SelectedTrackItem.Text ||
            selectedItem is SelectedTrackItem.Sticker
        )

    val latestProject by rememberUpdatedState(project)
    val latestTimeMs by rememberUpdatedState(currentTimeMs)
    val latestDrag by rememberUpdatedState(onDragLayer)
    val latestTransform by rememberUpdatedState(onTransformLayer)
    val latestGestureEnd by rememberUpdatedState(onGestureEnd)
    val latestSelect by rememberUpdatedState(onSelectLayer)

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioBg)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val ratio = project.aspectRatio.ratio.takeIf { it.isFinite() && it > 0.01f } ?: (9f / 16f)
        val safeW = maxWidth.value.coerceAtLeast(1f)
        val safeH = maxHeight.value.coerceAtLeast(1f)
        val frameMod = if (safeW / safeH > ratio) {
            Modifier
                .fillMaxHeight()
                .aspectRatio(ratio)
        } else {
            Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
        }

        BoxWithConstraints(
            modifier = frameMod
                .shadow(16.dp, RoundedCornerShape(10.dp), ambientColor = Color.Black, spotColor = Color.Black)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF05070A))
                .border(
                    width = if (isDrawingMode) 2.dp else 1.dp,
                    color = when {
                        isDrawingMode -> Color(drawingColorHex)
                        canManipulateLayer -> KineYellow.copy(alpha = 0.7f)
                        else -> StudioBorder
                    },
                    shape = RoundedCornerShape(10.dp)
                )
                .pointerInput(isDrawingMode) {
                    if (isDrawingMode) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                onDrawStart(offset.x / w, offset.y / h)
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                val w = size.width.toFloat().coerceAtLeast(1f)
                                val h = size.height.toFloat().coerceAtLeast(1f)
                                onDrawPoint(change.position.x / w, change.position.y / h)
                            },
                            onDragEnd = { onDrawEnd() },
                            onDragCancel = { onDrawEnd() }
                        )
                    } else {
                        detectTapGestures { tap ->
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            val nx = tap.x / w
                            val ny = tap.y / h
                            val hit = hitTestVisibleLayer(latestProject, latestTimeMs, nx, ny)
                            if (hit != null) {
                                latestSelect(hit)
                            } else {
                                latestSelect(SelectedTrackItem.None)
                            }
                        }
                    }
                }
                .pointerInput(isDrawingMode, canManipulateLayer) {
                    if (!isDrawingMode && canManipulateLayer) {
                        detectTransformGestures { _, pan, zoom, rotation ->
                            val w = size.width.toFloat().coerceAtLeast(1f)
                            val h = size.height.toFloat().coerceAtLeast(1f)
                            if (pan.x.isFinite() && pan.y.isFinite() && (pan.x != 0f || pan.y != 0f)) {
                                latestDrag(pan.x / w, pan.y / h)
                            }
                            if (zoom.isFinite() && rotation.isFinite() &&
                                (abs(zoom - 1f) > 0.002f || abs(rotation) > 0.1f)
                            ) {
                                latestTransform(zoom.coerceIn(0.5f, 2.0f), rotation.coerceIn(-90f, 90f))
                            }
                        }
                    }
                }
                .testTag("studio_preview_canvas"),
            contentAlignment = Alignment.Center
        ) {
            val canvasWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
            val canvasHeightPx = constraints.maxHeight.toFloat().coerceAtLeast(1f)
            val minDimPx = min(canvasWidthPx, canvasHeightPx)

            when {
                project.mainClips.isEmpty() -> {
                    EmptyCanvasPrompt(
                        aspectRatio = project.aspectRatio,
                        isImporting = isImporting,
                        onAddMedia = onAddMedia
                    )
                }
                previewBitmap != null && !previewBitmap.isRecycled -> {
                    Image(
                        bitmap = previewBitmap.asImageBitmap(),
                        contentDescription = "Video preview frame",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.Videocam,
                            contentDescription = null,
                            tint = StudioTextSecondary,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Preparing preview…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = StudioTextSecondary
                        )
                    }
                }
            }

            // =========================================================================
            // LIVE 60fps INTERACTIVE BOUNDING BOX & CORNER HANDLES (KineMaster-style!)
            // Works smoothly for Sticker (with live emoji!), Text, Overlay & FX Effect
            // Shows golden center-snap guidelines when aligned near horizontal/vertical center
            // =========================================================================
            if (!isDrawingMode && !isPlaying && project.mainClips.isNotEmpty() && canvasWidthPx >= 24f && canvasHeightPx >= 24f) {
                when (selectedItem) {
                    is SelectedTrackItem.Sticker -> {
                        val sticker = project.stickers.find { it.id == selectedItem.id }
                        if (sticker != null && sticker.endMs >= sticker.startMs && currentTimeMs in sticker.startMs..sticker.endMs) {
                            CenterSnapGuidelines(sticker.x, sticker.y)
                            val maxSizePx = (minDimPx * 0.9f).coerceAtLeast(16f)
                            val minSizePx = 48f.coerceAtMost(maxSizePx)
                            val stickerScale = sticker.scale.takeIf { it.isFinite() }?.coerceIn(0.25f, 3.5f) ?: 1f
                            val sizePx = (minDimPx * 0.16f * stickerScale).coerceIn(minSizePx, maxSizePx)
                            val fontSp = with(density) { (minDimPx * 0.135f * stickerScale).coerceAtLeast(10f).toSp() }
                            InteractiveLayerBox(
                                centerX = sticker.x * canvasWidthPx,
                                centerY = sticker.y * canvasHeightPx,
                                boxWidthPx = sizePx + with(density) { 18.dp.toPx() },
                                boxHeightPx = sizePx + with(density) { 18.dp.toPx() },
                                rotationDeg = sticker.rotationDeg,
                                canvasWidthPx = canvasWidthPx,
                                canvasHeightPx = canvasHeightPx,
                                accent = KineYellow,
                                onDragDelta = { dx, dy -> latestDrag(dx, dy) },
                                onCornerTransform = { zoom, rot -> latestTransform(zoom, rot) },
                                onGestureEnd = { latestGestureEnd() },
                                onDelete = onDeleteSelectedLayer
                            ) {
                                Text(
                                    text = sticker.emoji,
                                    fontSize = fontSp,
                                    modifier = Modifier
                                        .alpha(sticker.opacity.takeIf { it.isFinite() }?.coerceIn(0.1f, 1f) ?: 1f)
                                        .graphicsLayer {
                                            scaleX = if (sticker.flipH) -1f else 1f
                                        }
                                )
                            }
                        }
                    }
                    is SelectedTrackItem.Text -> {
                        val textLayer = project.textLayers.find { it.id == selectedItem.id }
                        if (textLayer != null && textLayer.endMs >= textLayer.startMs && currentTimeMs in textLayer.startMs..textLayer.endMs) {
                            CenterSnapGuidelines(textLayer.x, textLayer.y)
                            val textScale = textLayer.scale.takeIf { it.isFinite() } ?: 1f
                            val estW = (canvasWidthPx * (0.42f * textScale).coerceIn(0.22f, 0.92f)).coerceAtLeast(24f)
                            val estH = (minDimPx * (0.14f * textScale).coerceIn(0.10f, 0.45f)).coerceAtLeast(20f)
                            InteractiveLayerBox(
                                centerX = textLayer.x * canvasWidthPx,
                                centerY = textLayer.y * canvasHeightPx,
                                boxWidthPx = estW,
                                boxHeightPx = estH,
                                rotationDeg = textLayer.rotationDeg,
                                canvasWidthPx = canvasWidthPx,
                                canvasHeightPx = canvasHeightPx,
                                accent = KineYellow,
                                onDragDelta = { dx, dy -> latestDrag(dx, dy) },
                                onCornerTransform = { zoom, rot -> latestTransform(zoom, rot) },
                                onGestureEnd = { latestGestureEnd() },
                                onDelete = onDeleteSelectedLayer
                            ) {}
                        }
                    }
                    is SelectedTrackItem.Overlay -> {
                        val ov = project.overlays.find { it.id == selectedItem.id }
                        if (ov != null && ov.endMs >= ov.startMs && currentTimeMs in ov.startMs..ov.endMs) {
                            CenterSnapGuidelines(ov.x, ov.y)
                            val ovScale = ov.scale.takeIf { it.isFinite() }?.coerceIn(0.18f, 0.98f) ?: 0.55f
                            val estW = (canvasWidthPx * ovScale).coerceAtLeast(24f)
                            val maxH = (canvasHeightPx * 0.95f).coerceAtLeast(20f)
                            val minH = with(density) { 48.dp.toPx() }.coerceAtMost(maxH)
                            val estH = (estW * 0.72f).coerceIn(minH, maxH)
                            InteractiveLayerBox(
                                centerX = ov.x * canvasWidthPx,
                                centerY = ov.y * canvasHeightPx,
                                boxWidthPx = estW,
                                boxHeightPx = estH,
                                rotationDeg = ov.rotationDeg,
                                canvasWidthPx = canvasWidthPx,
                                canvasHeightPx = canvasHeightPx,
                                accent = ChromaTeal,
                                onDragDelta = { dx, dy -> latestDrag(dx, dy) },
                                onCornerTransform = { zoom, rot -> latestTransform(zoom, rot) },
                                onGestureEnd = { latestGestureEnd() },
                                onDelete = onDeleteSelectedLayer
                            ) {}
                        }
                    }
                    is SelectedTrackItem.Effect -> {
                        val fx = project.effects.find { it.id == selectedItem.id }
                        if (fx != null && fx.endMs >= fx.startMs && currentTimeMs in fx.startMs..fx.endMs) {
                            CenterSnapGuidelines(fx.x, fx.y)
                            val wf = fx.widthFrac.takeIf { it.isFinite() }?.coerceIn(0.18f, 1f) ?: 0.4f
                            val hf = fx.heightFrac.takeIf { it.isFinite() }?.coerceIn(0.18f, 1f) ?: 0.4f
                            InteractiveLayerBox(
                                centerX = fx.x * canvasWidthPx,
                                centerY = fx.y * canvasHeightPx,
                                boxWidthPx = (canvasWidthPx * wf).coerceAtLeast(24f),
                                boxHeightPx = (canvasHeightPx * hf).coerceAtLeast(24f),
                                rotationDeg = 0f,
                                canvasWidthPx = canvasWidthPx,
                                canvasHeightPx = canvasHeightPx,
                                accent = Color(0xFFB388FF),
                                onDragDelta = { dx, dy -> latestDrag(dx, dy) },
                                onCornerTransform = { zoom, _ -> latestTransform(zoom, 0f) },
                                onGestureEnd = { latestGestureEnd() },
                                onDelete = onDeleteSelectedLayer
                            ) {}
                        }
                    }
                    else -> Unit
                }
            }

            // Live finger-drawing stroke overlay
            if (isDrawingMode && activeStrokePoints.size >= 2) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val path = Path().apply {
                        val f = activeStrokePoints[0]
                        moveTo(f.x * size.width, f.y * size.height)
                        for (i in 1 until activeStrokePoints.size) {
                            val p = activeStrokePoints[i]
                            lineTo(p.x * size.width, p.y * size.height)
                        }
                    }
                    val strokePx = (drawingBrushWidth * (size.minDimension / 480f)).coerceAtLeast(2f)
                    drawPath(
                        path = path,
                        color = Color(drawingColorHex),
                        style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                }
            }

            // Drawing mode hint badge
            if (isDrawingMode && project.mainClips.isNotEmpty()) {
                Surface(
                    color = Color(drawingColorHex).copy(alpha = 0.88f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "DRAW MODE",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.5.sp),
                        color = if (drawingColorHex == 0xFFFFFFFF.toInt() || drawingColorHex == 0xFFFFD600.toInt()) Color.Black else Color.White,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            // Aspect ratio badge
            Surface(
                color = Color.Black.copy(alpha = 0.58f),
                shape = RoundedCornerShape(6.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Text(
                    text = project.aspectRatio.label,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            // Layer manipulation hint chip
            if (canManipulateLayer && project.mainClips.isNotEmpty()) {
                Surface(
                    color = Color.Black.copy(alpha = 0.65f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .border(1.dp, KineYellow.copy(alpha = 0.65f), RoundedCornerShape(50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenWith,
                            contentDescription = null,
                            tint = KineYellow,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Drag / ↗ Resize",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, fontSize = 9.5.sp),
                            color = KineYellow
                        )
                    }
                }
            }

            // Active Chroma Key indicator badge
            val hasChromaActive = project.mainClips.any { it.chromaKey.enabled } ||
                project.overlays.any { it.chromaKey.enabled }
            if (hasChromaActive && project.mainClips.isNotEmpty()) {
                Surface(
                    color = Color(0xFF00D100).copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .border(1.dp, Color(0xFF00D100).copy(alpha = 0.6f), RoundedCornerShape(50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFF4ADE80),
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = "CHROMA",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp
                            ),
                            color = Color(0xFF4ADE80)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CenterSnapGuidelines(cx: Float, cy: Float) {
    val showV = abs(cx - 0.5f) < 0.025f
    val showH = abs(cy - 0.5f) < 0.025f
    if (!showV && !showH) return
    Canvas(modifier = Modifier.fillMaxSize()) {
        if (showV) {
            drawLine(
                color = KineYellow.copy(alpha = 0.85f),
                start = androidx.compose.ui.geometry.Offset(size.width / 2f, 0f),
                end = androidx.compose.ui.geometry.Offset(size.width / 2f, size.height),
                strokeWidth = 2f
            )
        }
        if (showH) {
            drawLine(
                color = KineYellow.copy(alpha = 0.85f),
                start = androidx.compose.ui.geometry.Offset(0f, size.height / 2f),
                end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f),
                strokeWidth = 2f
            )
        }
    }
}

/**
 * Iconic KineMaster interactive bounding box around the selected Sticker / Text / Overlay / FX.
 * Outer transparent padding keeps both Delete and Resize+Rotate handles 100% INSIDE layout bounds
 * so Android touch routing never clips or steals handle gestures.
 */
@Composable
private fun InteractiveLayerBox(
    centerX: Float,
    centerY: Float,
    boxWidthPx: Float,
    boxHeightPx: Float,
    rotationDeg: Float,
    canvasWidthPx: Float,
    canvasHeightPx: Float,
    accent: Color,
    onDragDelta: (dxFrac: Float, dyFrac: Float) -> Unit,
    onCornerTransform: (zoomMul: Float, rotDeltaDeg: Float) -> Unit,
    onGestureEnd: () -> Unit,
    onDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val safeBoxW = boxWidthPx.takeIf { it.isFinite() && it > 0f } ?: 48f
    val safeBoxH = boxHeightPx.takeIf { it.isFinite() && it > 0f } ?: 48f
    val safeCenterX = centerX.takeIf { it.isFinite() } ?: (canvasWidthPx / 2f)
    val safeCenterY = centerY.takeIf { it.isFinite() } ?: (canvasHeightPx / 2f)
    val safeRot = rotationDeg.takeIf { it.isFinite() } ?: 0f

    val padDp = 22.dp
    val padPx = with(density) { padDp.toPx() }
    val outerWidthDp = with(density) { (safeBoxW + padPx * 2f).toDp() }
    val outerHeightDp = with(density) { (safeBoxH + padPx * 2f).toDp() }
    val handleSizePx = with(density) { 28.dp.toPx() }

    val latestDrag by rememberUpdatedState(onDragDelta)
    val latestCorner by rememberUpdatedState(onCornerTransform)
    val latestEnd by rememberUpdatedState(onGestureEnd)
    val latestDelete by rememberUpdatedState(onDelete)
    val latestCanvasW by rememberUpdatedState(canvasWidthPx.takeIf { it.isFinite() }?.coerceAtLeast(1f) ?: 1f)
    val latestCanvasH by rememberUpdatedState(canvasHeightPx.takeIf { it.isFinite() }?.coerceAtLeast(1f) ?: 1f)
    val latestHalfW by rememberUpdatedState((safeBoxW / 2f).coerceAtLeast(12f))
    val latestHalfH by rememberUpdatedState((safeBoxH / 2f).coerceAtLeast(12f))

    val halfOuterW = safeBoxW / 2f + padPx
    val halfOuterH = safeBoxH / 2f + padPx

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        x = (safeCenterX - halfOuterW).takeIf { it.isFinite() }?.roundToInt() ?: 0,
                        y = (safeCenterY - halfOuterH).takeIf { it.isFinite() }?.roundToInt() ?: 0
                    )
                }
                .size(width = outerWidthDp, height = outerHeightDp)
                .graphicsLayer {
                    rotationZ = safeRot
                }
        ) {
            // Inner bordered interactive box (1-finger drag to move anywhere smoothly)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padDp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = { latestEnd() },
                            onDragCancel = { latestEnd() }
                        ) { change, drag ->
                            change.consume()
                            latestDrag(drag.x / latestCanvasW, drag.y / latestCanvasH)
                        }
                    }
                    .border(2.dp, accent, RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                content()
            }

            // Top-left Delete Handle (✕) — 44.dp touch target strictly inside outer layout bounds
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = { latestDelete() })
                    .testTag("layer_handle_delete"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(CinemaCrimson)
                        .border(1.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Delete layer", tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }

            // Bottom-right Resize + Rotate Handle (↗) — 44.dp touch target strictly inside outer layout bounds
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(44.dp)
                    .pointerInput(Unit) {
                        var lastDist = 0f
                        var lastAngle = 0f
                        detectDragGestures(
                            onDragStart = {
                                val hDist = hypot(latestHalfW, latestHalfH)
                                lastDist = if (hDist.isFinite()) hDist.coerceAtLeast(handleSizePx) else handleSizePx
                                val a = Math.toDegrees(atan2(latestHalfH.toDouble(), latestHalfW.toDouble())).toFloat()
                                lastAngle = if (a.isFinite()) a else 0f
                            },
                            onDragEnd = { latestEnd() },
                            onDragCancel = { latestEnd() }
                        ) { change, drag ->
                            change.consume()
                            if (!drag.x.isFinite() || !drag.y.isFinite()) return@detectDragGestures
                            val curX = (lastDist * kotlin.math.cos(Math.toRadians(lastAngle.toDouble()))).toFloat() + drag.x
                            val curY = (lastDist * kotlin.math.sin(Math.toRadians(lastAngle.toDouble()))).toFloat() + drag.y
                            val rawDist = hypot(curX, curY)
                            if (!rawDist.isFinite()) return@detectDragGestures
                            val newDist = rawDist.coerceAtLeast(24f)
                            val newAngle = Math.toDegrees(atan2(curY.toDouble(), curX.toDouble())).toFloat()
                            if (!newAngle.isFinite()) return@detectDragGestures
                            val zoomMul = (newDist / lastDist.coerceAtLeast(24f)).coerceIn(0.85f, 1.18f)
                            var rotDelta = newAngle - lastAngle
                            if (rotDelta > 180f) rotDelta -= 360f
                            if (rotDelta < -180f) rotDelta += 360f
                            lastDist = newDist
                            lastAngle = newAngle
                            if (zoomMul.isFinite() && rotDelta.isFinite()) {
                                latestCorner(zoomMul, rotDelta)
                            }
                        }
                    }
                    .testTag("layer_handle_resize_rotate"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .shadow(4.dp, CircleShape)
                        .clip(CircleShape)
                        .background(accent)
                        .border(1.5.dp, Color.Black, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.OpenInFull, contentDescription = "Resize and rotate", tint = Color.Black, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

private fun hitTestVisibleLayer(
    project: VideoProject,
    timeMs: Long,
    nx: Float,
    ny: Float
): SelectedTrackItem? {
    // Check top z-order first: Text -> Sticker -> Effect -> Overlay
    project.textLayers.reversed().firstOrNull { t ->
        timeMs in t.startMs..t.endMs &&
            abs(nx - t.x) <= (0.24f * t.scale).coerceIn(0.14f, 0.45f) &&
            abs(ny - t.y) <= (0.09f * t.scale).coerceIn(0.06f, 0.22f)
    }?.let { return SelectedTrackItem.Text(it.id) }

    project.stickers.reversed().firstOrNull { s ->
        timeMs in s.startMs..s.endMs &&
            abs(nx - s.x) <= (0.14f * s.scale).coerceIn(0.09f, 0.35f) &&
            abs(ny - s.y) <= (0.12f * s.scale).coerceIn(0.08f, 0.30f)
    }?.let { return SelectedTrackItem.Sticker(it.id) }

    project.effects.reversed().firstOrNull { fx ->
        timeMs in fx.startMs..fx.endMs &&
            abs(nx - fx.x) <= fx.widthFrac / 2f &&
            abs(ny - fx.y) <= fx.heightFrac / 2f
    }?.let { return SelectedTrackItem.Effect(it.id) }

    project.overlays.reversed().firstOrNull { ov ->
        ov.endMs >= ov.startMs && timeMs in ov.startMs..ov.endMs &&
            abs(nx - ov.x) <= ((ov.scale.takeIf { it.isFinite() } ?: 0.55f) * 0.55f).coerceIn(0.12f, 0.48f) &&
            abs(ny - ov.y) <= ((ov.scale.takeIf { it.isFinite() } ?: 0.55f) * 0.45f).coerceIn(0.12f, 0.45f)
    }?.let { return SelectedTrackItem.Overlay(it.id) }

    return null
}

@Composable
private fun EmptyCanvasPrompt(
    aspectRatio: AspectRatioMode,
    isImporting: Boolean,
    onAddMedia: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(StudioCard, StudioSurface, Color(0xFF06080C))
                )
            )
            .padding(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(CircleShape)
                .background(CinemaCrimson.copy(alpha = 0.16f))
                .border(1.dp, CinemaCrimson.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AddPhotoAlternate,
                contentDescription = "Add video or photo",
                tint = CinemaCrimson,
                modifier = Modifier.size(26.dp)
            )
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = if (isImporting) "Importing media…" else "${aspectRatio.label} Studio Canvas",
            style = MaterialTheme.typography.titleMedium,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Import videos or photos to start editing with Chroma Key, layers & music",
            style = MaterialTheme.typography.bodySmall,
            color = StudioTextSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onAddMedia,
            enabled = !isImporting,
            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
            shape = RoundedCornerShape(50),
            modifier = Modifier.testTag("canvas_add_media_button")
        ) {
            Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Add Media", fontWeight = FontWeight.Bold)
        }
    }
}
