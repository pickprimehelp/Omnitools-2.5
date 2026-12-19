package com.example.ui.tools.web

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.ImageExportUtils
import com.example.util.WebFileExportUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PortfolioWebBuilderScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var fullName by remember { mutableStateOf("Rohan Verma") }
    var tagline by remember { mutableStateOf("Creator • Designer • Freelancer") }
    var bio by remember { mutableStateOf("I design clean websites, brand posters, and digital products for modern startups.") }
    var skills by remember { mutableStateOf("UI Design, HTML/CSS, Branding, Video Editing") }
    var link1Label by remember { mutableStateOf("Instagram") }
    var link1Url by remember { mutableStateOf("https://instagram.com/") }
    var link2Label by remember { mutableStateOf("YouTube Channel") }
    var link2Url by remember { mutableStateOf("https://youtube.com/") }
    var link3Label by remember { mutableStateOf("Email Me") }
    var link3Url by remember { mutableStateOf("mailto:hello@example.com") }
    var themeIdx by remember { mutableIntStateOf(0) }

    val themeStyles = listOf(
        Triple("Midnight Glass", "#0f172a,#312e81", "#38bdf8"),
        Triple("Sunset Creator", "#7c2d12,#be185d", "#fbbf24"),
        Triple("Emerald Clean", "#064e3b,#0f766e", "#34d399"),
        Triple("Royal Gold", "#1e1b4b,#581c87", "#f59e0b")
    )

    val generatedHtml = remember(fullName, tagline, bio, skills, link1Label, link1Url, link2Label, link2Url, link3Label, link3Url, themeIdx) {
        val (_, bgGrad, accent) = themeStyles[themeIdx]
        val escName = escapeHtml(fullName.ifBlank { "Your Name" })
        val escTag = escapeHtml(tagline)
        val escBio = escapeHtml(bio)
        val initials = fullName.trim().split(Regex("\\s+")).take(2).mapNotNull { it.firstOrNull()?.uppercaseChar() }.joinToString("").ifBlank { "OT" }
        val skillPills = skills.split(",").map { it.trim() }.filter { it.isNotEmpty() }.joinToString("") {
            "<span class='chip'>${escapeHtml(it)}</span>"
        }
        val safeUrl1 = safeHref(link1Url)
        val safeUrl2 = safeHref(link2Url)
        val safeUrl3 = safeHref(link3Url)

        """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<title>$escName</title>
<style>
  * { box-sizing:border-box; }
  body { margin:0; min-height:100vh; font-family:system-ui,-apple-system,sans-serif; background:linear-gradient(155deg,$bgGrad); color:#fff; padding:26px 16px; display:flex; justify-content:center; align-items:flex-start; }
  .wrap { width:100%; max-width:420px; background:rgba(255,255,255,.08); backdrop-filter:blur(12px); border:1px solid rgba(255,255,255,.18); border-radius:26px; padding:26px 20px; text-align:center; }
  .av { width:84px; height:84px; border-radius:50%; margin:0 auto 12px; background:$accent; color:#0f172a; font-weight:900; font-size:30px; display:flex; align-items:center; justify-content:center; box-shadow:0 12px 28px rgba(0,0,0,.35); }
  h1 { margin:0; font-size:24px; }
  .tag { color:$accent; font-size:13px; font-weight:700; margin:6px 0 12px; }
  p { color:#e2e8f0; font-size:13.5px; line-height:1.55; margin:0 0 16px; }
  .chips { margin-bottom:18px; }
  .chip { display:inline-block; background:rgba(255,255,255,.12); padding:5px 11px; border-radius:99px; font-size:11.5px; margin:3px; }
  a.btn { display:block; text-decoration:none; color:#0f172a; background:#fff; padding:13px; border-radius:14px; font-weight:800; font-size:14px; margin:9px 0; transition:transform .15s; }
  a.btn.primary { background:$accent; }
  footer { margin-top:16px; font-size:11px; opacity:.65; }
</style>
</head>
<body>
  <div class="wrap">
    <div class="av">$initials</div>
    <h1>$escName</h1>
    <div class="tag">$escTag</div>
    <p>$escBio</p>
    <div class="chips">$skillPills</div>
    <a class="btn primary" href="$safeUrl1">${escapeHtml(link1Label)}</a>
    <a class="btn" href="$safeUrl2">${escapeHtml(link2Label)}</a>
    <a class="btn" href="$safeUrl3">${escapeHtml(link3Label)}</a>
    <footer>Built with OmniTools Web Builder</footer>
  </div>
</body>
</html>"""
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Portfolio & Link-Bio Builder", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                    SandboxedHtmlPreview(html = generatedHtml, modifier = Modifier.fillMaxWidth().height(290.dp))
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(themeStyles.indices.toList()) { i ->
                        FilterChip(selected = themeIdx == i, onClick = { themeIdx = i }, label = { Text(themeStyles[i].first, fontSize = 12.sp) })
                    }
                }
            }

            item { OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Your Name / Brand") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(value = tagline, onValueChange = { tagline = it }, label = { Text("Role / Tagline") }, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(value = bio, onValueChange = { bio = it }, label = { Text("Short Bio") }, minLines = 2, modifier = Modifier.fillMaxWidth()) }
            item { OutlinedTextField(value = skills, onValueChange = { skills = it }, label = { Text("Skills (comma separated)") }, modifier = Modifier.fillMaxWidth()) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = link1Label, onValueChange = { link1Label = it }, label = { Text("Button 1") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = link1Url, onValueChange = { link1Url = it }, label = { Text("URL 1") }, modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = link2Label, onValueChange = { link2Label = it }, label = { Text("Button 2") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = link2Url, onValueChange = { link2Url = it }, label = { Text("URL 2") }, modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = link3Label, onValueChange = { link3Label = it }, label = { Text("Button 3") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = link3Url, onValueChange = { link3Url = it }, label = { Text("URL 3") }, modifier = Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { WebFileExportUtils.shareFile(context, "index.html", generatedHtml, "text/html", "Export Website index.html") },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export index.html", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    OutlinedButton(
                        onClick = { ImageExportUtils.copyToClipboard(context, generatedHtml, "Website HTML") },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Copy HTML", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HtmlTableAndSvgStudioScreen(isSvgMode: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var tableCsv by remember { mutableStateOf("Plan,Price,Tools\nFree,₹0,120+ Tools\nPro,₹99,Ad-Free Export\nTeam,₹299,Brand Kit") }
    var svgCode by remember {
        mutableStateOf(
            """<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 240" width="240" height="240">
  <defs>
    <linearGradient id="g" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#6366f1"/>
      <stop offset="100%" stop-color="#ec4899"/>
    </linearGradient>
  </defs>
  <rect width="240" height="240" rx="52" fill="url(#g)"/>
  <circle cx="120" cy="120" r="68" fill="none" stroke="#fff" stroke-width="10"/>
  <polygon points="120,66 138,108 182,110 148,136 158,178 120,154 82,178 92,136 58,110 102,108" fill="#fbbf24"/>
</svg>"""
        )
    }

    val previewHtml = remember(isSvgMode, tableCsv, svgCode) {
        if (isSvgMode) {
            "<!DOCTYPE html><html><body style='margin:0;height:96vh;display:flex;align-items:center;justify-content:center;background:#0f172a;'>$svgCode</body></html>"
        } else {
            val rows = tableCsv.lines().map { it.trim() }.filter { it.isNotEmpty() }
            val header = rows.firstOrNull()?.split(",") ?: emptyList()
            val bodyRows = rows.drop(1)
            val th = header.joinToString("") { "<th style='padding:10px;background:#4338ca;color:#fff;text-align:left;'>${escapeHtml(it.trim())}</th>" }
            val trs = bodyRows.mapIndexed { idx, line ->
                val bg = if (idx % 2 == 0) "#ffffff" else "#f8fafc"
                val tds = line.split(",").joinToString("") { "<td style='padding:10px;border-bottom:1px solid #e2e8f0;color:#0f172a;'>${escapeHtml(it.trim())}</td>" }
                "<tr style='background:$bg'>$tds</tr>"
            }.joinToString("")
            "<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'></head><body style='margin:12px;font-family:system-ui;background:#f1f5f9;'><table style='width:100%;border-collapse:collapse;border-radius:12px;overflow:hidden;box-shadow:0 6px 18px rgba(0,0,0,.08);'><thead><tr>$th</tr></thead><tbody>$trs</tbody></table></body></html>"
        }
    }

    val exportCode = if (isSvgMode) svgCode else previewHtml

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isSvgMode) "SVG Icon & Vector Lab" else "HTML Table Generator", fontWeight = FontWeight.Bold) },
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
                Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                    SandboxedHtmlPreview(html = previewHtml, modifier = Modifier.fillMaxWidth().height(230.dp))
                }
            }
            if (isSvgMode) {
                item {
                    OutlinedTextField(
                        value = svgCode,
                        onValueChange = { svgCode = it },
                        label = { Text("SVG Vector Code") },
                        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                        minLines = 9,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                item {
                    OutlinedTextField(
                        value = tableCsv,
                        onValueChange = { tableCsv = it },
                        label = { Text("CSV Rows (First line = Header)") },
                        minLines = 6,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            WebFileExportUtils.shareFile(
                                context,
                                if (isSvgMode) "vector_art.svg" else "styled_table.html",
                                exportCode,
                                if (isSvgMode) "image/svg+xml" else "text/html"
                            )
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (isSvgMode) "Export .SVG" else "Export .HTML", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { ImageExportUtils.copyToClipboard(context, exportCode) },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Code", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

private fun escapeHtml(raw: String): String =
    raw.replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

private fun safeHref(raw: String): String {
    val t = raw.trim()
    return if (t.startsWith("https://") || t.startsWith("http://") || t.startsWith("mailto:") || t.startsWith("tel:")) {
        escapeHtml(t)
    } else {
        "#"
    }
}
