package com.example.ui.screens

import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tools.DocumentPdfEngine
import com.example.tools.ExtendedToolsEngine
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.Locale

// ---------- PDF Tools (10 real offline tools!) ----------

@Composable
internal fun PdfToolRouterView(toolId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    when (toolId) {
        "img_to_pdf" -> {
            var pickedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
            var busy by remember { mutableStateOf(false) }
            val picker = rememberLauncherForActivityResult(
                ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
            ) { uris -> pickedUris = uris }

            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCardBox {
                    Text("Selected Photos: ${pickedUris.size}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
                    Text("Pick up to 20 photos to combine into a single clean A4 PDF.", color = StudioTextSecondary, style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChromaTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick Photos", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    if (pickedUris.isNotEmpty()) {
                        Button(
                            enabled = !busy,
                            onClick = {
                                busy = true
                                scope.launch {
                                    val file = withContext(Dispatchers.IO) { DocumentPdfEngine.createImagesPdf(context, pickedUris) }
                                    busy = false
                                    if (file != null) DocumentPdfEngine.shareFile(context, file, "application/pdf", "Images PDF")
                                    else Toast.makeText(context, "Could not create PDF", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (busy) "Building PDF…" else "Create & Share PDF", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
        "text_to_pdf" -> {
            var title by remember { mutableStateOf("My Document") }
            var body by remember { mutableStateOf("Type or paste your notes, script, essay, or application here.\n\nIt will be exported cleanly as an A4 PDF.") }
            var fontSize by remember { mutableFloatStateOf(13f) }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCardBox {
                    DocTextField("PDF Title", title, { title = it })
                    DocTextField("Document Content", body, { body = it }, minLines = 6)
                    Text("Font Size: ${fontSize.toInt()} pt", color = StudioTextPrimary, fontWeight = FontWeight.Bold)
                    Slider(value = fontSize, onValueChange = { fontSize = it }, valueRange = 9f..22f)
                    Button(
                        onClick = {
                            runCatching {
                                val f = DocumentPdfEngine.createTextPdf(context, title, body, fontSize)
                                DocumentPdfEngine.shareFile(context, f, "application/pdf", title)
                            }.onFailure { Toast.makeText(context, "PDF creation failed", Toast.LENGTH_SHORT).show() }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                        modifier = Modifier.fillMaxWidth().height(50.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Create & Share PDF", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        else -> {
            var pdfUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
            var pageCount by remember { mutableIntStateOf(0) }
            var fileSizeBytes by remember { mutableStateOf(0L) }
            var currentPage by remember { mutableIntStateOf(0) }
            var previewBmp by remember { mutableStateOf<Bitmap?>(null) }
            var fromPageText by remember { mutableStateOf("1") }
            var toPageText by remember { mutableStateOf("1") }
            var rotateDeg by remember { mutableIntStateOf(90) }
            var watermarkText by remember { mutableStateOf("CONFIDENTIAL") }
            var busy by remember { mutableStateOf(false) }

            val isMerge = toolId == "pdf_merge"
            val singlePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
                if (uri != null) {
                    pdfUris = listOf(uri)
                    currentPage = 0
                    scope.launch {
                        val info = withContext(Dispatchers.IO) { DocumentPdfEngine.getPdfPageCount(context, uri) }
                        pageCount = info?.first ?: 0
                        fileSizeBytes = info?.second ?: 0L
                        toPageText = pageCount.coerceAtLeast(1).toString()
                        previewBmp = withContext(Dispatchers.IO) { DocumentPdfEngine.renderPdfPage(context, uri, 0, 900) }
                    }
                }
            }
            val multiPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
                if (uris.isNotEmpty()) pdfUris = uris
            }

            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCardBox {
                    Button(
                        onClick = {
                            if (isMerge) multiPicker.launch(arrayOf("application/pdf"))
                            else singlePicker.launch(arrayOf("application/pdf"))
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChromaTeal),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(if (isMerge) "Select 2+ PDFs to Merge" else "Select PDF File", color = Color.Black, fontWeight = FontWeight.Bold)
                    }

                    if (pdfUris.isNotEmpty()) {
                        if (isMerge) {
                            Text("${pdfUris.size} PDF file(s) selected for merging.", color = KineYellow, fontWeight = FontWeight.Bold)
                        } else {
                            ResultStatRow("Total Pages", "$pageCount", KineYellow)
                            ResultStatRow("File Size", String.format(Locale.US, "%.1f KB", fileSizeBytes / 1024.0), ChromaTeal)
                        }
                    }
                }

                val bmp = previewBmp
                if (bmp != null && !bmp.isRecycled && !isMerge) {
                    ToolCardBox {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "PDF page preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxWidth().aspectRatio(bmp.width.toFloat() / bmp.height.coerceAtLeast(1))
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            OutlinedButton(
                                enabled = currentPage > 0,
                                onClick = {
                                    currentPage--
                                    scope.launch {
                                        previewBmp = withContext(Dispatchers.IO) { DocumentPdfEngine.renderPdfPage(context, pdfUris.first(), currentPage, 900) }
                                    }
                                }
                            ) { Text("Prev", color = Color.White) }
                            Text("Page ${currentPage + 1} / $pageCount", color = KineYellow, fontWeight = FontWeight.Bold)
                            OutlinedButton(
                                enabled = currentPage + 1 < pageCount,
                                onClick = {
                                    currentPage++
                                    scope.launch {
                                        previewBmp = withContext(Dispatchers.IO) { DocumentPdfEngine.renderPdfPage(context, pdfUris.first(), currentPage, 900) }
                                    }
                                }
                            ) { Text("Next", color = Color.White) }
                        }
                        if (toolId == "pdf_to_img" || toolId == "pdf_viewer") {
                            Button(
                                onClick = {
                                    runCatching {
                                        val f = DocumentPdfEngine.saveBitmapPng(context, bmp, "PdfPage_${currentPage + 1}")
                                        DocumentPdfEngine.shareFile(context, f, "image/png", "PDF Page Image")
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) { Text("Save & Share Current Page PNG") }
                        }
                    }
                }

                if (pdfUris.isNotEmpty() && toolId in listOf("pdf_merge", "pdf_split", "pdf_extract", "pdf_rotate", "pdf_watermark")) {
                    ToolCardBox {
                        when (toolId) {
                            "pdf_split" -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    ToolNumberField("From Page", fromPageText, { fromPageText = it.filter(Char::isDigit) }, KineYellow, Modifier.weight(1f))
                                    ToolNumberField("To Page", toPageText, { toPageText = it.filter(Char::isDigit) }, KineYellow, Modifier.weight(1f))
                                }
                            }
                            "pdf_extract" -> {
                                ToolNumberField("Page Number to Extract", fromPageText, { fromPageText = it.filter(Char::isDigit) }, KineYellow)
                            }
                            "pdf_rotate" -> {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf(90, 180, 270).forEach { deg ->
                                        FilterChip(selected = rotateDeg == deg, onClick = { rotateDeg = deg }, label = { Text("${deg}°") })
                                    }
                                }
                            }
                            "pdf_watermark" -> {
                                DocTextField("Watermark Text", watermarkText, { watermarkText = it })
                            }
                        }

                        Button(
                            enabled = !busy,
                            onClick = {
                                busy = true
                                scope.launch {
                                    val range = when (toolId) {
                                        "pdf_split" -> {
                                            val f = (fromPageText.toIntOrNull() ?: 1) - 1
                                            val t = (toPageText.toIntOrNull() ?: pageCount.coerceAtLeast(1)) - 1
                                            f.coerceAtLeast(0)..t.coerceAtLeast(f)
                                        }
                                        "pdf_extract" -> {
                                            val idx = ((fromPageText.toIntOrNull() ?: 1) - 1).coerceAtLeast(0)
                                            idx..idx
                                        }
                                        else -> null
                                    }
                                    val out = withContext(Dispatchers.IO) {
                                        DocumentPdfEngine.transformPdf(
                                            context = context,
                                            uris = pdfUris,
                                            pageRange = range,
                                            rotateDeg = if (toolId == "pdf_rotate") rotateDeg else 0,
                                            watermarkText = if (toolId == "pdf_watermark") watermarkText else null,
                                            outputName = toolId
                                        )
                                    }
                                    busy = false
                                    if (out != null) DocumentPdfEngine.shareFile(context, out, "application/pdf", "Edited PDF")
                                    else Toast.makeText(context, "Could not process PDF", Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(if (busy) "Processing…" else "Export & Share PDF", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ---------- Photo Tools (Compress, Resize, Filter, Rotate/Flip) ----------

@Composable
internal fun PhotoToolView(toolId: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var sourceBmp by remember { mutableStateOf<Bitmap?>(null) }
    var quality by remember { mutableFloatStateOf(72f) }
    var targetW by remember { mutableStateOf("800") }
    var targetH by remember { mutableStateOf("800") }
    var filterName by remember { mutableStateOf("B&W") }
    var rotDeg by remember { mutableFloatStateOf(0f) }
    var flipH by remember { mutableStateOf(false) }
    var flipV by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val bmp = withContext(Dispatchers.IO) { DocumentPdfEngine.decodeUriScaled(context, uri, 1280) }
                sourceBmp = bmp
                if (bmp != null) {
                    targetW = bmp.width.toString()
                    targetH = bmp.height.toString()
                }
            }
        }
    }

    val processedBmp = remember(sourceBmp, toolId, filterName, rotDeg, flipH, flipV) {
        val src = sourceBmp ?: return@remember null
        when (toolId) {
            "photo_filter" -> DocumentPdfEngine.applyPhotoFilter(src, filterName)
            "photo_rotate" -> DocumentPdfEngine.rotateFlipBitmap(src, rotDeg, flipH, flipV)
            else -> src
        }
    }

    val estKb = remember(processedBmp, quality, toolId) {
        val b = processedBmp ?: return@remember 0
        if (toolId != "photo_compress") return@remember 0
        val baos = ByteArrayOutputStream()
        b.compress(Bitmap.CompressFormat.JPEG, quality.toInt().coerceIn(10, 100), baos)
        baos.size() / 1024
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Button(
                onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                colors = ButtonDefaults.buttonColors(containerColor = ChromaTeal),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Select Photo", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            val bmp = processedBmp
            if (bmp != null && !bmp.isRecycled) {
                Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = "Edited photo",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth().height(240.dp).clip(RoundedCornerShape(10.dp))
                )
                Text("Resolution: ${bmp.width} × ${bmp.height}", color = StudioTextSecondary, style = MaterialTheme.typography.labelSmall)
                when (toolId) {
                    "photo_compress" -> {
                        Text("JPEG Quality: ${quality.toInt()}% (~$estKb KB)", color = KineYellow, fontWeight = FontWeight.Bold)
                        Slider(value = quality, onValueChange = { quality = it }, valueRange = 10f..100f)
                    }
                    "photo_resize" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ToolNumberField("Width px", targetW, { targetW = it.filter(Char::isDigit) }, KineYellow, Modifier.weight(1f))
                            ToolNumberField("Height px", targetH, { targetH = it.filter(Char::isDigit) }, KineYellow, Modifier.weight(1f))
                        }
                    }
                    "photo_filter" -> {
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("B&W", "Sepia", "Warm", "Cool", "Contrast", "Invert").forEach { f ->
                                FilterChip(selected = filterName == f, onClick = { filterName = f }, label = { Text(f) })
                            }
                        }
                    }
                    "photo_rotate" -> {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { rotDeg = (rotDeg + 90f) % 360f }, modifier = Modifier.weight(1f)) { Text("Rotate 90°", color = Color.White) }
                            OutlinedButton(onClick = { flipH = !flipH }, modifier = Modifier.weight(1f)) { Text("Flip H", color = if (flipH) KineYellow else Color.White) }
                            OutlinedButton(onClick = { flipV = !flipV }, modifier = Modifier.weight(1f)) { Text("Flip V", color = if (flipV) KineYellow else Color.White) }
                        }
                    }
                }
                Button(
                    onClick = {
                        runCatching {
                            val outBmp = if (toolId == "photo_resize") {
                                val w = (targetW.toIntOrNull() ?: bmp.width).coerceIn(32, 2400)
                                val h = (targetH.toIntOrNull() ?: bmp.height).coerceIn(32, 2400)
                                Bitmap.createScaledBitmap(bmp, w, h, true)
                            } else bmp
                            val file = if (toolId == "photo_compress") {
                                DocumentPdfEngine.saveBitmapJpg(context, outBmp, "Compressed", quality.toInt())
                            } else {
                                DocumentPdfEngine.saveBitmapPng(context, outBmp, toolId)
                            }
                            DocumentPdfEngine.shareFile(context, file, if (toolId == "photo_compress") "image/jpeg" else "image/png", "Edited Photo")
                        }.onFailure { Toast.makeText(context, "Save failed", Toast.LENGTH_SHORT).show() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Save & Share Photo", fontWeight = FontWeight.Bold) }
            }
        }
    }
}

// ---------- Advanced Color Tools (Gradient, Contrast, Palette) ----------

@Composable
internal fun AdvancedColorToolView(toolId: String) {
    when (toolId) {
        "gradient_gen" -> {
            var r1 by remember { mutableFloatStateOf(205f) }
            var g1 by remember { mutableFloatStateOf(26f) }
            var b1 by remember { mutableFloatStateOf(47f) }
            var r2 by remember { mutableFloatStateOf(30f) }
            var g2 by remember { mutableFloatStateOf(58f) }
            var b2 by remember { mutableFloatStateOf(138f) }
            val c1 = Color(r1.toInt(), g1.toInt(), b1.toInt())
            val c2 = Color(r2.toInt(), g2.toInt(), b2.toInt())
            val hex1 = String.format(Locale.US, "#%02X%02X%02X", r1.toInt(), g1.toInt(), b1.toInt())
            val hex2 = String.format(Locale.US, "#%02X%02X%02X", r2.toInt(), g2.toInt(), b2.toInt())
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCardBox {
                    Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(c1, c2))))
                    ResultStatRow("CSS", "linear-gradient($hex1, $hex2)", KineYellow)
                    Text("Start Color ($hex1)", color = Color.White, fontWeight = FontWeight.Bold)
                    Slider(r1, { r1 = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red))
                    Slider(g1, { g1 = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green))
                    Slider(b1, { b1 = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Blue, activeTrackColor = Color.Blue))
                    Text("End Color ($hex2)", color = Color.White, fontWeight = FontWeight.Bold)
                    Slider(r2, { r2 = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red))
                    Slider(g2, { g2 = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green))
                    Slider(b2, { b2 = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Blue, activeTrackColor = Color.Blue))
                }
            }
        }
        "contrast_check" -> {
            var fgLuma by remember { mutableFloatStateOf(255f) }
            var bgLuma by remember { mutableFloatStateOf(16f) }
            val ratio = ExtendedToolsEngine.wcagContrastRatio(
                Triple(fgLuma.toInt(), fgLuma.toInt(), fgLuma.toInt()),
                Triple(bgLuma.toInt(), bgLuma.toInt(), bgLuma.toInt())
            )
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCardBox {
                    Box(
                        Modifier.fillMaxWidth().height(90.dp).clip(RoundedCornerShape(12.dp))
                            .background(Color(bgLuma.toInt(), bgLuma.toInt(), bgLuma.toInt()))
                            .border(1.dp, StudioBorder, RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Sample Readability Text", color = Color(fgLuma.toInt(), fgLuma.toInt(), fgLuma.toInt()), fontWeight = FontWeight.Bold)
                    }
                    ResultStatRow("Contrast Ratio", String.format(Locale.US, "%.2f : 1", ratio), KineYellow)
                    ResultStatRow("WCAG AA (4.5:1)", if (ratio >= 4.5) "PASS" else "FAIL", if (ratio >= 4.5) Color(0xFF4ADE80) else CinemaCrimson)
                    ResultStatRow("WCAG AAA (7:1)", if (ratio >= 7.0) "PASS" else "FAIL", if (ratio >= 7.0) Color(0xFF4ADE80) else CinemaCrimson)
                    Text("Foreground Brightness: ${fgLuma.toInt()}", color = StudioTextPrimary)
                    Slider(fgLuma, { fgLuma = it }, valueRange = 0f..255f)
                    Text("Background Brightness: ${bgLuma.toInt()}", color = StudioTextPrimary)
                    Slider(bgLuma, { bgLuma = it }, valueRange = 0f..255f)
                }
            }
        }
        else -> {
            var palette by remember { mutableStateOf(ExtendedToolsEngine.randomPalette()) }
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ToolCardBox {
                    palette.forEach { hex ->
                        val c = Color(android.graphics.Color.parseColor(hex))
                        Row(
                            Modifier.fillMaxWidth().height(54.dp).clip(RoundedCornerShape(10.dp)).background(c).padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(hex, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                    Button(
                        onClick = { palette = ExtendedToolsEngine.randomPalette() },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) { Text("Generate New Palette") }
                }
            }
        }
    }
}
