package com.example.ui.tools.image

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.ExifInterface
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.ImageExportUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ColorPickerAndExifScreen(isExifMode: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var palette by remember { mutableStateOf<List<Int>>(emptyList()) }
    var exifItems by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                val colors = if (bmp != null) extractPalette(bmp) else emptyList()
                val exifList = mutableListOf<Pair<String, String>>()
                if (bmp != null) {
                    exifList.add("Resolution" to "${bmp.width} × ${bmp.height} px")
                    exifList.add("Megapixels" to String.format("%.2f MP", (bmp.width * bmp.height) / 1_000_000f))
                }
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        val exif = ExifInterface(stream)
                        val make = exif.getAttribute(ExifInterface.TAG_MAKE)
                        val model = exif.getAttribute(ExifInterface.TAG_MODEL)
                        val date = exif.getAttribute(ExifInterface.TAG_DATETIME)
                        val iso = exif.getAttribute(ExifInterface.TAG_ISO_SPEED_RATINGS)
                        val focal = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH)
                        if (!make.isNullOrBlank()) exifList.add("Device Make" to make)
                        if (!model.isNullOrBlank()) exifList.add("Camera Model" to model)
                        if (!date.isNullOrBlank()) exifList.add("Capture Time" to date)
                        if (!iso.isNullOrBlank()) exifList.add("ISO Speed" to iso)
                        if (!focal.isNullOrBlank()) exifList.add("Focal Length" to focal)
                    }
                }
                if (exifList.size <= 2) exifList.add("Camera EXIF" to "No camera/GPS metadata embedded")
                withContext(Dispatchers.Main) {
                    bitmap = bmp
                    palette = colors
                    exifItems = exifList
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isExifMode) "Photo EXIF & Privacy Cleaner" else "Color Picker & Palette Studio", fontWeight = FontWeight.Bold) },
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
                    Text(if (bitmap == null) "Pick Photo to Analyze" else "Change Photo", fontWeight = FontWeight.Bold)
                }
            }
            if (bitmap != null) {
                item {
                    Image(
                        bitmap = bitmap!!.asImageBitmap(),
                        contentDescription = "Analyzed Photo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(14.dp))
                    )
                }
                if (isExifMode) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp)) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Embedded Image Metadata", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                exifItems.forEach { (k, v) ->
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(k, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(v, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                ImageExportUtils.saveBitmapToGallery(context, bitmap!!, "OmniTools_CleanNoExif", Bitmap.CompressFormat.JPEG, 96)
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.Shield, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Save Clean Privacy Copy (No EXIF/GPS)", fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    item {
                        Text("Extracted Dominant Palette (Tap to Copy HEX)", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                    items(palette.size) { idx ->
                        val c = palette[idx]
                        val hex = String.format("#%06X", 0xFFFFFF and c)
                        val r = android.graphics.Color.red(c)
                        val g = android.graphics.Color.green(c)
                        val b = android.graphics.Color.blue(c)
                        Card(
                            modifier = Modifier.fillMaxWidth().clickable { ImageExportUtils.copyToClipboard(context, hex, "HEX Color") },
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(c)))
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(hex, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text("rgb($r, $g, $b)", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun extractPalette(bitmap: Bitmap): List<Int> {
    val scaled = Bitmap.createScaledBitmap(bitmap, 48, 48, true)
    val buckets = HashMap<Int, Int>()
    for (y in 0 until scaled.height) {
        for (x in 0 until scaled.width) {
            val px = scaled.getPixel(x, y)
            val r = (android.graphics.Color.red(px) / 32) * 32 + 16
            val g = (android.graphics.Color.green(px) / 32) * 32 + 16
            val b = (android.graphics.Color.blue(px) / 32) * 32 + 16
            val q = android.graphics.Color.rgb(r.coerceIn(0, 255), g.coerceIn(0, 255), b.coerceIn(0, 255))
            buckets[q] = (buckets[q] ?: 0) + 1
        }
    }
    return buckets.entries.sortedByDescending { it.value }.take(6).map { it.key }
}
