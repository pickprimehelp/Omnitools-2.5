package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AspectRatioMode
import com.example.model.DrawPoint
import com.example.model.SelectedTrackItem
import com.example.model.VideoProject
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextSecondary

@Composable
fun StudioPreviewCanvas(
    project: VideoProject,
    previewBitmap: android.graphics.Bitmap?,
    selectedItem: SelectedTrackItem,
    isImporting: Boolean,
    isDrawingMode: Boolean = false,
    drawingColorHex: Int = 0xFFFF403A.toInt(),
    drawingBrushWidth: Float = 12f,
    activeStrokePoints: List<DrawPoint> = emptyList(),
    onAddMedia: () -> Unit,
    onDragLayer: (dxFraction: Float, dyFraction: Float) -> Unit,
    onTransformLayer: (zoom: Float, rotationDeg: Float) -> Unit,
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

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .background(StudioBg)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        val ratio = project.aspectRatio.ratio
        val frameMod = if (maxWidth / maxHeight > ratio) {
            Modifier
                .fillMaxHeight()
                .aspectRatio(ratio)
        } else {
            Modifier
                .fillMaxWidth()
                .aspectRatio(ratio)
        }

        Box(
            modifier = frameMod
                .shadow(16.dp, RoundedCornerShape(10.dp), ambientColor = Color.Black, spotColor = Color.Black)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF05070A))
                .border(
                    width = if (isDrawingMode) 2.dp else 1.dp,
                    color = when {
                        isDrawingMode -> Color(drawingColorHex)
                        canManipulateLayer -> ChromaTeal.copy(alpha = 0.7f)
                        else -> StudioBorder
                    },
                    shape = RoundedCornerShape(10.dp)
                )
                .pointerInput(isDrawingMode, canManipulateLayer, selectedItem) {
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
                    } else if (canManipulateLayer) {
                        detectTransformGestures { _, pan, zoom, rotation ->
                            if (pan.x != 0f || pan.y != 0f) {
                                onDragLayer(
                                    pan.x / size.width.toFloat().coerceAtLeast(1f),
                                    pan.y / size.height.toFloat().coerceAtLeast(1f)
                                )
                            }
                            if (zoom != 1f || rotation != 0f) {
                                onTransformLayer(zoom, rotation)
                            }
                        }
                    }
                }
                .testTag("studio_preview_canvas"),
            contentAlignment = Alignment.Center
        ) {
            when {
                project.mainClips.isEmpty() -> {
                    EmptyCanvasPrompt(
                        aspectRatio = project.aspectRatio,
                        isImporting = isImporting,
                        onAddMedia = onAddMedia
                    )
                }
                previewBitmap != null -> {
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
                    color = ChromaTeal.copy(alpha = 0.22f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .border(1.dp, ChromaTeal.copy(alpha = 0.6f), RoundedCornerShape(50))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.OpenWith,
                            contentDescription = null,
                            tint = ChromaTeal,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Drag / Pinch",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ChromaTeal
                        )
                    }
                }
            }

            // Active Chroma Key indicator badge
            val hasChromaActive = project.mainClips.any { it.chromaKey.enabled } ||
                project.overlays.any { it.chromaKey.enabled }
            if (hasChromaActive && project.mainClips.isNotEmpty()) {
                Surface(
                    color = Color(0xFF00D100).copy(alpha = 0.2f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .border(1.dp, Color(0xFF00D100).copy(alpha = 0.55f), RoundedCornerShape(50))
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
