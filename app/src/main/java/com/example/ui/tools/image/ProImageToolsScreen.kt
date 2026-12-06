package com.example.ui.tools.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Flip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.WatermarkExportBar
import com.example.util.ImageExportUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhotoCollageMakerScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var photos by remember { mutableStateOf<List<Bitmap>>(emptyList()) }
    var gapPx by remember { mutableFloatStateOf(16f) }
    var darkBg by remember { mutableStateOf(false) }
    var hasWatermark by remember { mutableStateOf(true) }

    val multiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch(Dispatchers.IO) {
                val loaded = uris.mapNotNull { uri ->
                    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                }
                if (loaded.isNotEmpty()) withContext(Dispatchers.Main) { photos = loaded }
            }
        }
    }

    val preview = remember(photos, gapPx, darkBg, hasWatermark) {
        if (photos.isNotEmpty()) renderCollage(photos, gapPx, darkBg, hasWatermark) else null
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Photo Collage Maker", fontWeight = FontWeight.Bold) },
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
                    onClick = { multiPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(50.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (photos.isEmpty()) "Select 2 to 4 Photos" else "Change Photos (${photos.size} selected)", fontWeight = FontWeight.Bold)
                }
            }
            if (preview != null) {
                item {
                    Image(
                        bitmap = preview.asImageBitmap(),
                        contentDescription = "Collage Preview",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp))
                    )
                }
                item {
                    Column {
                        Text("Grid Spacing: ${gapPx.toInt()}px", fontSize = 12.5.sp)
                        Slider(value = gapPx, onValueChange = { gapPx = it }, valueRange = 0f..48f)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Dark Frame Background", fontSize = 13.sp)
                            Switch(checked = darkBg, onCheckedChange = { darkBg = it })
                        }
                    }
                }
                item {
                    WatermarkExportBar(
                        hasWatermark = hasWatermark,
                        onWatermarkUnlocked = { hasWatermark = false },
                        onExportSave = { wm -> ImageExportUtils.saveBitmapToGallery(context, renderCollage(photos, gapPx, darkBg, wm), "OmniTools_Collage") },
                        onExportShare = { wm -> ImageExportUtils.shareBitmap(context, renderCollage(photos, gapPx, darkBg, wm), "Photo Collage") }
                    )
                }
            }
        }
    }
}

private fun renderCollage(photos: List<Bitmap>, gap: Float, darkBg: Boolean, includeWatermark: Boolean): Bitmap {
    val size = 1080
    val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    canvas.drawColor(if (darkBg) AndroidColor.rgb(15, 23, 42) else AndroidColor.WHITE)

    fun drawFit(bmp: Bitmap, rect: RectF) {
        canvas.save()
        canvas.clipRect(rect)
        val scale = maxOf(rect.width() / bmp.width, rect.height() / bmp.height)
        val dw = bmp.width * scale
        val dh = bmp.height * scale
        canvas.drawBitmap(bmp, null, RectF(rect.centerX() - dw / 2f, rect.centerY() - dh / 2f, rect.centerX() + dw / 2f, rect.centerY() + dh / 2f), Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.restore()
    }

    val half = size / 2f
    when (photos.size) {
        1 -> drawFit(photos[0], RectF(gap, gap, size - gap, size - gap))
        2 -> {
            drawFit(photos[0], RectF(gap, gap, half - gap / 2f, size - gap))
            drawFit(photos[1], RectF(half + gap / 2f, gap, size - gap, size - gap))
        }
        3 -> {
            drawFit(photos[0], RectF(gap, gap, half - gap / 2f, size - gap))
            drawFit(photos[1], RectF(half + gap / 2f, gap, size - gap, half - gap / 2f))
            drawFit(photos[2], RectF(half + gap / 2f, half + gap / 2f, size - gap, size - gap))
        }
        else -> {
            drawFit(photos[0], RectF(gap, gap, half - gap / 2f, half - gap / 2f))
            drawFit(photos[1], RectF(half + gap / 2f, gap, size - gap, half - gap / 2f))
            drawFit(photos[2], RectF(gap, half + gap / 2f, half - gap / 2f, size - gap))
            drawFit(photos[3], RectF(half + gap / 2f, half + gap / 2f, size - gap, size - gap))
        }
    }
    return if (includeWatermark) ImageExportUtils.applyCornerWatermark(out) else out
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProPhotoFiltersAndTransformScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0 = Filters Studio, 1 = Custom Watermark Adder, 2 = Rotate/Flip/Polaroid
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var source by remember { mutableStateOf<Bitmap?>(null) }
    var filterIdx by remember { mutableIntStateOf(0) }
    var brightness by remember { mutableFloatStateOf(0f) }
    var watermarkText by remember { mutableStateOf("@YourBrand • OmniTools") }
    var wmOpacity by remember { mutableFloatStateOf(160f) }
    var wmTiled by remember { mutableStateOf(false) }
    var rotationDeg by remember { mutableIntStateOf(0) }
    var flipH by remember { mutableStateOf(false) }
    var polaroidFrame by remember { mutableStateOf(false) }
    var hasWatermark by remember { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) withContext(Dispatchers.Main) { source = bmp }
            }
        }
    }

    val filterNames = listOf("Original", "Noir B&W", "Vintage Sepia", "Warm Glow", "Cool Cyan", "Vivid HDR")

    fun buildResult(includeAppWatermark: Boolean): Bitmap? {
        val src = source ?: return null
        val out = when (mode) {
            0 -> applyPhotoFilter(src, filterIdx, brightness)
            1 -> applyCustomWatermark(src, watermarkText, wmOpacity.toInt(), wmTiled)
            else -> applyRotateFlipPolaroid(src, rotationDeg, flipH, polaroidFrame)
        }
        return if (includeAppWatermark) ImageExportUtils.applyCornerWatermark(out) else out
    }

    val preview = remember(source, mode, filterIdx, brightness, watermarkText, wmOpacity, wmTiled, rotationDeg, flipH, polaroidFrame, hasWatermark) {
        buildResult(hasWatermark)
    }

    val screenTitle = when (mode) {
        0 -> "Photo Filters Studio"
        1 -> "Photo Watermark Adder"
        else -> "Rotate, Flip & Polaroid"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(screenTitle, fontWeight = FontWeight.Bold) },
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
                    Text(if (source == null) "Select Photo from Gallery" else "Change Photo", fontWeight = FontWeight.Bold)
                }
            }
            if (preview != null) {
                item {
                    Image(
                        bitmap = preview.asImageBitmap(),
                        contentDescription = "Edited Photo Preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(280.dp).clip(RoundedCornerShape(14.dp))
                    )
                }
                when (mode) {
                    0 -> item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                itemsIndexed(filterNames) { idx, name ->
                                    FilterChip(selected = filterIdx == idx, onClick = { filterIdx = idx }, label = { Text(name) })
                                }
                            }
                            Text("Brightness Adjust: ${brightness.toInt()}", fontSize = 12.5.sp)
                            Slider(value = brightness, onValueChange = { brightness = it }, valueRange = -60f..60f)
                        }
                    }
                    1 -> item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = watermarkText, onValueChange = { watermarkText = it }, label = { Text("Your Custom Watermark Text") }, modifier = Modifier.fillMaxWidth())
                            Text("Opacity: ${(wmOpacity / 255f * 100).toInt()}%", fontSize = 12.5.sp)
                            Slider(value = wmOpacity, onValueChange = { wmOpacity = it }, valueRange = 40f..240f)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Diagonal Repeat Tiled Mode", fontSize = 13.sp)
                                Switch(checked = wmTiled, onCheckedChange = { wmTiled = it })
                            }
                        }
                    }
                    else -> item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(onClick = { rotationDeg = (rotationDeg + 90) % 360 }, modifier = Modifier.weight(1f).height(48.dp)) {
                                    Icon(Icons.AutoMirrored.Filled.RotateRight, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Rotate 90° ($rotationDeg°)")
                                }
                                OutlinedButton(onClick = { flipH = !flipH }, modifier = Modifier.weight(1f).height(48.dp)) {
                                    Icon(Icons.Default.Flip, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (flipH) "Flipped H" else "Flip H")
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                                Text("Add Classic Polaroid Frame", fontSize = 13.sp)
                                Switch(checked = polaroidFrame, onCheckedChange = { polaroidFrame = it })
                            }
                        }
                    }
                }
                item {
                    WatermarkExportBar(
                        hasWatermark = hasWatermark,
                        onWatermarkUnlocked = { hasWatermark = false },
                        onExportSave = { wm -> buildResult(wm)?.let { ImageExportUtils.saveBitmapToGallery(context, it, "OmniTools_Edit") } },
                        onExportShare = { wm -> buildResult(wm)?.let { ImageExportUtils.shareBitmap(context, it, screenTitle) } }
                    )
                }
            }
        }
    }
}

private fun applyPhotoFilter(src: Bitmap, filterIdx: Int, brightness: Float): Bitmap {
    val out = Bitmap.createBitmap(src.width, src.height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    val cm = ColorMatrix()
    when (filterIdx) {
        1 -> cm.setSaturation(0f)
        2 -> cm.set(floatArrayOf(0.393f, 0.769f, 0.189f, 0f, 0f, 0.349f, 0.686f, 0.168f, 0f, 0f, 0.272f, 0.534f, 0.131f, 0f, 0f, 0f, 0f, 0f, 1f, 0f))
        3 -> cm.setScale(1.14f, 1.04f, 0.88f, 1f)
        4 -> cm.setScale(0.88f, 1.04f, 1.18f, 1f)
        5 -> {
            cm.setSaturation(1.38f)
            val c = ColorMatrix(floatArrayOf(1.18f, 0f, 0f, 0f, -18f, 0f, 1.18f, 0f, 0f, -18f, 0f, 0f, 1.18f, 0f, -18f, 0f, 0f, 0f, 1f, 0f))
            cm.postConcat(c)
        }
    }
    if (brightness != 0f) {
        cm.postConcat(ColorMatrix(floatArrayOf(1f, 0f, 0f, 0f, brightness, 0f, 1f, 0f, 0f, brightness, 0f, 0f, 1f, 0f, brightness, 0f, 0f, 0f, 1f, 0f)))
    }
    canvas.drawBitmap(src, 0f, 0f, Paint().apply { colorFilter = ColorMatrixColorFilter(cm) })
    return out
}

private fun applyCustomWatermark(src: Bitmap, text: String, alpha: Int, tiled: Boolean): Bitmap {
    val out = src.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = Canvas(out)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(alpha, 255, 255, 255)
        textSize = (minOf(out.width, out.height) * 0.052f).coerceIn(22f, 64f)
        setShadowLayer(4f, 2f, 2f, AndroidColor.argb(alpha, 0, 0, 0))
    }
    if (tiled) {
        canvas.save()
        canvas.rotate(-28f, out.width / 2f, out.height / 2f)
        val stepX = (paint.measureText(text) + 120f).coerceAtLeast(240f)
        val stepY = paint.textSize * 3.6f
        var y = -out.height.toFloat()
        while (y < out.height * 2f) {
            var x = -out.width.toFloat()
            while (x < out.width * 2f) {
                canvas.drawText(text, x, y, paint)
                x += stepX
            }
            y += stepY
        }
        canvas.restore()
    } else {
        canvas.drawText(text, 36f, out.height - 42f, paint)
    }
    return out
}

private fun applyRotateFlipPolaroid(src: Bitmap, deg: Int, flipH: Boolean, polaroid: Boolean): Bitmap {
    val matrix = Matrix().apply {
        postRotate(deg.toFloat())
        if (flipH) postScale(-1f, 1f)
    }
    val transformed = Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
    if (!polaroid) return transformed
    val pad = (minOf(transformed.width, transformed.height) * 0.06f).toInt().coerceAtLeast(24)
    val bottom = pad * 3
    val framed = Bitmap.createBitmap(transformed.width + pad * 2, transformed.height + pad + bottom, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(framed)
    canvas.drawColor(AndroidColor.rgb(250, 250, 249))
    canvas.drawBitmap(transformed, pad.toFloat(), pad.toFloat(), null)
    return framed
}
