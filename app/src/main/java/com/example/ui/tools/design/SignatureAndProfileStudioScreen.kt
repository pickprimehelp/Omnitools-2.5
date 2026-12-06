package com.example.ui.tools.design

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.SweepGradient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas as ComposeCanvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.WatermarkExportBar
import com.example.util.ImageExportUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class SignStroke(val points: List<Offset>, val color: Int, val width: Float)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignaturePadScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val strokes = remember { mutableStateListOf<SignStroke>() }
    val activePoints = remember { mutableStateListOf<Offset>() }
    var inkColor by remember { mutableIntStateOf(AndroidColor.rgb(15, 23, 42)) }
    var strokeWidth by remember { mutableFloatStateOf(9f) }
    var padSize by remember { mutableStateOf(IntSize(800, 500)) }
    var transparentBg by remember { mutableStateOf(true) }

    fun exportBitmap(): Bitmap {
        val w = padSize.width.coerceAtLeast(800)
        val h = padSize.height.coerceAtLeast(450)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        if (!transparentBg) canvas.drawColor(AndroidColor.WHITE)
        strokes.forEach { s ->
            if (s.points.size >= 2) {
                val path = Path().apply {
                    moveTo(s.points.first().x, s.points.first().y)
                    for (i in 1 until s.points.size) lineTo(s.points[i].x, s.points[i].y)
                }
                canvas.drawPath(path, Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = s.color
                    style = Paint.Style.STROKE
                    this.strokeWidth = s.width
                    strokeCap = Paint.Cap.ROUND
                    strokeJoin = Paint.Join.ROUND
                })
            }
        }
        return bmp
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Digital Signature Pad", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Draw your signature cleanly inside the pad below:", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Card(
                modifier = Modifier.fillMaxWidth().height(250.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
            ) {
                ComposeCanvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.White)
                        .onSizeChanged { padSize = it }
                        .pointerInput(inkColor, strokeWidth) {
                            detectDragGestures(
                                onDragStart = { start ->
                                    activePoints.clear()
                                    activePoints.add(start)
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activePoints.add(change.position)
                                },
                                onDragEnd = {
                                    if (activePoints.size > 1) {
                                        strokes.add(SignStroke(activePoints.toList(), inkColor, strokeWidth))
                                    }
                                    activePoints.clear()
                                }
                            )
                        }
                ) {
                    fun drawPts(pts: List<Offset>, c: Int, w: Float) {
                        if (pts.size < 2) return
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                        }
                        drawPath(path, Color(c), style = Stroke(width = w, cap = StrokeCap.Round, join = StrokeJoin.Round))
                    }
                    strokes.forEach { drawPts(it.points, it.color, it.width) }
                    drawPts(activePoints, inkColor, strokeWidth)
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = inkColor == AndroidColor.rgb(15, 23, 42), onClick = { inkColor = AndroidColor.rgb(15, 23, 42) }, label = { Text("Black Ink") })
                FilterChip(selected = inkColor == AndroidColor.rgb(29, 78, 216), onClick = { inkColor = AndroidColor.rgb(29, 78, 216) }, label = { Text("Blue Ink") })
                FilterChip(selected = transparentBg, onClick = { transparentBg = !transparentBg }, label = { Text(if (transparentBg) "Transparent PNG" else "White BG") })
            }

            Column {
                Text("Pen Thickness: ${strokeWidth.toInt()} px", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                Slider(value = strokeWidth, onValueChange = { strokeWidth = it }, valueRange = 4f..22f)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = { if (strokes.isNotEmpty()) strokes.removeAt(strokes.lastIndex) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Undo")
                }
                OutlinedButton(
                    onClick = { strokes.clear(); activePoints.clear() },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Default.DeleteSweep, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Clear")
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        if (strokes.isEmpty()) Toast.makeText(context, "Please draw a signature first", Toast.LENGTH_SHORT).show()
                        else ImageExportUtils.saveBitmapToGallery(context, exportBitmap(), "OmniTools_Signature")
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Default.Download, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Save PNG", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        if (strokes.isEmpty()) Toast.makeText(context, "Please draw a signature first", Toast.LENGTH_SHORT).show()
                        else ImageExportUtils.shareBitmap(context, exportBitmap(), "Digital Signature")
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("Share Sign", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DpBorderAndGridScreen(isGridMode: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var ringStyle by remember { mutableIntStateOf(0) }
    var ringThickness by remember { mutableFloatStateOf(42f) }
    var gridRows by remember { mutableIntStateOf(3) }
    var hasWatermark by remember { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) withContext(Dispatchers.Main) { sourceBitmap = bmp }
            }
        }
    }

    val dpPreview = remember(sourceBitmap, ringStyle, ringThickness, hasWatermark) {
        if (!isGridMode && sourceBitmap != null) {
            renderDpBorder(sourceBitmap!!, ringStyle, ringThickness, hasWatermark)
        } else null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isGridMode) "Instagram Grid Splitter" else "Profile DP Frame Maker", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Button(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (sourceBitmap == null) "Select Photo from Gallery" else "Change Photo", fontWeight = FontWeight.Bold)
                }
            }

            if (sourceBitmap != null) {
                if (isGridMode) {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1 to "3x1 Banner", 2 to "3x2 Grid", 3 to "3x3 Square").forEach { (r, label) ->
                                FilterChip(selected = gridRows == r, onClick = { gridRows = r }, label = { Text(label) })
                            }
                        }
                    }
                    item {
                        Box(modifier = Modifier.fillMaxWidth().aspectRatio(3f / gridRows.toFloat()).clip(RoundedCornerShape(12.dp))) {
                            Image(
                                bitmap = sourceBitmap!!.asImageBitmap(),
                                contentDescription = "Grid Preview",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            ComposeCanvas(modifier = Modifier.fillMaxSize()) {
                                for (c in 1..2) {
                                    val x = size.width * c / 3f
                                    drawLine(Color.White, Offset(x, 0f), Offset(x, size.height), strokeWidth = 4f)
                                }
                                for (r in 1 until gridRows) {
                                    val y = size.height * r / gridRows.toFloat()
                                    drawLine(Color.White, Offset(0f, y), Offset(size.width, y), strokeWidth = 4f)
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                scope.launch(Dispatchers.IO) {
                                    val bmp = sourceBitmap!!
                                    val tileW = bmp.width / 3
                                    val tileH = bmp.height / gridRows
                                    var saved = 0
                                    for (r in 0 until gridRows) {
                                        for (c in 0 until 3) {
                                            val tile = Bitmap.createBitmap(bmp, c * tileW, r * tileH, tileW, tileH)
                                            if (ImageExportUtils.saveBitmapToGallery(context, tile, "OmniTools_Grid_${r + 1}_${c + 1}")) saved++
                                        }
                                    }
                                    withContext(Dispatchers.Main) {
                                        Toast.makeText(context, "Saved $saved grid tiles to Gallery!", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.GridView, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Split & Save All ${gridRows * 3} Tiles", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    item {
                        dpPreview?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = "DP Preview",
                                modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp))
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Instagram Glow", "Royal Gold", "Neon Cyan", "Tricolor").forEachIndexed { idx, name ->
                                FilterChip(selected = ringStyle == idx, onClick = { ringStyle = idx }, label = { Text(name, fontSize = 11.5.sp) })
                            }
                        }
                    }
                    item {
                        Column {
                            Text("Border Thickness: ${ringThickness.toInt()}px", fontSize = 12.sp)
                            Slider(value = ringThickness, onValueChange = { ringThickness = it }, valueRange = 18f..90f)
                        }
                    }
                    item {
                        WatermarkExportBar(
                            hasWatermark = hasWatermark,
                            onWatermarkUnlocked = { hasWatermark = false },
                            onExportSave = { wm ->
                                ImageExportUtils.saveBitmapToGallery(context, renderDpBorder(sourceBitmap!!, ringStyle, ringThickness, wm), "OmniTools_DP")
                            },
                            onExportShare = { wm ->
                                ImageExportUtils.shareBitmap(context, renderDpBorder(sourceBitmap!!, ringStyle, ringThickness, wm), "Profile DP")
                            }
                        )
                    }
                }
            }
        }
    }
}

private fun renderDpBorder(source: Bitmap, styleIdx: Int, borderPx: Float, includeWatermark: Boolean): Bitmap {
    val size = 1000
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val ringColors = when (styleIdx) {
        1 -> intArrayOf(AndroidColor.rgb(217, 119, 6), AndroidColor.rgb(253, 224, 71), AndroidColor.rgb(180, 83, 9), AndroidColor.rgb(217, 119, 6))
        2 -> intArrayOf(AndroidColor.rgb(6, 182, 212), AndroidColor.rgb(59, 130, 246), AndroidColor.rgb(168, 85, 247), AndroidColor.rgb(6, 182, 212))
        3 -> intArrayOf(AndroidColor.rgb(255, 153, 51), AndroidColor.WHITE, AndroidColor.rgb(19, 136, 8), AndroidColor.rgb(255, 153, 51))
        else -> intArrayOf(AndroidColor.rgb(253, 29, 29), AndroidColor.rgb(252, 176, 69), AndroidColor.rgb(131, 58, 180), AndroidColor.rgb(253, 29, 29))
    }

    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = SweepGradient(size / 2f, size / 2f, ringColors, null)
    }
    canvas.drawCircle(size / 2f, size / 2f, size / 2f - 10f, ringPaint)

    val innerRadius = size / 2f - 10f - borderPx
    val clipPath = Path().apply { addCircle(size / 2f, size / 2f, innerRadius, Path.Direction.CW) }
    canvas.save()
    canvas.clipPath(clipPath)
    val d = innerRadius * 2f
    val scale = maxOf(d / source.width, d / source.height)
    val dw = source.width * scale
    val dh = source.height * scale
    canvas.drawBitmap(source, null, RectF(size / 2f - dw / 2f, size / 2f - dh / 2f, size / 2f + dw / 2f, size / 2f + dh / 2f), Paint(Paint.FILTER_BITMAP_FLAG))
    canvas.restore()

    return if (includeWatermark) ImageExportUtils.applyCornerWatermark(bmp) else bmp
}
