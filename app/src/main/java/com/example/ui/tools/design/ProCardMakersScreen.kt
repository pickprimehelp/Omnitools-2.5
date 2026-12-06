package com.example.ui.tools.design

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.WatermarkExportBar
import com.example.util.ImageExportUtils
import com.google.zxing.BarcodeFormat
import com.google.zxing.MultiFormatWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitingCardMakerScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("Vikramaditya Rao") }
    var designation by remember { mutableStateOf("Founder & Creative Director") }
    var company by remember { mutableStateOf("APEX DIGITAL STUDIO") }
    var phone by remember { mutableStateOf("+91 98765 43210") }
    var email by remember { mutableStateOf("hello@apexstudio.in") }
    var website by remember { mutableStateOf("https://apexstudio.in") }
    var address by remember { mutableStateOf("Cyber Hub, Gurugram, India") }
    var themeIdx by remember { mutableIntStateOf(0) }
    var logoBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var hasWatermark by remember { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) withContext(Dispatchers.Main) { logoBitmap = bmp }
            }
        }
    }

    val palettes = listOf(
        Triple("Obsidian Gold", AndroidColor.rgb(15, 23, 42), AndroidColor.rgb(245, 158, 11)),
        Triple("Royal Indigo", AndroidColor.rgb(30, 27, 75), AndroidColor.rgb(56, 189, 248)),
        Triple("Emerald Luxe", AndroidColor.rgb(6, 78, 59), AndroidColor.rgb(251, 191, 36)),
        Triple("Pearl Minimal", AndroidColor.rgb(248, 250, 252), AndroidColor.rgb(37, 99, 235))
    )

    val preview = remember(name, designation, company, phone, email, website, address, themeIdx, logoBitmap, hasWatermark) {
        renderVisitingCard(name, designation, company, phone, email, website, address, palettes[themeIdx], logoBitmap, hasWatermark)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Visiting Card Studio", fontWeight = FontWeight.Bold) },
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
                Card(shape = RoundedCornerShape(16.dp), elevation = CardDefaults.cardElevation(4.dp)) {
                    Image(
                        bitmap = preview.asImageBitmap(),
                        contentDescription = "Visiting Card Preview",
                        contentScale = ContentScale.FillWidth,
                        modifier = Modifier.fillMaxWidth().aspectRatio(1050f / 600f).clip(RoundedCornerShape(16.dp))
                    )
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(palettes) { idx, p ->
                        FilterChip(selected = themeIdx == idx, onClick = { themeIdx = idx }, label = { Text(p.first) })
                    }
                }
            }
            item {
                Button(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (logoBitmap == null) "Add Photo / Brand Logo" else "Change Photo / Logo")
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = company, onValueChange = { company = it }, label = { Text("Company / Brand Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = designation, onValueChange = { designation = it }, label = { Text("Designation") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Email") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = website, onValueChange = { website = it }, label = { Text("Website / QR Link") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Office Address") }, modifier = Modifier.fillMaxWidth())
                }
            }
            item {
                WatermarkExportBar(
                    hasWatermark = hasWatermark,
                    onWatermarkUnlocked = { hasWatermark = false },
                    onExportSave = { wm ->
                        val bmp = renderVisitingCard(name, designation, company, phone, email, website, address, palettes[themeIdx], logoBitmap, wm)
                        ImageExportUtils.saveBitmapToGallery(context, bmp, "OmniTools_VisitingCard")
                    },
                    onExportShare = { wm ->
                        val bmp = renderVisitingCard(name, designation, company, phone, email, website, address, palettes[themeIdx], logoBitmap, wm)
                        ImageExportUtils.shareBitmap(context, bmp, "Visiting Card")
                    }
                )
            }
        }
    }
}

private fun renderVisitingCard(
    name: String,
    designation: String,
    company: String,
    phone: String,
    email: String,
    website: String,
    address: String,
    palette: Triple<String, Int, Int>,
    logo: Bitmap?,
    includeWatermark: Boolean
): Bitmap {
    val w = 1050
    val h = 600
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    val isLight = palette.first == "Pearl Minimal"
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(0f, 0f, w.toFloat(), h.toFloat(), palette.second, if (isLight) AndroidColor.rgb(226, 232, 240) else AndroidColor.BLACK, Shader.TileMode.CLAMP)
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    val accent = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = palette.third }
    canvas.drawRect(0f, 0f, 18f, h.toFloat(), accent)
    canvas.drawCircle(w - 60f, 70f, 150f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.argb(28, AndroidColor.red(palette.third), AndroidColor.green(palette.third), AndroidColor.blue(palette.third))
    })

    val fg = if (isLight) AndroidColor.rgb(15, 23, 42) else AndroidColor.WHITE
    val subFg = if (isLight) AndroidColor.rgb(71, 85, 105) else AndroidColor.rgb(203, 213, 225)

    var leftX = 64f
    if (logo != null) {
        val r = RectF(64f, 54f, 164f, 154f)
        val path = Path().apply { addRoundRect(r, 20f, 20f, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(path)
        canvas.drawBitmap(logo, null, r, Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.restore()
        leftX = 188f
    }

    canvas.drawText(company, leftX, 95f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = palette.third; textSize = 26f; typeface = Typeface.DEFAULT_BOLD; letterSpacing = 0.08f
    })
    canvas.drawText(name, 64f, 235f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fg; textSize = 48f; typeface = Typeface.DEFAULT_BOLD
    })
    canvas.drawText(designation, 64f, 282f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = palette.third; textSize = 25f; typeface = Typeface.DEFAULT_BOLD
    })
    canvas.drawLine(64f, 314f, 680f, 314f, Paint().apply { color = AndroidColor.argb(80, 148, 163, 184); strokeWidth = 2f })

    val infoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = subFg; textSize = 24f }
    canvas.drawText("Phone: $phone", 64f, 372f, infoPaint)
    canvas.drawText("Email: $email", 64f, 418f, infoPaint)
    canvas.drawText("Web: $website", 64f, 464f, infoPaint)
    canvas.drawText(address, 64f, 514f, infoPaint)

    runCatching {
        val qrContent = website.ifBlank { phone }
        val bitMatrix = MultiFormatWriter().encode(qrContent, BarcodeFormat.QR_CODE, 170, 170)
        val qrBmp = Bitmap.createBitmap(170, 170, Bitmap.Config.ARGB_8888)
        for (x in 0 until 170) for (y in 0 until 170) {
            qrBmp.setPixel(x, y, if (bitMatrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
        }
        val qrRect = RectF(w - 226f, h - 226f, w - 56f, h - 56f)
        canvas.drawRoundRect(RectF(qrRect.left - 10f, qrRect.top - 10f, qrRect.right + 10f, qrRect.bottom + 10f), 14f, 14f, Paint().apply { color = AndroidColor.WHITE })
        canvas.drawBitmap(qrBmp, null, qrRect, null)
    }

    return if (includeWatermark) ImageExportUtils.applyCornerWatermark(bmp) else bmp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CertificateMakerScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var heading by remember { mutableStateOf("CERTIFICATE OF EXCELLENCE") }
    var recipient by remember { mutableStateOf("Ananya Deshmukh") }
    var reason by remember { mutableStateOf("For outstanding leadership and completion of the Full-Stack Mobile App Bootcamp with Distinction.") }
    var issuer by remember { mutableStateOf("OmniTools Digital Academy") }
    var date by remember { mutableStateOf("05 December 2026") }
    var signText by remember { mutableStateOf("Dr. R. K. Mehta, Director") }
    var styleIdx by remember { mutableIntStateOf(0) }
    var hasWatermark by remember { mutableStateOf(true) }

    val styles = listOf("Royal Gold", "Academic Blue", "Emerald Crest")
    val preview = remember(heading, recipient, reason, issuer, date, signText, styleIdx, hasWatermark) {
        renderCertificate(heading, recipient, reason, issuer, date, signText, styleIdx, hasWatermark)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Certificate Studio", fontWeight = FontWeight.Bold) },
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
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "Certificate Preview",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1200f / 850f).clip(RoundedCornerShape(14.dp))
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    styles.forEachIndexed { i, title ->
                        FilterChip(selected = styleIdx == i, onClick = { styleIdx = i }, label = { Text(title, fontSize = 12.sp) })
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = heading, onValueChange = { heading = it }, label = { Text("Certificate Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("Recipient Name") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Achievement Description") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = issuer, onValueChange = { issuer = it }, label = { Text("Organization") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = signText, onValueChange = { signText = it }, label = { Text("Authorized Signatory") }, modifier = Modifier.fillMaxWidth())
                }
            }
            item {
                WatermarkExportBar(
                    hasWatermark = hasWatermark,
                    onWatermarkUnlocked = { hasWatermark = false },
                    onExportSave = { wm ->
                        ImageExportUtils.saveBitmapToGallery(context, renderCertificate(heading, recipient, reason, issuer, date, signText, styleIdx, wm), "OmniTools_Certificate")
                    },
                    onExportShare = { wm ->
                        ImageExportUtils.shareBitmap(context, renderCertificate(heading, recipient, reason, issuer, date, signText, styleIdx, wm), "Certificate")
                    }
                )
            }
        }
    }
}

private fun renderCertificate(
    heading: String,
    recipient: String,
    reason: String,
    issuer: String,
    date: String,
    signText: String,
    styleIdx: Int,
    includeWatermark: Boolean
): Bitmap {
    val w = 1200
    val h = 850
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(AndroidColor.rgb(255, 252, 245))

    val primary = when (styleIdx) {
        1 -> AndroidColor.rgb(30, 58, 138)
        2 -> AndroidColor.rgb(6, 78, 59)
        else -> AndroidColor.rgb(146, 64, 14)
    }
    val gold = AndroidColor.rgb(217, 119, 6)

    canvas.drawRect(28f, 28f, w - 28f, h - 28f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = primary; style = Paint.Style.STROKE; strokeWidth = 10f
    })
    canvas.drawRect(48f, 48f, w - 48f, h - 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = gold; style = Paint.Style.STROKE; strokeWidth = 3f
    })

    val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { textAlign = Paint.Align.CENTER }
    centerPaint.color = primary; centerPaint.textSize = 24f; centerPaint.typeface = Typeface.DEFAULT_BOLD
    canvas.drawText(issuer.uppercase(), w / 2f, 132f, centerPaint)

    centerPaint.color = gold; centerPaint.textSize = 46f; centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
    canvas.drawText(heading, w / 2f, 214f, centerPaint)

    centerPaint.color = AndroidColor.rgb(71, 85, 105); centerPaint.textSize = 24f; centerPaint.typeface = Typeface.DEFAULT
    canvas.drawText("PROUDLY PRESENTED TO", w / 2f, 290f, centerPaint)

    centerPaint.color = primary; centerPaint.textSize = 64f; centerPaint.typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
    canvas.drawText(recipient, w / 2f, 386f, centerPaint)

    canvas.drawLine(250f, 412f, w - 250f, 412f, Paint().apply { color = gold; strokeWidth = 3f })

    val descPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.rgb(51, 65, 85); textSize = 27f
    }
    val layout = StaticLayout.Builder.obtain(reason, 0, reason.length, descPaint, 860)
        .setAlignment(Layout.Alignment.ALIGN_CENTER).build()
    canvas.save()
    canvas.translate((w - 860f) / 2f, 456f)
    layout.draw(canvas)
    canvas.restore()

    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primary; textSize = 23f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER }
    canvas.drawLine(140f, 700f, 440f, 700f, Paint().apply { color = primary; strokeWidth = 2f })
    canvas.drawText(date, 290f, 740f, footerPaint)

    canvas.drawCircle(w / 2f, 695f, 48f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = gold })
    canvas.drawText("★", w / 2f, 712f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE; textSize = 44f; textAlign = Paint.Align.CENTER })

    canvas.drawLine(w - 440f, 700f, w - 140f, 700f, Paint().apply { color = primary; strokeWidth = 2f })
    canvas.drawText(signText, w - 290f, 740f, footerPaint)

    return if (includeWatermark) ImageExportUtils.applyCornerWatermark(bmp) else bmp
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FestivalPosterAndMemeScreen(isMemeMode: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var topText by remember(isMemeMode) { mutableStateOf(if (isMemeMode) "WHEN YOUR CODE COMPILES" else "HAPPY FESTIVE WISHES") }
    var bottomText by remember(isMemeMode) { mutableStateOf(if (isMemeMode) "ON THE VERY FIRST TRY!" else "Wishing joy, prosperity & success to your family & business!") }
    var brandName by remember(isMemeMode) { mutableStateOf(if (isMemeMode) "@omnitools_memes" else "Sharma Enterprises • +91 98765 43210") }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var themeIdx by remember { mutableIntStateOf(0) }
    var hasWatermark by remember { mutableStateOf(true) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch(Dispatchers.IO) {
                val bmp = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) }
                if (bmp != null) withContext(Dispatchers.Main) { photo = bmp }
            }
        }
    }

    val preview = remember(topText, bottomText, brandName, photo, themeIdx, isMemeMode, hasWatermark) {
        renderPosterOrMeme(topText, bottomText, brandName, photo, themeIdx, isMemeMode, hasWatermark)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isMemeMode) "Meme Studio" else "Festival Poster Maker", fontWeight = FontWeight.Bold) },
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
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "Poster Preview",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f).clip(RoundedCornerShape(16.dp))
                )
            }
            item {
                Button(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.AddPhotoAlternate, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(if (photo == null) "Select Photo / Background" else "Change Photo")
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Saffron Gold", "Royal Violet", "Emerald Fest").forEachIndexed { i, t ->
                        FilterChip(selected = themeIdx == i, onClick = { themeIdx = i }, label = { Text(t, fontSize = 12.sp) })
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = topText, onValueChange = { topText = it }, label = { Text(if (isMemeMode) "Top Caption" else "Headline / Greeting") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bottomText, onValueChange = { bottomText = it }, label = { Text(if (isMemeMode) "Bottom Punchline" else "Message / Offer") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = brandName, onValueChange = { brandName = it }, label = { Text(if (isMemeMode) "Handle / Tag" else "Business Name & Phone") }, modifier = Modifier.fillMaxWidth())
                }
            }
            item {
                WatermarkExportBar(
                    hasWatermark = hasWatermark,
                    onWatermarkUnlocked = { hasWatermark = false },
                    onExportSave = { wm ->
                        ImageExportUtils.saveBitmapToGallery(context, renderPosterOrMeme(topText, bottomText, brandName, photo, themeIdx, isMemeMode, wm), if (isMemeMode) "OmniTools_Meme" else "OmniTools_Poster")
                    },
                    onExportShare = { wm ->
                        ImageExportUtils.shareBitmap(context, renderPosterOrMeme(topText, bottomText, brandName, photo, themeIdx, isMemeMode, wm), "Poster")
                    }
                )
            }
        }
    }
}

private fun renderPosterOrMeme(
    topText: String,
    bottomText: String,
    brandName: String,
    photo: Bitmap?,
    themeIdx: Int,
    isMemeMode: Boolean,
    includeWatermark: Boolean
): Bitmap {
    val size = 1080
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)

    val colors = when (themeIdx) {
        1 -> AndroidColor.rgb(76, 29, 149) to AndroidColor.rgb(190, 24, 93)
        2 -> AndroidColor.rgb(6, 78, 59) to AndroidColor.rgb(16, 185, 129)
        else -> AndroidColor.rgb(180, 83, 9) to AndroidColor.rgb(245, 158, 11)
    }

    if (photo != null) {
        val scale = maxOf(size.toFloat() / photo.width, size.toFloat() / photo.height)
        val dw = photo.width * scale
        val dh = photo.height * scale
        canvas.drawBitmap(photo, null, RectF((size - dw) / 2f, (size - dh) / 2f, (size + dw) / 2f, (size + dh) / 2f), Paint(Paint.FILTER_BITMAP_FLAG))
        if (!isMemeMode) {
            canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), Paint().apply { color = AndroidColor.argb(120, 15, 23, 42) })
        }
    } else {
        canvas.drawRect(0f, 0f, size.toFloat(), size.toFloat(), Paint().apply {
            shader = LinearGradient(0f, 0f, size.toFloat(), size.toFloat(), colors.first, colors.second, Shader.TileMode.CLAMP)
        })
    }

    if (isMemeMode) {
        val fill = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE; textSize = 72f; typeface = Typeface.DEFAULT_BOLD
        }
        val stroke = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.BLACK; textSize = 72f; typeface = Typeface.DEFAULT_BOLD
            style = Paint.Style.STROKE; strokeWidth = 10f
        }
        listOf(topText.uppercase() to 70f, bottomText.uppercase() to (size - 240f)).forEach { (txt, y) ->
            val slStroke = StaticLayout.Builder.obtain(txt, 0, txt.length, stroke, size - 80).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            val slFill = StaticLayout.Builder.obtain(txt, 0, txt.length, fill, size - 80).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
            canvas.save(); canvas.translate(40f, y); slStroke.draw(canvas); slFill.draw(canvas); canvas.restore()
        }
    } else {
        canvas.drawRect(44f, 44f, size - 44f, size - 44f, Paint().apply {
            color = AndroidColor.argb(180, 254, 243, 199); style = Paint.Style.STROKE; strokeWidth = 6f
        })
        val headPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(254, 243, 199); textSize = 68f; typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val slHead = StaticLayout.Builder.obtain(topText, 0, topText.length, headPaint, size - 160).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        canvas.save(); canvas.translate(80f, 220f); slHead.draw(canvas); canvas.restore()

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.WHITE; textSize = 40f; typeface = Typeface.DEFAULT_BOLD
        }
        val slBody = StaticLayout.Builder.obtain(bottomText, 0, bottomText.length, bodyPaint, size - 180).setAlignment(Layout.Alignment.ALIGN_CENTER).build()
        canvas.save(); canvas.translate(90f, 520f); slBody.draw(canvas); canvas.restore()

        canvas.drawRoundRect(RectF(110f, size - 170f, size - 110f, size - 90f), 30f, 30f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(215, 15, 23, 42)
        })
        canvas.drawText(brandName, size / 2f, size - 120f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.rgb(251, 191, 36); textSize = 30f; typeface = Typeface.DEFAULT_BOLD; textAlign = Paint.Align.CENTER
        })
    }

    return if (includeWatermark) ImageExportUtils.applyCornerWatermark(bmp) else bmp
}
