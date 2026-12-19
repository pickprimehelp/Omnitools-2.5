package com.example.ui.tools.art

import android.graphics.Bitmap
import android.graphics.LinearGradient
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.SweepGradient
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.WatermarkExportBar
import com.example.util.ImageExportUtils
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val PixelPalette = listOf(
    Color(0xFF0F172A),
    Color(0xFFFFFFFF),
    Color(0xFFEF4444),
    Color(0xFFF97316),
    Color(0xFFFACC15),
    Color(0xFF22C55E),
    Color(0xFF06B6D4),
    Color(0xFF3B82F6),
    Color(0xFF8B5CF6),
    Color(0xFFEC4899),
    Color(0xFF92400E),
    Color(0xFF94A3B8)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PixelArtStudioScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var gridDim by remember { mutableIntStateOf(12) }
    val pixels = remember(gridDim) {
        mutableStateListOf<Color>().apply {
            repeat(gridDim * gridDim) { add(Color.White) }
        }
    }
    var selectedColor by remember { mutableStateOf(Color(0xFFEC4899)) }
    var isEraser by remember { mutableStateOf(false) }
    var isFillBucket by remember { mutableStateOf(false) }
    var mirrorX by remember { mutableStateOf(true) }
    var showGridLines by remember { mutableStateOf(true) }
    var hasWatermark by remember { mutableStateOf(true) }
    var boxSize by remember { mutableStateOf(IntSize(1, 1)) }

    fun paintAt(pos: Offset) {
        val col = ((pos.x / boxSize.width.coerceAtLeast(1)) * gridDim).toInt().coerceIn(0, gridDim - 1)
        val row = ((pos.y / boxSize.height.coerceAtLeast(1)) * gridDim).toInt().coerceIn(0, gridDim - 1)
        val target = if (isEraser) Color.White else selectedColor
        if (isFillBucket) {
            val old = pixels[row * gridDim + col]
            if (old == target) return
            val queue = ArrayDeque<Pair<Int, Int>>()
            queue.add(row to col)
            while (queue.isNotEmpty()) {
                val (r, c) = queue.removeFirst()
                val idx = r * gridDim + c
                if (pixels[idx] != old) continue
                pixels[idx] = target
                if (r > 0) queue.add(r - 1 to c)
                if (r < gridDim - 1) queue.add(r + 1 to c)
                if (c > 0) queue.add(r to c - 1)
                if (c < gridDim - 1) queue.add(r to c + 1)
            }
        } else {
            pixels[row * gridDim + col] = target
            if (mirrorX) {
                pixels[row * gridDim + (gridDim - 1 - col)] = target
            }
        }
    }

    fun renderPixelBitmap(includeWm: Boolean): Bitmap {
        val outSize = 1080
        val bmp = Bitmap.createBitmap(outSize, outSize, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val cell = outSize.toFloat() / gridDim
        val p = android.graphics.Paint()
        for (r in 0 until gridDim) {
            for (c in 0 until gridDim) {
                p.color = pixels[r * gridDim + c].toArgb()
                canvas.drawRect(c * cell, r * cell, (c + 1) * cell + 0.5f, (r + 1) * cell + 0.5f, p)
            }
        }
        return if (includeWm) ImageExportUtils.applyCornerWatermark(bmp) else bmp
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pixel Art & Sprite Studio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = {
                        for (i in pixels.indices) pixels[i] = Color.White
                    }) {
                        Icon(Icons.Default.DeleteOutline, contentDescription = "Clear Grid")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .onSizeChanged { boxSize = it }
                            .pointerInput(gridDim, selectedColor, isEraser, isFillBucket, mirrorX) {
                                detectTapGestures { paintAt(it) }
                            }
                            .pointerInput(gridDim, selectedColor, isEraser, isFillBucket, mirrorX) {
                                detectDragGestures { change, _ ->
                                    change.consume()
                                    if (!isFillBucket) paintAt(change.position)
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cellW = size.width / gridDim
                            val cellH = size.height / gridDim
                            for (r in 0 until gridDim) {
                                for (c in 0 until gridDim) {
                                    drawRect(
                                        color = pixels[r * gridDim + c],
                                        topLeft = Offset(c * cellW, r * cellH),
                                        size = Size(cellW + 0.5f, cellH + 0.5f)
                                    )
                                }
                            }
                            if (showGridLines) {
                                val line = Color.Gray.copy(alpha = 0.25f)
                                for (i in 0..gridDim) {
                                    drawLine(line, Offset(i * cellW, 0f), Offset(i * cellW, size.height), 1f)
                                    drawLine(line, Offset(0f, i * cellH), Offset(size.width, i * cellH), 1f)
                                }
                            }
                            if (mirrorX) {
                                drawLine(
                                    Color(0xFFEC4899).copy(alpha = 0.55f),
                                    Offset(size.width / 2f, 0f),
                                    Offset(size.width / 2f, size.height),
                                    3f
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(8, 12, 16).forEach { dim ->
                        FilterChip(
                            selected = gridDim == dim,
                            onClick = { gridDim = dim },
                            label = { Text("${dim}×${dim}", fontSize = 12.sp) }
                        )
                    }
                    FilterChip(
                        selected = isFillBucket,
                        onClick = { isFillBucket = !isFillBucket; isEraser = false },
                        label = { Text("Fill", fontSize = 12.sp) }
                    )
                    FilterChip(
                        selected = isEraser,
                        onClick = { isEraser = !isEraser; isFillBucket = false },
                        label = { Text("Erase", fontSize = 12.sp) }
                    )
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mirror X (Symmetric Characters)", fontSize = 13.sp)
                    Switch(checked = mirrorX, onCheckedChange = { mirrorX = it })
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Show Pixel Grid Lines", fontSize = 13.sp)
                    Switch(checked = showGridLines, onCheckedChange = { showGridLines = it })
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PixelPalette) { c ->
                        val active = !isEraser && selectedColor == c
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable {
                                    selectedColor = c
                                    isEraser = false
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        if (active) 3.dp else 1.dp,
                                        if (active) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.45f),
                                        CircleShape
                                    )
                            )
                        }
                    }
                }
            }

            item {
                WatermarkExportBar(
                    hasWatermark = hasWatermark,
                    onWatermarkUnlocked = { hasWatermark = false },
                    onExportSave = { wm -> ImageExportUtils.saveBitmapToGallery(context, renderPixelBitmap(wm), "OmniTools_Pixel") },
                    onExportShare = { wm -> ImageExportUtils.shareBitmap(context, renderPixelBitmap(wm), "Pixel Art Creation") }
                )
            }
        }
    }
}

private data class GradientPreset(
    val name: String,
    val c1: Color,
    val c2: Color,
    val c3: Color
)

private val GradientPresets = listOf(
    GradientPreset("Aurora", Color(0xFF4F46E5), Color(0xFF9333EA), Color(0xFFEC4899)),
    GradientPreset("Sunset", Color(0xFFFF512F), Color(0xFFDD2476), Color(0xFF311B92)),
    GradientPreset("Ocean", Color(0xFF0F172A), Color(0xFF0284C7), Color(0xFF2DD4BF)),
    GradientPreset("Emerald", Color(0xFF064E3B), Color(0xFF10B981), Color(0xFFA7F3D0)),
    GradientPreset("Royal Gold", Color(0xFF1E1B4B), Color(0xFF6D28D9), Color(0xFFF59E0B)),
    GradientPreset("Peach Pop", Color(0xFFFF9A9E), Color(0xFFFECFEF), Color(0xFFFAD0C4))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GradientWallpaperStudioScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var presetIndex by remember { mutableIntStateOf(0) }
    var gradientType by remember { mutableIntStateOf(0) } // 0=Linear, 1=Radial, 2=Sweep
    var angleDeg by remember { mutableFloatStateOf(135f) }
    var hasWatermark by remember { mutableStateOf(true) }

    val preset = GradientPresets[presetIndex]
    val cssCode = remember(presetIndex, gradientType, angleDeg) {
        val h1 = colorToHex(preset.c1)
        val h2 = colorToHex(preset.c2)
        val h3 = colorToHex(preset.c3)
        when (gradientType) {
            0 -> "background: linear-gradient(${angleDeg.toInt()}deg, $h1, $h2, $h3);"
            1 -> "background: radial-gradient(circle at center, $h1, $h2, $h3);"
            else -> "background: conic-gradient(from ${angleDeg.toInt()}deg, $h1, $h2, $h3, $h1);"
        }
    }

    fun renderWallpaper(includeWm: Boolean): Bitmap {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bmp)
        val colors = intArrayOf(preset.c1.toArgb(), preset.c2.toArgb(), preset.c3.toArgb())
        val shader = when (gradientType) {
            0 -> {
                val rad = angleDeg * PI / 180.0
                val cx = w / 2f
                val cy = h / 2f
                val dx = (cos(rad) * w * 0.7f).toFloat()
                val dy = (sin(rad) * h * 0.7f).toFloat()
                LinearGradient(cx - dx, cy - dy, cx + dx, cy + dy, colors, null, Shader.TileMode.CLAMP)
            }
            1 -> RadialGradient(w / 2f, h * 0.45f, h * 0.65f, colors, null, Shader.TileMode.CLAMP)
            else -> SweepGradient(w / 2f, h / 2f, intArrayOf(preset.c1.toArgb(), preset.c2.toArgb(), preset.c3.toArgb(), preset.c1.toArgb()), null)
        }
        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            this.shader = shader
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), paint)
        return if (includeWm) ImageExportUtils.applyCornerWatermark(bmp) else bmp
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gradient & Wallpaper Studio", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(260.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            when (gradientType) {
                                0 -> Brush.linearGradient(listOf(preset.c1, preset.c2, preset.c3))
                                1 -> Brush.radialGradient(listOf(preset.c1, preset.c2, preset.c3))
                                else -> Brush.sweepGradient(listOf(preset.c1, preset.c2, preset.c3, preset.c1))
                            }
                        )
                        .padding(16.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        "${preset.name} • 1080×1920 HD",
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GradientPresets.indices.toList()) { idx ->
                        FilterChip(
                            selected = presetIndex == idx,
                            onClick = { presetIndex = idx },
                            label = { Text(GradientPresets[idx].name, fontSize = 12.sp) }
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Linear", "Radial", "Sweep/Conic").forEachIndexed { i, lbl ->
                        FilterChip(
                            selected = gradientType == i,
                            onClick = { gradientType = i },
                            label = { Text(lbl, fontSize = 12.sp) }
                        )
                    }
                }
            }

            item {
                Column {
                    Text("Gradient Angle: ${angleDeg.toInt()}°", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    Slider(value = angleDeg, onValueChange = { angleDeg = it }, valueRange = 0f..360f)
                }
            }

            item {
                Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Ready-to-Use CSS Code", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        Text(cssCode, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp)
                        Button(
                            onClick = { ImageExportUtils.copyToClipboard(context, cssCode, "CSS Gradient") },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Default.ContentCopy, contentDescription = null)
                            Spacer(Modifier.width(6.dp))
                            Text("Copy CSS Code", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                WatermarkExportBar(
                    hasWatermark = hasWatermark,
                    onWatermarkUnlocked = { hasWatermark = false },
                    saveLabel = "Save Wallpaper",
                    onExportSave = { wm -> ImageExportUtils.saveBitmapToGallery(context, renderWallpaper(wm), "OmniTools_Wallpaper") },
                    onExportShare = { wm -> ImageExportUtils.shareBitmap(context, renderWallpaper(wm), "HD Gradient Wallpaper") }
                )
            }
        }
    }
}

private fun colorToHex(color: Color): String {
    val rgb = color.toArgb() and 0xFFFFFF
    return String.format("#%06X", rgb)
}
