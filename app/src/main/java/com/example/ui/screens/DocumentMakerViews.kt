package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.tools.CardTemplatesRenderer
import com.example.tools.DocumentPdfEngine
import com.example.tools.InvoiceLineItem
import com.example.tools.RichInvoiceData
import com.example.tools.RichResumeData
import com.example.tools.RichWeddingCardData
import com.example.tools.UtilityToolsEngine
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun DocTextField(label: String, value: String, onValueChange: (String) -> Unit, minLines: Int = 1) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = minLines == 1,
        minLines = minLines,
        maxLines = if (minLines == 1) 1 else minLines + 3,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = KineYellow,
            unfocusedBorderColor = StudioBorder,
            focusedTextColor = StudioTextPrimary,
            unfocusedTextColor = StudioTextPrimary,
            focusedLabelColor = KineYellow,
            unfocusedLabelColor = StudioTextSecondary
        ),
        modifier = Modifier.fillMaxWidth()
    )
}

// ---------- 1. Ornate Wedding Card Maker (Bride & Groom Photos + 6 Themes + Watermark Ad Unlock) ----------

@Composable
internal fun WeddingCardMakerView() {
    val context = LocalContext.current
    var title by remember { mutableStateOf("WEDDING INVITATION") }
    var bride by remember { mutableStateOf("Priya Sharma") }
    var groom by remember { mutableStateOf("Rahul Verma") }
    var dateText by remember { mutableStateOf("14 February 2027") }
    var timeText by remember { mutableStateOf("7:00 PM Onwards") }
    var venue by remember { mutableStateOf("Royal Palace Banquet Hall, New Delhi") }
    var message by remember { mutableStateOf("Together with their families, joyfully invite you to celebrate their wedding.") }
    var eventsText by remember { mutableStateOf("Haldi • Mehendi • Sangeet • Reception") }
    var host by remember { mutableStateOf("Sharma & Verma Family") }
    var rsvp by remember { mutableStateOf("+91 9876543210") }
    var themeIdx by remember { mutableIntStateOf(0) }
    var photoMode by remember { mutableIntStateOf(0) } // 0=Bride & Groom, 1=Couple Photo
    var bridePhoto by remember { mutableStateOf<Bitmap?>(null) }
    var groomPhoto by remember { mutableStateOf<Bitmap?>(null) }
    var couplePhoto by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val themes = listOf("Royal Gold", "Crimson Rose", "Emerald Arch", "Ivory Heritage", "Midnight Lotus", "Peach Pastel")
    val cardData = RichWeddingCardData(
        title = title,
        brideName = bride,
        groomName = groom,
        dateText = dateText,
        timeText = timeText,
        venue = venue,
        message = message,
        eventsText = eventsText,
        hostFamily = host,
        rsvpContact = rsvp,
        themeIndex = themeIdx,
        photoMode = photoMode,
        bridePhoto = bridePhoto,
        groomPhoto = groomPhoto,
        couplePhoto = couplePhoto
    )
    val previewBmp = remember(cardData, watermarkUnlocked) {
        CardTemplatesRenderer.renderWeddingCard(cardData, outW = 540, outH = 760, showWatermark = !watermarkUnlocked)
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("Live Royal Card Preview", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = previewBmp.asImageBitmap(),
                    contentDescription = "Wedding card preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.78f)
                        .aspectRatio(1080f / 1520f)
                        .clip(RoundedCornerShape(14.dp))
                        .border(1.dp, KineYellow.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                )
            }
            ThemeChipRow(themes, themeIdx) { themeIdx = it }
            WatermarkUnlockBanner(
                unlocked = watermarkUnlocked,
                onUnlocked = { watermarkUnlocked = true },
                testTag = "wedding_remove_watermark_btn"
            )
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderWeddingCard(cardData, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "WeddingCard_${bride}_$groom")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "Wedding Card")
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderWeddingCard(cardData, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "WeddingCard_${bride}_$groom", 595, 842)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "Wedding Card PDF")
                    }.onFailure { Toast.makeText(context, "PDF export failed", Toast.LENGTH_SHORT).show() }
                },
                pngTag = "wedding_share_png",
                pdfTag = "wedding_share_pdf"
            )
        }

        // Dulha-Dulhan Photo Picker Card
        ToolCardBox {
            Text("Dulha & Dulhan Photos", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChromaTeal)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = photoMode == 0,
                    onClick = { photoMode = 0 },
                    label = { Text("Bride & Groom (2 Photos)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChromaTeal.copy(alpha = 0.25f), selectedLabelColor = ChromaTeal)
                )
                FilterChip(
                    selected = photoMode == 1,
                    onClick = { photoMode = 1 },
                    label = { Text("Couple Photo") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChromaTeal.copy(alpha = 0.25f), selectedLabelColor = ChromaTeal)
                )
            }
            if (photoMode == 0) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PhotoPickerSlot("Dulhan (Bride)", bridePhoto, { bridePhoto = it }, Modifier.weight(1f), "bride_photo_picker")
                    PhotoPickerSlot("Dulha (Groom)", groomPhoto, { groomPhoto = it }, Modifier.weight(1f), "groom_photo_picker")
                }
            } else {
                PhotoPickerSlot("Couple Portrait Photo", couplePhoto, { couplePhoto = it }, testTag = "couple_photo_picker")
            }
        }

        ToolCardBox {
            DocTextField("Card Heading", title, { title = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Bride (Dulhan)", bride, { bride = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Groom (Dulha)", groom, { groom = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Wedding Date", dateText, { dateText = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Time", timeText, { timeText = it }) }
            }
            DocTextField("Functions (Optional)", eventsText, { eventsText = it })
            DocTextField("Venue / Address", venue, { venue = it }, minLines = 2)
            DocTextField("Invitation Message", message, { message = it }, minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1.2f)) { DocTextField("Host Family", host, { host = it }) }
                Box(Modifier.weight(1f)) { DocTextField("RSVP Phone", rsvp, { rsvp = it }) }
            }
        }
    }
}

// ---------- 2. Invoice / Bill / Quotation Maker (Logo + CGST/SGST + Live Preview + Watermark Ad Unlock) ----------

@Composable
internal fun InvoiceMakerView(heading: String = "INVOICE") {
    val context = LocalContext.current
    val today = remember { SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()) }
    var bizName by remember { mutableStateOf("Sharma Electronics") }
    var bizAddr by remember { mutableStateOf("MG Road, Jaipur • +91 9876543210") }
    var gstin by remember { mutableStateOf("08ABCDE1234F1Z5") }
    var invNo by remember(heading) { mutableStateOf(if (heading == "QUOTATION") "QT-2026-01" else "INV-1001") }
    var dateStr by remember { mutableStateOf(today) }
    var customer by remember { mutableStateOf("Amit Kumar") }
    var custPhone by remember { mutableStateOf("+91 9123456789") }
    var gstText by remember { mutableStateOf("18") }
    var discText by remember { mutableStateOf("0") }
    var splitCgst by remember { mutableStateOf(true) }
    var currencyIdx by remember { mutableIntStateOf(0) }
    var statusIdx by remember(heading) { mutableIntStateOf(if (heading == "QUOTATION") 2 else 0) }
    var upiBank by remember { mutableStateOf("UPI: sharma@upi • HDFC Bank A/C 50100XXXX") }
    var notes by remember { mutableStateOf("Goods once sold will not be returned.") }
    var logo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    var newItemName by remember { mutableStateOf("") }
    var newItemQty by remember { mutableStateOf("1") }
    var newItemPrice by remember { mutableStateOf("") }
    val items = remember {
        mutableStateListOf(
            InvoiceLineItem("Video Editing Service", 1.0, 1500.0),
            InvoiceLineItem("Thumbnail Design", 2.0, 250.0)
        )
    }

    val currencies = listOf("₹", "$", "€")
    val statuses = listOf("PAID", "PENDING", "ESTIMATE", "NONE")
    val data = RichInvoiceData(
        heading = heading,
        businessName = bizName,
        businessAddress = bizAddr,
        gstin = gstin,
        invoiceNo = invNo,
        dateStr = dateStr,
        customerName = customer,
        customerPhone = custPhone,
        items = items.toList(),
        gstPct = gstText.toDoubleOrNull() ?: 0.0,
        discountPct = discText.toDoubleOrNull() ?: 0.0,
        splitCgstSgst = splitCgst,
        currencySymbol = currencies[currencyIdx],
        statusLabel = statuses[statusIdx],
        upiOrBank = upiBank,
        notes = notes,
        logo = logo
    )
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderInvoice(data, 540, 760, !watermarkUnlocked)
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("Live $heading Preview", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "$heading preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.78f).aspectRatio(1080f / 1520f).clip(RoundedCornerShape(10.dp)).border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                )
            }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "invoice_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderInvoice(data, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "${heading}_$invNo")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", heading)
                    }.onFailure { Toast.makeText(context, "PNG export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderInvoice(data, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "${heading}_$invNo", 595, 842)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "$heading PDF")
                    }.onFailure { Toast.makeText(context, "PDF export failed", Toast.LENGTH_SHORT).show() }
                },
                pdfTag = "invoice_export_pdf"
            )
        }

        ToolCardBox {
            PhotoPickerSlot("Business Logo (Optional)", logo, { logo = it }, testTag = "invoice_logo_picker")
            DocTextField("Business Name", bizName, { bizName = it })
            DocTextField("Address & Phone", bizAddr, { bizAddr = it })
            DocTextField("GSTIN (Optional)", gstin, { gstin = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("$heading No.", invNo, { invNo = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Date", dateStr, { dateStr = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Customer Name", customer, { customer = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Phone", custPhone, { custPhone = it }) }
            }
            Text("Currency & Status Badge", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.horizontalScroll(rememberScrollState())) {
                currencies.forEachIndexed { idx, cur ->
                    FilterChip(selected = currencyIdx == idx, onClick = { currencyIdx = idx }, label = { Text(cur) })
                }
                statuses.forEachIndexed { idx, st ->
                    FilterChip(selected = statusIdx == idx, onClick = { statusIdx = idx }, label = { Text(st) })
                }
            }
        }

        ToolCardBox {
            Text("Items (${items.size})", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ChromaTeal)
            items.forEachIndexed { idx, it ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(it.name, color = StudioTextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("${UtilityToolsEngine.formatNumber(it.qty)} × ${currencies[currencyIdx]}${UtilityToolsEngine.formatMoney(it.price)} = ${currencies[currencyIdx]}${UtilityToolsEngine.formatMoney(it.total)}", color = StudioTextSecondary, fontSize = 12.sp)
                    }
                    IconButton(onClick = { items.removeAt(idx) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove item", tint = CinemaCrimson)
                    }
                }
            }
            DocTextField("Item Name", newItemName, { newItemName = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Qty", newItemQty, { newItemQty = it }, ChromaTeal, Modifier.weight(0.7f))
                ToolNumberField("Rate", newItemPrice, { newItemPrice = it }, KineYellow, Modifier.weight(1f))
            }
            OutlinedButton(
                onClick = {
                    val n = newItemName.trim()
                    val q = newItemQty.toDoubleOrNull() ?: 1.0
                    val p = newItemPrice.toDoubleOrNull() ?: 0.0
                    if (n.isNotEmpty() && q > 0.0) {
                        items.add(InvoiceLineItem(n, q, p))
                        newItemName = ""; newItemQty = "1"; newItemPrice = ""
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp), tint = ChromaTeal)
                Spacer(Modifier.width(6.dp))
                Text("Add Line Item", color = ChromaTeal)
            }
        }

        ToolCardBox {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Discount %", discText, { discText = it }, Color(0xFF4ADE80), Modifier.weight(1f))
                ToolNumberField("GST %", gstText, { gstText = it }, KineYellow, Modifier.weight(1f))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Split CGST + SGST (Intra-State)", color = StudioTextPrimary, style = MaterialTheme.typography.bodyMedium)
                Switch(checked = splitCgst, onCheckedChange = { splitCgst = it }, colors = SwitchDefaults.colors(checkedTrackColor = ChromaTeal))
            }
            DocTextField("UPI / Bank Details", upiBank, { upiBank = it })
            DocTextField("Terms / Notes", notes, { notes = it }, minLines = 2)
        }
    }
}

// ---------- 3. Pro Resume / CV Maker (Profile Photo + 3 Templates + Live Preview + Watermark Ad Unlock) ----------

@Composable
internal fun ResumeMakerView() {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf("Rahul Kumar") }
    var role by remember { mutableStateOf("Video Editor & Content Creator") }
    var phone by remember { mutableStateOf("+91 9876543210") }
    var email by remember { mutableStateOf("rahul@example.com") }
    var address by remember { mutableStateOf("New Delhi, India") }
    var summary by remember { mutableStateOf("Creative and detail-oriented video editor skilled in YouTube editing, Reels, color grading, and motion titles.") }
    var experience by remember { mutableStateOf("• Video Editor at Creator Studio (2024–Present)\n• Freelance YouTube Shorts Editor (2022–2024)") }
    var education by remember { mutableStateOf("• B.A. / B.Tech — Delhi University (2022)\n• Higher Secondary — CBSE (2019)") }
    var skills by remember { mutableStateOf("Video Editing, Chroma Key, Thumbnails, SEO Titles, Audio Mixing, Color Grading") }
    var languages by remember { mutableStateOf("Hindi, English") }
    var accentHex by remember { mutableIntStateOf(0xFF1E3A8A.toInt()) }
    var templateIdx by remember { mutableIntStateOf(0) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val accents = listOf(0xFF1E3A8A.toInt(), 0xFF991B1B.toInt(), 0xFF065F46.toInt(), 0xFF4C1D95.toInt(), 0xFF0F172A.toInt())
    val data = RichResumeData(fullName, role, phone, email, address, summary, education, experience, skills, languages, accentHex, templateIdx, photo)
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderResume(data, 540, 760, !watermarkUnlocked)
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("Live Resume Preview", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "Resume preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.78f).aspectRatio(1080f / 1520f).clip(RoundedCornerShape(10.dp)).border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                )
            }
            ThemeChipRow(listOf("Modern Sidebar", "Executive Band", "Minimal Clean"), templateIdx) { templateIdx = it }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                accents.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(if (accentHex == hex) 3.dp else 1.dp, if (accentHex == hex) KineYellow else StudioBorder, CircleShape)
                            .clickable { accentHex = hex }
                    )
                }
            }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "resume_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderResume(data, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "Resume_$fullName")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "Resume")
                    }.onFailure { Toast.makeText(context, "PNG failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderResume(data, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "Resume_$fullName", 595, 842)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "Resume PDF")
                    }.onFailure { Toast.makeText(context, "PDF export failed", Toast.LENGTH_SHORT).show() }
                },
                pdfTag = "resume_export_pdf"
            )
        }

        ToolCardBox {
            PhotoPickerSlot("Profile Photo (Resume)", photo, { photo = it }, testTag = "resume_photo_picker")
            DocTextField("Full Name", fullName, { fullName = it })
            DocTextField("Job Title / Role", role, { role = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Phone", phone, { phone = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Email", email, { email = it }) }
            }
            DocTextField("City / Address", address, { address = it })
            DocTextField("Professional Summary", summary, { summary = it }, minLines = 3)
            DocTextField("Work Experience", experience, { experience = it }, minLines = 3)
            DocTextField("Education", education, { education = it }, minLines = 2)
            DocTextField("Key Skills (comma separated)", skills, { skills = it }, minLines = 2)
            DocTextField("Languages", languages, { languages = it })
        }
    }
}

// ---------- Back-compat redirect ----------

@Composable
internal fun StyledCardMakerView(toolId: String) {
    BespokeCardMakerView(toolId)
}
