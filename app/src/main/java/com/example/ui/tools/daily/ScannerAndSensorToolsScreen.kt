package com.example.ui.tools.daily

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.util.ImageExportUtils
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.log10
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrBarcodeScannerScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var previewBmp by remember { mutableStateOf<Bitmap?>(null) }
    var decodedResult by remember { mutableStateOf<String?>(null) }
    var decodedFormat by remember { mutableStateOf("") }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }

    fun scanBitmap(bmp: Bitmap) {
        scope.launch(Dispatchers.Default) {
            val scaled = if (bmp.width > 1200 || bmp.height > 1200) {
                val factor = 1200f / maxOf(bmp.width, bmp.height)
                Bitmap.createScaledBitmap(bmp, (bmp.width * factor).toInt(), (bmp.height * factor).toInt(), true)
            } else bmp
            val pixels = IntArray(scaled.width * scaled.height)
            scaled.getPixels(pixels, 0, scaled.width, 0, 0, scaled.width, scaled.height)
            val source = RGBLuminanceSource(scaled.width, scaled.height, pixels)
            val result = runCatching {
                MultiFormatReader().decode(BinaryBitmap(HybridBinarizer(source)))
            }.getOrNull()
            withContext(Dispatchers.Main) {
                previewBmp = scaled
                if (result != null) {
                    decodedResult = result.text
                    decodedFormat = result.barcodeFormat.name
                } else {
                    decodedResult = null
                    Toast.makeText(context, "No QR or Barcode detected in this image", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    val galleryPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) scanBitmap(bmp)
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = cameraUri
        if (ok && uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) scanBitmap(bmp)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("QR & Barcode Scanner", fontWeight = FontWeight.Bold) },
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
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val file = File(File(context.cacheDir, "images").apply { mkdirs() }, "qr_scan_${System.currentTimeMillis()}.jpg")
                            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                            cameraUri = uri
                            cameraLauncher.launch(uri)
                        },
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Camera", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { galleryPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                        modifier = Modifier.weight(1f).height(50.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Gallery", fontWeight = FontWeight.Bold)
                    }
                }
            }
            if (previewBmp != null) {
                item {
                    Image(
                        bitmap = previewBmp!!.asImageBitmap(),
                        contentDescription = "Scanned Image",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth().height(200.dp).clip(RoundedCornerShape(14.dp))
                    )
                }
            }
            if (decodedResult != null) {
                val text = decodedResult!!
                val isLink = text.startsWith("http://") || text.startsWith("https://") || text.startsWith("upi://")
                item {
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Detected Format: $decodedFormat", fontSize = 12.sp, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                            Text(text, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(onClick = { ImageExportUtils.copyToClipboard(context, text, "Scanned QR") }, modifier = Modifier.weight(1f).height(48.dp)) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy")
                                }
                                if (isLink) {
                                    OutlinedButton(onClick = {
                                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(text))) }
                                    }, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Icon(Icons.Default.OpenInBrowser, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Open")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompassAndLevelScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var tiltXDeg by remember { mutableFloatStateOf(0f) }
    var tiltYDeg by remember { mutableFloatStateOf(0f) }
    var hasMag by remember { mutableStateOf(true) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val accel = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val mag = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        hasMag = mag != null
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasAccel = false
        var hasGeo = false

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        System.arraycopy(event.values, 0, gravity, 0, 3)
                        hasAccel = true
                        tiltXDeg = Math.toDegrees(atan2(event.values[0].toDouble(), sqrt((event.values[1] * event.values[1] + event.values[2] * event.values[2]).toDouble()))).toFloat()
                        tiltYDeg = Math.toDegrees(atan2(event.values[1].toDouble(), sqrt((event.values[0] * event.values[0] + event.values[2] * event.values[2]).toDouble()))).toFloat()
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                        hasGeo = true
                    }
                }
                if (hasAccel && hasGeo) {
                    val r = FloatArray(9)
                    val i = FloatArray(9)
                    if (SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) {
                        val orient = FloatArray(3)
                        SensorManager.getOrientation(r, orient)
                        val deg = ((Math.toDegrees(orient[0].toDouble()) + 360.0) % 360.0).toFloat()
                        azimuthDeg = azimuthDeg + 0.25f * (deg - azimuthDeg)
                    }
                }
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        accel?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        mag?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
        onDispose { sm.unregisterListener(listener) }
    }

    val dirLabel = when (((azimuthDeg + 22.5f) % 360f / 45f).toInt()) {
        0 -> "N"; 1 -> "NE"; 2 -> "E"; 3 -> "SE"; 4 -> "S"; 5 -> "SW"; 6 -> "W"; else -> "NW"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Compass & Spirit Level", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                if (hasMag) "${azimuthDeg.toInt()}° $dirLabel" else "Level Mode (No Magnetometer)",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Canvas(modifier = Modifier.size(220.dp)) {
                val r = size.minDimension / 2f
                drawCircle(Color(0xFF1E293B), radius = r, style = Stroke(width = 8f))
                rotate(-azimuthDeg) {
                    drawLine(Color(0xFFEF4444), center, Offset(center.x, center.y - r + 24f), strokeWidth = 10f)
                    drawLine(Color(0xFF94A3B8), center, Offset(center.x, center.y + r - 24f), strokeWidth = 8f)
                }
                drawCircle(Color(0xFFF59E0B), radius = 12f)
            }

            Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    val isFlat = abs(tiltXDeg) < 1.5f && abs(tiltYDeg) < 1.5f
                    Text(
                        if (isFlat) "SURFACE LEVEL (0.0°)" else "X: ${String.format("%.1f°", tiltXDeg)} • Y: ${String.format("%.1f°", tiltYDeg)}",
                        fontWeight = FontWeight.Bold,
                        color = if (isFlat) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(10.dp))
                    Canvas(modifier = Modifier.size(130.dp)) {
                        val cr = size.minDimension / 2f
                        drawCircle(Color.Gray.copy(alpha = 0.25f), radius = cr, style = Stroke(width = 4f))
                        drawCircle(Color.Gray.copy(alpha = 0.35f), radius = 22f, style = Stroke(width = 2f))
                        val bx = (center.x - (tiltXDeg / 45f) * (cr - 18f)).coerceIn(18f, size.width - 18f)
                        val by = (center.y + (tiltYDeg / 45f) * (cr - 18f)).coerceIn(18f, size.height - 18f)
                        drawCircle(if (isFlat) EmeraldSuccess else GoldAccent, radius = 18f, center = Offset(bx, by))
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SoundDecibelMeterScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var hasMicPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED)
    }
    var isListening by remember { mutableStateOf(false) }
    var currentDb by remember { mutableDoubleStateOf(0.0) }
    var peakDb by remember { mutableDoubleStateOf(0.0) }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        hasMicPermission = granted
        if (granted) isListening = true
    }

    @SuppressLint("MissingPermission")
    LaunchedEffect(hasMicPermission, isListening) {
        if (!hasMicPermission || !isListening) return@LaunchedEffect
        withContext(Dispatchers.IO) {
            val sampleRate = 44100
            val minBuf = AudioRecord.getMinBufferSize(sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val recorder = runCatching {
                AudioRecord(MediaRecorder.AudioSource.MIC, sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, minBuf.coerceAtLeast(2048))
            }.getOrNull() ?: return@withContext

            val buffer = ShortArray(minBuf.coerceAtLeast(1024))
            runCatching { recorder.startRecording() }
            try {
                while (isActive && isListening) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        var sumSq = 0.0
                        for (i in 0 until read) {
                            val s = buffer[i].toDouble()
                            sumSq += s * s
                        }
                        val rms = sqrt(sumSq / read).coerceAtLeast(1.0)
                        val db = (20.0 * log10(rms)).coerceIn(20.0, 115.0)
                        withContext(Dispatchers.Main) {
                            currentDb = db
                            if (db > peakDb) peakDb = db
                        }
                    }
                }
            } finally {
                runCatching { recorder.stop(); recorder.release() }
            }
        }
    }

    val envLabel = when {
        currentDb < 40 -> "Quiet Room / Library"
        currentDb < 65 -> "Normal Conversation / Office"
        currentDb < 85 -> "Busy Traffic / Loud"
        else -> "Very Loud Noise!"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sound Decibel (dB) Meter", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${currentDb.toInt()} dB", fontSize = 44.sp, fontWeight = FontWeight.ExtraBold, color = if (currentDb > 80) MaterialTheme.colorScheme.error else EmeraldSuccess)
                    Text(envLabel, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    LinearProgressIndicator(progress = { (currentDb / 110.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(10.dp))
                    Text("Peak Recorded: ${peakDb.toInt()} dB", fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            Button(
                onClick = {
                    if (!hasMicPermission) {
                        permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    } else {
                        isListening = !isListening
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Mic, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(if (isListening) "Stop Measuring" else "Start Live Sound Meter", fontWeight = FontWeight.Bold)
            }
        }
    }
}
