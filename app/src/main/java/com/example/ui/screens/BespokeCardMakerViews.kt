package com.example.ui.screens

import android.graphics.Bitmap
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.ads.findActivity
import com.example.tools.CardTemplatesRenderer
import com.example.tools.DocumentPdfEngine
import com.example.tools.RichBioData
import com.example.tools.RichBusinessCardData
import com.example.tools.RichCertificateData
import com.example.tools.RichIdCardData
import com.example.tools.RichOccasionCardData
import com.example.tools.RichRentReceiptData
import com.example.tools.RichSalarySlipData
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun PhotoPickerSlot(
    label: String,
    bitmap: Bitmap?,
    onBitmapChanged: (Bitmap?) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "photo_picker_slot"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val decoded = withContext(Dispatchers.IO) {
                    DocumentPdfEngine.decodeUriScaled(context, uri, 640)
                }
                if (decoded != null) {
                    onBitmapChanged(decoded)
                } else {
                    Toast.makeText(context, "Could not load photo", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Surface(
        color = StudioCard,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
            .border(1.dp, if (bitmap != null) ChromaTeal.copy(alpha = 0.6f) else StudioBorder, RoundedCornerShape(12.dp))
            .clickable {
                picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (bitmap != null && !bitmap.isRecycled) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .border(1.5.dp, KineYellow, CircleShape)
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(ChromaTeal.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = label, tint = ChromaTeal, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = StudioTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (bitmap != null) "Tap to change" else "Pick photo",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (bitmap != null) ChromaTeal else StudioTextSecondary,
                    maxLines = 1
                )
            }
            if (bitmap != null) {
                IconButton(
                    onClick = { onBitmapChanged(null) },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Remove $label", tint = CinemaCrimson, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
internal fun WatermarkUnlockBanner(
    unlocked: Boolean,
    onUnlocked: () -> Unit,
    testTag: String = "doc_remove_watermark_btn"
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    var isAdLoading by remember { mutableStateOf(false) }

    Surface(
        color = if (unlocked) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFF3A2A0A).copy(alpha = 0.6f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                if (unlocked) Color(0xFF4ADE80).copy(alpha = 0.55f) else Color(0xFFFBBF24).copy(alpha = 0.55f),
                RoundedCornerShape(12.dp)
            )
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (unlocked) Icons.Rounded.Verified else Icons.Rounded.SmartDisplay,
                    contentDescription = null,
                    tint = if (unlocked) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (unlocked) {
                        "Watermark Removed! Clean HD PNG & PDF unlocked."
                    } else {
                        "Watch a short ad to remove the YT Video Editor watermark"
                    },
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier.weight(1f)
                )
            }
            if (!unlocked) {
                Button(
                    onClick = {
                        if (activity != null && !isAdLoading) {
                            AdManager.showRewardedAd(
                                activity = activity,
                                onLoadingChanged = { loading -> isAdLoading = loading },
                                onRewardEarned = onUnlocked,
                                onAdUnavailable = { isAdLoading = false }
                            )
                        } else if (activity == null) {
                            Toast.makeText(context, "Ad unavailable right now.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = !isAdLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag(testTag)
                ) {
                    if (isAdLoading) {
                        CircularProgressIndicator(color = Color.Black, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Loading Ad…", color = Color.Black, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Rounded.SmartDisplay, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Watch Ad to Remove Watermark", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
internal fun CardExportButtons(
    watermarkUnlocked: Boolean,
    onExportPng: () -> Unit,
    onExportPdf: () -> Unit,
    pngTag: String = "card_share_png",
    pdfTag: String = "card_share_pdf"
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
            onClick = onExportPng,
            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag(pngTag)
        ) {
            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(if (watermarkUnlocked) "Clean PNG" else "Share PNG", fontWeight = FontWeight.Bold, maxLines = 1)
        }
        OutlinedButton(
            onClick = onExportPdf,
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag(pdfTag)
        ) {
            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = KineYellow)
            Spacer(Modifier.width(6.dp))
            Text(if (watermarkUnlocked) "Clean PDF" else "Share PDF", color = KineYellow, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
internal fun ThemeChipRow(labels: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        labels.forEachIndexed { idx, label ->
            FilterChip(
                selected = selected == idx,
                onClick = { onSelect(idx) },
                label = { Text(label, maxLines = 1) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = KineYellow.copy(alpha = 0.24f),
                    selectedLabelColor = KineYellow
                )
            )
        }
    }
}

// ---------- Bespoke Router for Non-Wedding/Invoice/Resume Card & Doc Makers ----------

@Composable
internal fun BespokeCardMakerView(toolId: String) {
    when (toolId) {
        "id_card_maker" -> IdCardMakerView()
        "biodata_maker" -> BioDataMakerView()
        "certificate_maker" -> CertificateMakerView()
        "business_card" -> BusinessCardMakerView()
        "salary_slip" -> SalarySlipMakerView()
        "rent_receipt" -> RentReceiptMakerView()
        "greeting_card" -> OccasionCardMakerView(isInvitation = false)
        else -> OccasionCardMakerView(isInvitation = true)
    }
}

@Composable
private fun IdCardMakerView() {
    val context = LocalContext.current
    var orgName by remember { mutableStateOf("YT Video Editor Studio") }
    var fullName by remember { mutableStateOf("Priya Singh") }
    var role by remember { mutableStateOf("Senior Video Editor") }
    var idNumber by remember { mutableStateOf("EMP-2048") }
    var dept by remember { mutableStateOf("Production & Design") }
    var blood by remember { mutableStateOf("O+") }
    var phone by remember { mutableStateOf("+91 9876543210") }
    var validThru by remember { mutableStateOf("Dec 2028") }
    var footerNote by remember { mutableStateOf("If found, please return to issuing office") }
    var themeIdx by remember { mutableIntStateOf(0) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var logo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val data = RichIdCardData(orgName, fullName, role, idNumber, dept, blood, phone, validThru, footerNote, themeIdx, photo, logo)
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderIdCard(data, 540, 810, showWatermark = !watermarkUnlocked)
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Text("Live ID Badge Preview", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "ID Card preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.68f).aspectRatio(720f / 1080f).clip(RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                )
            }
            ThemeChipRow(listOf("Royal Blue", "Crimson", "Emerald", "Indigo"), themeIdx) { themeIdx = it }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "id_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderIdCard(data, 720, 1080, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "IDCard_$fullName")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "ID Card")
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderIdCard(data, 720, 1080, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "IDCard_$fullName", 595, 842)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "ID Card PDF")
                    }.onFailure { Toast.makeText(context, "PDF failed", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        ToolCardBox {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PhotoPickerSlot("Person Photo", photo, { photo = it }, Modifier.weight(1f), "id_photo_picker")
                PhotoPickerSlot("Org Logo", logo, { logo = it }, Modifier.weight(1f), "id_logo_picker")
            }
            DocTextField("Organization / School", orgName, { orgName = it })
            DocTextField("Full Name", fullName, { fullName = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Role / Class", role, { role = it }) }
                Box(Modifier.weight(1f)) { DocTextField("ID Number", idNumber, { idNumber = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Department", dept, { dept = it }) }
                Box(Modifier.weight(0.6f)) { DocTextField("Blood", blood, { blood = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Phone", phone, { phone = it }) }
                Box(Modifier.weight(0.8f)) { DocTextField("Valid Thru", validThru, { validThru = it }) }
            }
            DocTextField("Footer Note", footerNote, { footerNote = it })
        }
    }
}

@Composable
private fun BioDataMakerView() {
    val context = LocalContext.current
    var heading by remember { mutableStateOf("MARRIAGE BIO-DATA") }
    var fullName by remember { mutableStateOf("Ankit Verma") }
    var subtitle by remember { mutableStateOf("Software Engineer • New Delhi") }
    var personal by remember { mutableStateOf("Date of Birth: 12 Aug 1998\nHeight: 5' 10\"  |  Complexion: Fair\nHobbies: Photography, Travel & Music") }
    var education by remember { mutableStateOf("Qualification: B.Tech (Computer Science)\nOccupation: Senior Software Engineer\nCompany: Tech Solutions Pvt. Ltd.\nAnnual Income: ₹14 LPA") }
    var family by remember { mutableStateOf("Father: Mr. R.K. Verma (Businessman)\nMother: Mrs. Sunita Verma (Homemaker)\nSiblings: 1 Younger Sister") }
    var contact by remember { mutableStateOf("Phone: +91 9876543210\nAddress: Sector 14, Rohini, New Delhi") }
    var themeIdx by remember { mutableIntStateOf(0) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val data = RichBioData(heading, fullName, subtitle, personal, education, family, contact, themeIdx, photo)
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderBioData(data, 540, 760, !watermarkUnlocked)
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Text("Live Bio-Data Preview", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "Bio-Data preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.76f).aspectRatio(1080f / 1520f).clip(RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
                )
            }
            ThemeChipRow(listOf("Ivory Heritage", "Royal Maroon", "Emerald Gold"), themeIdx) { themeIdx = it }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "biodata_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderBioData(data, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "BioData_$fullName")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "Bio-Data")
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderBioData(data, 1080, 1520, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "BioData_$fullName", 595, 842)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "Bio-Data PDF")
                    }.onFailure { Toast.makeText(context, "PDF failed", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        ToolCardBox {
            PhotoPickerSlot("Profile Photo", photo, { photo = it }, testTag = "biodata_photo_picker")
            DocTextField("Heading", heading, { heading = it })
            DocTextField("Full Name", fullName, { fullName = it })
            DocTextField("Profession & City", subtitle, { subtitle = it })
            DocTextField("Personal Details", personal, { personal = it }, minLines = 3)
            DocTextField("Education & Career", education, { education = it }, minLines = 3)
            DocTextField("Family Background", family, { family = it }, minLines = 3)
            DocTextField("Contact Details", contact, { contact = it }, minLines = 2)
        }
    }
}

@Composable
private fun CertificateMakerView() {
    val context = LocalContext.current
    var heading by remember { mutableStateOf("CERTIFICATE OF ACHIEVEMENT") }
    var subLabel by remember { mutableStateOf("This certificate is proudly presented to") }
    var recipient by remember { mutableStateOf("Rahul Verma") }
    var reason by remember { mutableStateOf("In recognition of outstanding dedication, creativity, and excellence in Video Editing.") }
    var dateText by remember { mutableStateOf("14 February 2027") }
    var issuerName by remember { mutableStateOf("R.K. Sharma") }
    var issuerTitle by remember { mutableStateOf("Authorized Signature") }
    var themeIdx by remember { mutableIntStateOf(0) }
    var logo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val data = RichCertificateData(heading, subLabel, recipient, reason, dateText, issuerName, issuerTitle, themeIdx, logo)
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderCertificate(data, 720, 506, !watermarkUnlocked)
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Image(
                bitmap = preview.asImageBitmap(),
                contentDescription = "Certificate preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(1080f / 760f).clip(RoundedCornerShape(12.dp)).border(1.dp, KineYellow.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            )
            ThemeChipRow(listOf("Ivory Gold", "Midnight Gold", "Emerald Gold"), themeIdx) { themeIdx = it }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "cert_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderCertificate(data, 1080, 760, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "Certificate_$recipient")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "Certificate")
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderCertificate(data, 1080, 760, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "Certificate_$recipient", 842, 595)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "Certificate PDF")
                    }.onFailure { Toast.makeText(context, "PDF failed", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        ToolCardBox {
            PhotoPickerSlot("Organization Logo / Seal", logo, { logo = it }, testTag = "cert_logo_picker")
            DocTextField("Certificate Heading", heading, { heading = it })
            DocTextField("Presented To Line", subLabel, { subLabel = it })
            DocTextField("Recipient Name", recipient, { recipient = it })
            DocTextField("Achievement Text", reason, { reason = it }, minLines = 2)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Date", dateText, { dateText = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Issuer Name", issuerName, { issuerName = it }) }
            }
            DocTextField("Signature Title", issuerTitle, { issuerTitle = it })
        }
    }
}

@Composable
private fun BusinessCardMakerView() {
    val context = LocalContext.current
    var fullName by remember { mutableStateOf("Amit Sharma") }
    var role by remember { mutableStateOf("Founder & Video Creator") }
    var company by remember { mutableStateOf("Digital Studio") }
    var phone by remember { mutableStateOf("+91 9876543210") }
    var email by remember { mutableStateOf("amit@studio.in") }
    var website by remember { mutableStateOf("www.studio.in") }
    var address by remember { mutableStateOf("MG Road, Jaipur, Rajasthan") }
    var themeIdx by remember { mutableIntStateOf(0) }
    var logo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val data = RichBusinessCardData(fullName, role, company, phone, email, website, address, themeIdx, logo)
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderBusinessCard(data, 720, 414, !watermarkUnlocked)
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Image(
                bitmap = preview.asImageBitmap(),
                contentDescription = "Business card preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(1080f / 620f).clip(RoundedCornerShape(12.dp)).border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            )
            ThemeChipRow(listOf("Midnight Gold", "Crimson Light", "Emerald Gold", "Corporate Blue"), themeIdx) { themeIdx = it }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "biz_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderBusinessCard(data, 1080, 620, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "VisitingCard_$fullName")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "Visiting Card")
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderBusinessCard(data, 1080, 620, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "VisitingCard_$fullName", 842, 595)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "Visiting Card PDF")
                    }.onFailure { Toast.makeText(context, "PDF failed", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        ToolCardBox {
            PhotoPickerSlot("Company Logo", logo, { logo = it }, testTag = "biz_logo_picker")
            DocTextField("Company / Brand Name", company, { company = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Full Name", fullName, { fullName = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Role / Title", role, { role = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Phone", phone, { phone = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Email", email, { email = it }) }
            }
            DocTextField("Website", website, { website = it })
            DocTextField("Address", address, { address = it })
        }
    }
}

@Composable
private fun SalarySlipMakerView() {
    val context = LocalContext.current
    var company by remember { mutableStateOf("Creator Media Pvt. Ltd.") }
    var compAddr by remember { mutableStateOf("Sector 62, Noida, UP") }
    var monthYear by remember { mutableStateOf("December 2026") }
    var empName by remember { mutableStateOf("Rohan Gupta") }
    var empId by remember { mutableStateOf("EMP-1024") }
    var designation by remember { mutableStateOf("Video Editor") }
    var department by remember { mutableStateOf("Production") }
    var basic by remember { mutableStateOf("35000") }
    var hra by remember { mutableStateOf("10000") }
    var allowance by remember { mutableStateOf("4000") }
    var bonus by remember { mutableStateOf("5000") }
    var pf by remember { mutableStateOf("1800") }
    var tax by remember { mutableStateOf("1200") }
    var other by remember { mutableStateOf("200") }
    var logo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val data = RichSalarySlipData(
        company, compAddr, monthYear, empName, empId, designation, department,
        basic.toDoubleOrNull() ?: 0.0, hra.toDoubleOrNull() ?: 0.0, allowance.toDoubleOrNull() ?: 0.0, bonus.toDoubleOrNull() ?: 0.0,
        pf.toDoubleOrNull() ?: 0.0, tax.toDoubleOrNull() ?: 0.0, other.toDoubleOrNull() ?: 0.0, logo
    )
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderSalarySlip(data, 540, 700, !watermarkUnlocked)
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "Salary slip preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.76f).aspectRatio(1080f / 1400f).clip(RoundedCornerShape(10.dp)).border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                )
            }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "salary_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderSalarySlip(data, 1080, 1400, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "SalarySlip_$empName")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "Salary Slip")
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderSalarySlip(data, 1080, 1400, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "SalarySlip_$empName", 595, 842)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "Salary Slip PDF")
                    }.onFailure { Toast.makeText(context, "PDF failed", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        ToolCardBox {
            PhotoPickerSlot("Company Logo", logo, { logo = it }, testTag = "salary_logo_picker")
            DocTextField("Company Name", company, { company = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Address", compAddr, { compAddr = it }) }
                Box(Modifier.weight(0.8f)) { DocTextField("Month/Year", monthYear, { monthYear = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Employee Name", empName, { empName = it }) }
                Box(Modifier.weight(0.7f)) { DocTextField("Emp ID", empId, { empId = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Designation", designation, { designation = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Department", department, { department = it }) }
            }
            Text("Earnings (₹)", style = MaterialTheme.typography.labelMedium, color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Basic", basic, { basic = it }, Color(0xFF4ADE80), Modifier.weight(1f))
                ToolNumberField("HRA", hra, { hra = it }, Color(0xFF4ADE80), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Allowance", allowance, { allowance = it }, Color(0xFF4ADE80), Modifier.weight(1f))
                ToolNumberField("Bonus", bonus, { bonus = it }, Color(0xFF4ADE80), Modifier.weight(1f))
            }
            Text("Deductions (₹)", style = MaterialTheme.typography.labelMedium, color = CinemaCrimson, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("PF", pf, { pf = it }, CinemaCrimson, Modifier.weight(1f))
                ToolNumberField("Tax", tax, { tax = it }, CinemaCrimson, Modifier.weight(1f))
                ToolNumberField("Other", other, { other = it }, CinemaCrimson, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun RentReceiptMakerView() {
    val context = LocalContext.current
    var receiptNo by remember { mutableStateOf("RR-2026-12") }
    var dateText by remember { mutableStateOf("31 Dec 2026") }
    var amount by remember { mutableStateOf("15000") }
    var tenant by remember { mutableStateOf("Neha Sharma") }
    var landlord by remember { mutableStateOf("Suresh Kumar") }
    var pan by remember { mutableStateOf("ABCDE1234F") }
    var period by remember { mutableStateOf("01 Dec 2026 – 31 Dec 2026") }
    var property by remember { mutableStateOf("Flat 402, Rohini Sector 14, New Delhi") }
    var mode by remember { mutableStateOf("UPI / Bank Transfer") }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val data = RichRentReceiptData(receiptNo, dateText, amount.toDoubleOrNull() ?: 0.0, tenant, landlord, pan, period, property, mode)
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderRentReceipt(data, 720, 600, !watermarkUnlocked)
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Image(
                bitmap = preview.asImageBitmap(),
                contentDescription = "Rent receipt preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().aspectRatio(1080f / 900f).clip(RoundedCornerShape(10.dp)).border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
            )
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "rent_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderRentReceipt(data, 1080, 900, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, "RentReceipt_$receiptNo")
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", "Rent Receipt")
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderRentReceipt(data, 1080, 900, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "RentReceipt_$receiptNo", 842, 595)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "Rent Receipt PDF")
                    }.onFailure { Toast.makeText(context, "PDF failed", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        ToolCardBox {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Receipt No.", receiptNo, { receiptNo = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Date", dateText, { dateText = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Rent Amount (₹)", amount, { amount = it }, ChromaTeal, Modifier.weight(1f))
                Box(Modifier.weight(1f)) { DocTextField("Payment Mode", mode, { mode = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Tenant Name", tenant, { tenant = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Landlord Name", landlord, { landlord = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Landlord PAN", pan, { pan = it }) }
                Box(Modifier.weight(1.3f)) { DocTextField("Rent Period", period, { period = it }) }
            }
            DocTextField("Property Address", property, { property = it }, minLines = 2)
        }
    }
}

@Composable
private fun OccasionCardMakerView(isInvitation: Boolean) {
    val context = LocalContext.current
    var heading by remember(isInvitation) { mutableStateOf(if (isInvitation) "SPECIAL INVITATION" else "HAPPY BIRTHDAY") }
    var title by remember(isInvitation) { mutableStateOf(if (isInvitation) "You Are Invited!" else "Dear Friend") }
    var subtitle by remember(isInvitation) { mutableStateOf(if (isInvitation) "Housewarming & Celebration" else "Wishing you joy, health & success!") }
    var details by remember(isInvitation) {
        mutableStateOf(
            if (isInvitation) "Date: Sunday, 20 March 2027\nTime: 6:30 PM Onwards\nVenue: Green Villa, Sector 14"
            else "May every day bring happiness,\nbright moments, and endless smiles\ninto your life!"
        )
    }
    var footer by remember(isInvitation) { mutableStateOf(if (isInvitation) "RSVP: +91 9876543210" else "With Warm Wishes") }
    var themeIdx by remember { mutableIntStateOf(if (isInvitation) 1 else 0) }
    var photo by remember { mutableStateOf<Bitmap?>(null) }
    var watermarkUnlocked by remember { mutableStateOf(false) }

    val data = RichOccasionCardData(heading, title, subtitle, details, footer, themeIdx, isInvitation, photo)
    val preview = remember(data, watermarkUnlocked) {
        CardTemplatesRenderer.renderOccasionCard(data, 540, 675, !watermarkUnlocked)
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Image(
                    bitmap = preview.asImageBitmap(),
                    contentDescription = "Card preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxWidth(0.76f).aspectRatio(1080f / 1350f).clip(RoundedCornerShape(12.dp)).border(1.dp, KineYellow.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                )
            }
            ThemeChipRow(listOf("Royal Violet", "Emerald", "Festive Rose", "Sunset Gold"), themeIdx) { themeIdx = it }
            WatermarkUnlockBanner(watermarkUnlocked, { watermarkUnlocked = true }, "occasion_remove_watermark")
            CardExportButtons(
                watermarkUnlocked = watermarkUnlocked,
                onExportPng = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderOccasionCard(data, 1080, 1350, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapPng(context, hd, heading)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "image/png", heading)
                    }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                },
                onExportPdf = {
                    runCatching {
                        val hd = CardTemplatesRenderer.renderOccasionCard(data, 1080, 1350, !watermarkUnlocked)
                        val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, heading, 595, 842)
                        hd.recycle()
                        DocumentPdfEngine.shareFile(context, f, "application/pdf", "$heading PDF")
                    }.onFailure { Toast.makeText(context, "PDF failed", Toast.LENGTH_SHORT).show() }
                }
            )
        }
        ToolCardBox {
            PhotoPickerSlot("Photo (Optional)", photo, { photo = it }, testTag = "occasion_photo_picker")
            DocTextField("Heading", heading, { heading = it })
            DocTextField("Main Title / Name", title, { title = it })
            DocTextField("Subtitle", subtitle, { subtitle = it })
            DocTextField("Message / Event Details", details, { details = it }, minLines = 3)
            DocTextField("Footer / RSVP", footer, { footer = it })
        }
    }
}
