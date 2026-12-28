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
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.DocumentPdfEngine
import com.example.tools.InvoiceLineItem
import com.example.tools.ResumeData
import com.example.tools.UtilityToolsEngine
import com.example.tools.WeddingCardData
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

// ---------- 1. Wedding Card Maker ----------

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
    var host by remember { mutableStateOf("Sharma & Verma Family") }
    var themeIdx by remember { mutableIntStateOf(0) }

    val themes = listOf("Royal Gold", "Crimson Rose", "Emerald", "Ivory Classic")
    val cardData = WeddingCardData(title, bride, groom, dateText, timeText, venue, message, host, themeIdx)
    val previewBmp = remember(cardData) {
        DocumentPdfEngine.renderWeddingCardBitmap(cardData, width = 540, height = 760)
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("Live Card Preview", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    bitmap = previewBmp.asImageBitmap(),
                    contentDescription = "Wedding card preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth(0.76f)
                        .aspectRatio(540f / 760f)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, KineYellow.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                themes.forEachIndexed { idx, label ->
                    FilterChip(
                        selected = themeIdx == idx,
                        onClick = { themeIdx = idx },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KineYellow.copy(alpha = 0.25f),
                            selectedLabelColor = KineYellow
                        )
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        runCatching {
                            val hd = DocumentPdfEngine.renderWeddingCardBitmap(cardData, 1080, 1520)
                            val f = DocumentPdfEngine.saveBitmapPng(context, hd, "WeddingCard_${bride}_$groom")
                            hd.recycle()
                            DocumentPdfEngine.shareFile(context, f, "image/png", "Wedding Card")
                        }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("wedding_share_png")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share PNG")
                }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val hd = DocumentPdfEngine.renderWeddingCardBitmap(cardData, 1080, 1520)
                            val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, "WeddingCard_${bride}_$groom")
                            hd.recycle()
                            DocumentPdfEngine.shareFile(context, f, "application/pdf", "Wedding Card PDF")
                        }.onFailure { Toast.makeText(context, "PDF export failed", Toast.LENGTH_SHORT).show() }
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("wedding_share_pdf")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp), tint = KineYellow)
                    Spacer(Modifier.width(6.dp))
                    Text("Share PDF", color = KineYellow)
                }
            }
        }

        ToolCardBox {
            DocTextField("Card Heading", title, { title = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Bride Name", bride, { bride = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Groom Name", groom, { groom = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Date", dateText, { dateText = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Time", timeText, { timeText = it }) }
            }
            DocTextField("Venue / Address", venue, { venue = it }, minLines = 2)
            DocTextField("Invitation Message", message, { message = it }, minLines = 2)
            DocTextField("Host Family / Blessings", host, { host = it })
        }
    }
}

// ---------- 2. Invoice / Bill / Quotation Maker ----------

@Composable
internal fun InvoiceMakerView(heading: String = "INVOICE") {
    val context = LocalContext.current
    val today = remember { SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date()) }
    var bizName by remember { mutableStateOf("Sharma Electronics") }
    var bizAddr by remember { mutableStateOf("MG Road, Jaipur • +91 9876543210") }
    var invNo by remember { mutableStateOf("INV-1001") }
    var dateStr by remember { mutableStateOf(today) }
    var customer by remember { mutableStateOf("Amit Kumar") }
    var custPhone by remember { mutableStateOf("+91 9123456789") }
    var gstText by remember { mutableStateOf("18") }
    var discText by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("Goods once sold will not be returned.") }

    var newItemName by remember { mutableStateOf("") }
    var newItemQty by remember { mutableStateOf("1") }
    var newItemPrice by remember { mutableStateOf("") }
    val items = remember {
        mutableStateListOf(
            InvoiceLineItem("Video Editing Service", 1.0, 1500.0),
            InvoiceLineItem("Thumbnail Design", 2.0, 250.0)
        )
    }

    val subtotal = items.sumOf { it.total }
    val discAmt = subtotal * ((discText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0) / 100.0)
    val gstAmt = (subtotal - discAmt).coerceAtLeast(0.0) * ((gstText.toDoubleOrNull() ?: 0.0).coerceIn(0.0, 100.0) / 100.0)
    val grandTotal = (subtotal - discAmt).coerceAtLeast(0.0) + gstAmt

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("$heading Details", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            DocTextField("Business Name", bizName, { bizName = it })
            DocTextField("Address / Phone / GSTIN", bizAddr, { bizAddr = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("$heading No.", invNo, { invNo = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Date", dateStr, { dateStr = it }) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { DocTextField("Customer Name", customer, { customer = it }) }
                Box(Modifier.weight(1f)) { DocTextField("Phone", custPhone, { custPhone = it }) }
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
                        Text("${UtilityToolsEngine.formatNumber(it.qty)} × ${UtilityToolsEngine.formatMoney(it.price)} = ${UtilityToolsEngine.formatMoney(it.total)}", color = StudioTextSecondary, fontSize = 12.sp)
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
                        newItemName = ""
                        newItemQty = "1"
                        newItemPrice = ""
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
            DocTextField("Footer Notes / Terms", notes, { notes = it }, minLines = 2)
            ResultStatRow("Subtotal", UtilityToolsEngine.formatMoney(subtotal), StudioTextPrimary)
            ResultStatRow("GST", UtilityToolsEngine.formatMoney(gstAmt), ChromaTeal)
            ResultStatRow("Grand Total", UtilityToolsEngine.formatMoney(grandTotal), KineYellow)

            Button(
                onClick = {
                    runCatching {
                        val file = DocumentPdfEngine.createInvoicePdf(
                            context = context,
                            heading = heading,
                            businessName = bizName,
                            businessAddress = bizAddr,
                            invoiceNo = invNo,
                            dateStr = dateStr,
                            customerName = customer,
                            customerPhone = custPhone,
                            items = items.toList(),
                            gstPct = gstText.toDoubleOrNull() ?: 0.0,
                            discountPct = discText.toDoubleOrNull() ?: 0.0,
                            notes = notes
                        )
                        DocumentPdfEngine.shareFile(context, file, "application/pdf", "$heading PDF")
                    }.onFailure { Toast.makeText(context, "Could not create PDF", Toast.LENGTH_SHORT).show() }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("invoice_export_pdf")
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate & Share $heading PDF", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- 3. Resume / CV Maker ----------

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

    val accents = listOf(0xFF1E3A8A.toInt(), 0xFF991B1B.toInt(), 0xFF065F46.toInt(), 0xFF4C1D95.toInt(), 0xFF0F172A.toInt())

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("Resume Theme Color", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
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
            DocTextField("Skills", skills, { skills = it }, minLines = 2)
            DocTextField("Languages", languages, { languages = it })

            Button(
                onClick = {
                    runCatching {
                        val file = DocumentPdfEngine.createResumePdf(
                            context,
                            ResumeData(fullName, role, phone, email, address, summary, education, experience, skills, languages, accentHex)
                        )
                        DocumentPdfEngine.shareFile(context, file, "application/pdf", "Resume PDF")
                    }.onFailure { Toast.makeText(context, "Could not export Resume PDF", Toast.LENGTH_SHORT).show() }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("resume_export_pdf")
            ) {
                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Generate & Share Resume PDF", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// ---------- 4. Styled Card / Document Maker (Business, Greeting, Certificate, ID, Invitation, BioData) ----------

@Composable
internal fun StyledCardMakerView(toolId: String) {
    val context = LocalContext.current
    val (headingDefault, titleDefault, subDefault, bodyDefault, footerDefault, bgTop, bgBot, accent) = when (toolId) {
        "business_card" -> CardDefaultsData("VISITING CARD", "Amit Sharma", "Founder • Digital Studio", "📞 +91 9876543210\n✉ amit@studio.in\n🌐 www.studio.in", "Jaipur, Rajasthan", 0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFFFFD600.toInt())
        "greeting_card" -> CardDefaultsData("HAPPY BIRTHDAY", "Dear Friend", "Wishing you joy & success!", "May every day bring happiness,\ngood health, and bright moments.", "With Warm Wishes", 0xFF701A75.toInt(), 0xFF1E1B4B.toInt(), 0xFFFDE047.toInt())
        "certificate_maker" -> CardDefaultsData("CERTIFICATE OF ACHIEVEMENT", "Rahul Verma", "For Outstanding Performance", "Awarded in recognition of dedication\nand excellence in Video Editing.", "Authorized Signature • 2027", 0xFF1C1917.toInt(), 0xFF0C0A09.toInt(), 0xFFF5C84C.toInt())
        "invitation_card" -> CardDefaultsData("SPECIAL INVITATION", "You Are Invited!", "Housewarming & Celebration", "Date: Sunday, 20 March 2027\nTime: 6:30 PM Onwards\nVenue: Green Villa, Sector 14", "RSVP: +91 9876543210", 0xFF064E3B.toInt(), 0xFF022C22.toInt(), 0xFFFCD34D.toInt())
        "id_card_maker" -> CardDefaultsData("OFFICIAL ID CARD", "Priya Singh", "Senior Editor • ID #2048", "Blood Group: O+\nPhone: +91 9876543210\nValid Thru: Dec 2028", "YT Video Editor Studio", 0xFF1E3A8A.toInt(), 0xFF0F172A.toInt(), 0xFF38BDF8.toInt())
        "biodata_maker" -> CardDefaultsData("PERSONAL BIO-DATA", "Ankit Verma", "Software Engineer • Delhi", "DOB: 12 Aug 1998 | Height: 5'10\"\nEducation: B.Tech (CS)\nFather: Mr. R.K. Verma", "Contact: +91 9876543210", 0xFF450A0A.toInt(), 0xFF1F0707.toInt(), 0xFFFBBF24.toInt())
        "salary_slip" -> CardDefaultsData("SALARY SLIP", "Rohan Gupta", "Month: December 2026", "Basic Pay: ₹35,000 | HRA: ₹10,000\nBonus: ₹5,000 | Deductions: ₹3,200\nNet Payable: ₹46,800", "Authorized HR Department", 0xFF0F172A.toInt(), 0xFF1E293B.toInt(), 0xFF4ADE80.toInt())
        else -> CardDefaultsData("RENT RECEIPT", "Monthly HRA Receipt", "Received ₹15,000 / month", "Tenant: Neha Sharma\nLandlord: Suresh Kumar\nPeriod: 01 Dec – 31 Dec 2026", "Property: Flat 402, Rohini, Delhi", 0xFF111827.toInt(), 0xFF1F2937.toInt(), 0xFF2DD4BF.toInt())
    }

    var heading by remember(toolId) { mutableStateOf(headingDefault) }
    var title by remember(toolId) { mutableStateOf(titleDefault) }
    var subtitle by remember(toolId) { mutableStateOf(subDefault) }
    var body by remember(toolId) { mutableStateOf(bodyDefault) }
    var footer by remember(toolId) { mutableStateOf(footerDefault) }

    val bmp = remember(heading, title, subtitle, body, footer, toolId) {
        DocumentPdfEngine.renderStyledCardBitmap(
            heading, title, subtitle, body.lines(), footer, bgTop, bgBot, accent, 810, 510
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = "Card preview",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(810f / 510f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color(accent).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        runCatching {
                            val hd = DocumentPdfEngine.renderStyledCardBitmap(heading, title, subtitle, body.lines(), footer, bgTop, bgBot, accent)
                            val f = DocumentPdfEngine.saveBitmapPng(context, hd, heading)
                            hd.recycle()
                            DocumentPdfEngine.shareFile(context, f, "image/png", heading)
                        }.onFailure { Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Share PNG") }
                OutlinedButton(
                    onClick = {
                        runCatching {
                            val hd = DocumentPdfEngine.renderStyledCardBitmap(heading, title, subtitle, body.lines(), footer, bgTop, bgBot, accent)
                            val f = DocumentPdfEngine.saveBitmapAsPdf(context, hd, heading, 842, 595)
                            hd.recycle()
                            DocumentPdfEngine.shareFile(context, f, "application/pdf", "$heading PDF")
                        }.onFailure { Toast.makeText(context, "PDF export failed", Toast.LENGTH_SHORT).show() }
                    },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Share PDF", color = KineYellow) }
            }
        }
        ToolCardBox {
            DocTextField("Heading", heading, { heading = it })
            DocTextField("Main Name / Title", title, { title = it })
            DocTextField("Subtitle", subtitle, { subtitle = it })
            DocTextField("Details (one per line)", body, { body = it }, minLines = 3)
            DocTextField("Footer / Signature", footer, { footer = it })
        }
    }
}

private data class CardDefaultsData(
    val heading: String,
    val title: String,
    val sub: String,
    val body: String,
    val footer: String,
    val bgTop: Int,
    val bgBot: Int,
    val accent: Int
)
