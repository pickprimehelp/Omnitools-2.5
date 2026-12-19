package com.example.ui.tools.art

import android.graphics.Bitmap
import android.graphics.BlurMaskFilter
import android.graphics.DashPathEffect
import android.graphics.Paint as AndroidPaint
import android.graphics.Path as AndroidPath
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.WatermarkExportBar
import com.example.util.ImageExportUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private enum class ArtBrush(val label: String) {
    PEN("Pen"),
    NEON("Neon Glow"),
    MARKER("Highlighter"),
    DASH("Dashed"),
    ERASER("Eraser")
}

private data class ArtStroke(
    val points: List<Offset>, // Normalized 0f..1f coordinates
    val color: Color,
    val widthPx: Float,
    val alpha: Float,
    val brush: ArtBrush,
    val symmetryFolds: Int
)

private val ArtPalette = listOf(
    Color(0xFFEC4899),
    Color(0xFF06B6D4),
    Color(0xFFF59E0B),
    Color(0xFF8B5CF6),
    Color(0xFF10B981),
    Color(0xFFF43F5E),
    Color(0xFF3B82F6),
    Color(0xFFFFFFFF),
    Color(0xFF0F172A),
    Color(0xFFEAB308),
    Color(0xFFA855F7),
    Color(0xFF14B8A6)
)

private val CanvasBgs = listOf(
    "Obsidian" to Color(0xFF0B1120),
    "Paper" to Color(0xFFFFFFFF),
    "Royal Navy" to Color(0xFF172554),
    "Warm Cream" to Color(0xFFFFF7ED),
    "Void Black" to Color(0xFF000000)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VectorArtAndBrushStudioScreen(
    isMandalaMode: Boolean,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val strokes = remember { mutableStateListOf<ArtStroke>() }
    val redoStack = remember { mutableStateListOf<ArtStroke>() }
    var activePoints by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var canvasSize by remember { mutableStateOf(IntSize(1, 1)) }

    var selectedColor by remember(isMandalaMode) {
        mutableStateOf(if (isMandalaMode) Color(0xFF06B6D4) else Color(0xFFEC4899))
    }
    var selectedBrush by remember(isMandalaMode) {
        mutableStateOf(if (isMandalaMode) ArtBrush.NEON else ArtBrush.PEN)
    }
    var brushWidth by remember { mutableFloatStateOf(if (isMandalaMode) 6f else 9f) }
    var brushAlpha by remember { mutableFloatStateOf(1f) }
    var bgIndex by remember(isMandalaMode) { mutableIntStateOf(if (isMandalaMode) 0 else 1) }
    var symmetryFolds by remember(isMandalaMode) { mutableIntStateOf(if (isMandalaMode) 12 else 1) }
    var showGuides by remember { mutableStateOf(isMandalaMode) }
    var hasWatermark by remember { mutableStateOf(true) }

    val bgColor = CanvasBgs[bgIndex].second
    val title = if (isMandalaMode) "Mandala Symmetry Art" else "Pro Art & Sketch Studio"

    fun renderArtwork(includeWatermark: Boolean): Bitmap {
        val raw = renderArtBitmap(
            size = 1080,
            bgColor = bgColor,
            strokes = strokes.toList(),
            showMandalaGuides = false
        )
        return if (includeWatermark) ImageExportUtils.applyCornerWatermark(raw) else raw
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(
                        enabled = strokes.isNotEmpty(),
                        onClick = {
                            if (strokes.isNotEmpty()) {
                                redoStack.add(strokes.removeAt(strokes.lastIndex))
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo")
                    }
                    IconButton(
                        enabled = redoStack.isNotEmpty(),
                        onClick = {
                            if (redoStack.isNotEmpty()) {
                                strokes.add(redoStack.removeAt(redoStack.lastIndex))
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Redo")
                    }
                    IconButton(
                        onClick = {
                            strokes.clear()
                            redoStack.clear()
                        }
                    ) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Clear Canvas")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .background(bgColor)
                            .onSizeChanged { canvasSize = it }
                            .pointerInput(selectedColor, selectedBrush, brushWidth, brushAlpha, symmetryFolds, bgColor) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                        val norm = Offset(
                                            (start.x / w).coerceIn(0f, 1f),
                                            (start.y / h).coerceIn(0f, 1f)
                                        )
                                        activePoints = listOf(norm)
                                        redoStack.clear()
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        val w = canvasSize.width.coerceAtLeast(1).toFloat()
                                        val h = canvasSize.height.coerceAtLeast(1).toFloat()
                                        val norm = Offset(
                                            (change.position.x / w).coerceIn(0f, 1f),
                                            (change.position.y / h).coerceIn(0f, 1f)
                                        )
                                        activePoints = activePoints + norm
                                    },
                                    onDragEnd = {
                                        if (activePoints.isNotEmpty()) {
                                            strokes.add(
                                                ArtStroke(
                                                    points = activePoints,
                                                    color = if (selectedBrush == ArtBrush.ERASER) bgColor else selectedColor,
                                                    widthPx = brushWidth,
                                                    alpha = if (selectedBrush == ArtBrush.MARKER) 0.38f else brushAlpha,
                                                    brush = selectedBrush,
                                                    symmetryFolds = symmetryFolds
                                                )
                                            )
                                            activePoints = emptyList()
                                        }
                                    },
                                    onDragCancel = { activePoints = emptyList() }
                                )
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height
                            if (showGuides && symmetryFolds > 1) {
                                val cx = w / 2f
                                val cy = h / 2f
                                val guideColor = if (bgColor == Color.White || bgColor == Color(0xFFFFF7ED)) {
                                    Color.Black.copy(alpha = 0.08f)
                                } else {
                                    Color.White.copy(alpha = 0.12f)
                                }
                                drawCircle(guideColor, radius = w * 0.22f, style = Stroke(1.5f))
                                drawCircle(guideColor, radius = w * 0.42f, style = Stroke(1.5f))
                                for (i in 0 until symmetryFolds) {
                                    val ang = (2.0 * PI * i / symmetryFolds).toFloat()
                                    drawLine(
                                        color = guideColor,
                                        start = Offset(cx, cy),
                                        end = Offset(cx + cos(ang) * w, cy + sin(ang) * h),
                                        strokeWidth = 1.5f
                                    )
                                }
                            }

                            val all = if (activePoints.isNotEmpty()) {
                                strokes + ArtStroke(
                                    points = activePoints,
                                    color = if (selectedBrush == ArtBrush.ERASER) bgColor else selectedColor,
                                    widthPx = brushWidth,
                                    alpha = if (selectedBrush == ArtBrush.MARKER) 0.38f else brushAlpha,
                                    brush = selectedBrush,
                                    symmetryFolds = symmetryFolds
                                )
                            } else {
                                strokes
                            }

                            all.forEach { st ->
                                val baseColor = if (st.brush == ArtBrush.ERASER) bgColor else st.color
                                val strokeScale = (w / 360f).coerceAtLeast(1f)
                                val baseStrokeW = st.widthPx * strokeScale
                                val paths = buildSymmetryComposePaths(st.points, w, h, st.symmetryFolds)

                                paths.forEach { p ->
                                    when (st.brush) {
                                        ArtBrush.NEON -> {
                                            drawPath(
                                                p,
                                                color = baseColor.copy(alpha = 0.22f * st.alpha),
                                                style = Stroke(baseStrokeW * 3.1f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                            drawPath(
                                                p,
                                                color = baseColor.copy(alpha = 0.50f * st.alpha),
                                                style = Stroke(baseStrokeW * 1.8f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                            drawPath(
                                                p,
                                                color = Color.White.copy(alpha = 0.92f * st.alpha),
                                                style = Stroke(baseStrokeW * 0.65f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                        }
                                        ArtBrush.DASH -> {
                                            drawPath(
                                                p,
                                                color = baseColor.copy(alpha = st.alpha),
                                                style = Stroke(
                                                    baseStrokeW,
                                                    cap = StrokeCap.Round,
                                                    join = StrokeJoin.Round,
                                                    pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                                                        floatArrayOf(baseStrokeW * 2.2f, baseStrokeW * 1.8f),
                                                        0f
                                                    )
                                                )
                                            )
                                        }
                                        else -> {
                                            drawPath(
                                                p,
                                                color = baseColor.copy(alpha = st.alpha),
                                                style = Stroke(baseStrokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        if (strokes.isEmpty() && activePoints.isEmpty()) {
                            Text(
                                text = if (isMandalaMode) "Draw from center to weave glowing Mandalas" else "Sketch, doodle or enable symmetry below",
                                color = if (bgColor == Color.White || bgColor == Color(0xFFFFF7ED)) Color.Black.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.45f),
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.align(Alignment.Center).padding(20.dp)
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Brush Style", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ArtBrush.entries) { brush ->
                            FilterChip(
                                selected = selectedBrush == brush,
                                onClick = { selectedBrush = brush },
                                label = { Text(brush.label, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Color Palette", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(ArtPalette) { c ->
                            val isSelected = selectedColor == c && selectedBrush != ArtBrush.ERASER
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        selectedColor = c
                                        if (selectedBrush == ArtBrush.ERASER) selectedBrush = ArtBrush.PEN
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(
                                            width = if (isSelected) 3.dp else 1.dp,
                                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                            shape = CircleShape
                                        )
                                )
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Symmetry Folds (${if (symmetryFolds == 1) "Freehand" else "${symmetryFolds}×"})", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    val folds = if (isMandalaMode) listOf(6, 8, 12, 16) else listOf(1, 2, 4, 8)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        folds.forEach { f ->
                            FilterChip(
                                selected = symmetryFolds == f,
                                onClick = {
                                    symmetryFolds = f
                                    showGuides = f > 1
                                },
                                label = { Text(if (f == 1) "Off" else "${f}×", fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Canvas Theme", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(CanvasBgs.indices.toList()) { idx ->
                            FilterChip(
                                selected = bgIndex == idx,
                                onClick = { bgIndex = idx },
                                label = { Text(CanvasBgs[idx].first, fontSize = 12.sp) }
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(Modifier.weight(1f)) {
                        Text("Brush Size: ${brushWidth.toInt()}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Slider(value = brushWidth, onValueChange = { brushWidth = it }, valueRange = 2f..32f)
                    }
                    Column(Modifier.weight(1f)) {
                        Text("Opacity: ${(brushAlpha * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Slider(value = brushAlpha, onValueChange = { brushAlpha = it }, valueRange = 0.2f..1f)
                    }
                }
            }

            item {
                WatermarkExportBar(
                    hasWatermark = hasWatermark,
                    onWatermarkUnlocked = { hasWatermark = false },
                    onExportSave = { includeWm ->
                        ImageExportUtils.saveBitmapToGallery(
                            context,
                            renderArtwork(includeWm),
                            if (isMandalaMode) "OmniTools_Mandala" else "OmniTools_Art"
                        )
                    },
                    onExportShare = { includeWm ->
                        ImageExportUtils.shareBitmap(context, renderArtwork(includeWm), title)
                    }
                )
            }

            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

private fun rotatePoint(norm: Offset, angleRad: Double): Offset {
    val dx = norm.x - 0.5f
    val dy = norm.y - 0.5f
    val c = cos(angleRad).toFloat()
    val s = sin(angleRad).toFloat()
    return Offset(0.5f + dx * c - dy * s, 0.5f + dx * s + dy * c)
}

private fun buildSymmetryComposePaths(
    points: List<Offset>,
    w: Float,
    h: Float,
    folds: Int
): List<Path> {
    if (points.isEmpty()) return emptyList()
    val results = mutableListOf<Path>()

    fun makePath(pts: List<Offset>): Path {
        val p = Path()
        if (pts.size == 1) {
            val pt = pts[0]
            p.moveTo(pt.x * w, pt.y * h)
            p.lineTo(pt.x * w + 0.5f, pt.y * h + 0.5f)
            return p
        }
        p.moveTo(pts[0].x * w, pts[0].y * h)
        for (i in 1 until pts.size) {
            val prev = pts[i - 1]
            val cur = pts[i]
            val midX = (prev.x + cur.x) * 0.5f * w
            val midY = (prev.y + cur.y) * 0.5f * h
            p.quadraticTo(prev.x * w, prev.y * h, midX, midY)
        }
        val last = pts.last()
        p.lineTo(last.x * w, last.y * h)
        return p
    }

    when {
        folds <= 1 -> results.add(makePath(points))
        folds == 2 -> {
            results.add(makePath(points))
            results.add(makePath(points.map { Offset(1f - it.x, it.y) }))
        }
        else -> {
            val actualFolds = folds.coerceAtLeast(2)
            for (k in 0 until actualFolds) {
                val angle = 2.0 * PI * k / actualFolds
                val rotated = points.map { rotatePoint(it, angle) }
                results.add(makePath(rotated))
                if (actualFolds >= 6) {
                    val mirrored = points.map { rotatePoint(Offset(1f - it.x, it.y), angle) }
                    results.add(makePath(mirrored))
                }
            }
        }
    }
    return results
}

private fun renderArtBitmap(
    size: Int,
    bgColor: Color,
    strokes: List<ArtStroke>,
    showMandalaGuides: Boolean
): Bitmap {
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(bgColor.toArgb())

    val scale = size / 360f
    val paint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
        style = AndroidPaint.Style.STROKE
        strokeCap = AndroidPaint.Cap.ROUND
        strokeJoin = AndroidPaint.Join.ROUND
    }

    fun makeAndroidPath(pts: List<Offset>): AndroidPath {
        val p = AndroidPath()
        if (pts.isEmpty()) return p
        if (pts.size == 1) {
            p.moveTo(pts[0].x * size, pts[0].y * size)
            p.lineTo(pts[0].x * size + 1f, pts[0].y * size + 1f)
            return p
        }
        p.moveTo(pts[0].x * size, pts[0].y * size)
        for (i in 1 until pts.size) {
            val prev = pts[i - 1]
            val cur = pts[i]
            p.quadTo(
                prev.x * size,
                prev.y * size,
                (prev.x + cur.x) * 0.5f * size,
                (prev.y + cur.y) * 0.5f * size
            )
        }
        p.lineTo(pts.last().x * size, pts.last().y * size)
        return p
    }

    strokes.forEach { st ->
        val base = if (st.brush == ArtBrush.ERASER) bgColor else st.color
        val wPx = st.widthPx * scale
        val transformedSets = mutableListOf<List<Offset>>()
        when {
            st.symmetryFolds <= 1 -> transformedSets.add(st.points)
            st.symmetryFolds == 2 -> {
                transformedSets.add(st.points)
                transformedSets.add(st.points.map { Offset(1f - it.x, it.y) })
            }
            else -> {
                for (k in 0 until st.symmetryFolds) {
                    val angle = 2.0 * PI * k / st.symmetryFolds
                    transformedSets.add(st.points.map { rotatePoint(it, angle) })
                    if (st.symmetryFolds >= 6) {
                        transformedSets.add(st.points.map { rotatePoint(Offset(1f - it.x, it.y), angle) })
                    }
                }
            }
        }

        transformedSets.forEach { pts ->
            val path = makeAndroidPath(pts)
            when (st.brush) {
                ArtBrush.NEON -> {
                    paint.pathEffect = null
                    paint.maskFilter = BlurMaskFilter((wPx * 1.4f).coerceAtLeast(2f), BlurMaskFilter.Blur.NORMAL)
                    paint.color = base.copy(alpha = 0.7f * st.alpha).toArgb()
                    paint.strokeWidth = wPx * 2.2f
                    canvas.drawPath(path, paint)

                    paint.maskFilter = null
                    paint.color = android.graphics.Color.WHITE
                    paint.alpha = (235 * st.alpha).toInt().coerceIn(0, 255)
                    paint.strokeWidth = wPx * 0.65f
                    canvas.drawPath(path, paint)
                }
                ArtBrush.DASH -> {
                    paint.maskFilter = null
                    paint.pathEffect = DashPathEffect(floatArrayOf(wPx * 2.2f, wPx * 1.8f), 0f)
                    paint.color = base.copy(alpha = st.alpha).toArgb()
                    paint.strokeWidth = wPx
                    canvas.drawPath(path, paint)
                }
                else -> {
                    paint.maskFilter = null
                    paint.pathEffect = null
                    paint.color = base.copy(alpha = st.alpha).toArgb()
                    paint.strokeWidth = wPx
                    canvas.drawPath(path, paint)
                }
            }
        }
    }
    return bmp
}
