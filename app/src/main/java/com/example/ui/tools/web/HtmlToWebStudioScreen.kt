package com.example.ui.tools.web

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.webkit.WebView
import android.widget.Toast
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.compose.ui.viewinterop.AndroidView
import com.example.util.ImageExportUtils
import com.example.util.WebFileExportUtils
import java.io.File
import java.io.FileOutputStream

private data class HtmlTemplate(val name: String, val code: String)

private val StarterTemplates = listOf(
    HtmlTemplate(
        "Landing Page",
        """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<style>
  body { margin:0; font-family:system-ui,sans-serif; background:linear-gradient(135deg,#0f172a,#312e81); color:#fff; text-align:center; padding:42px 20px; }
  .badge { display:inline-block; background:rgba(255,255,255,.15); padding:6px 14px; border-radius:99px; font-size:12px; letter-spacing:1px; }
  h1 { font-size:32px; margin:16px 0 8px; }
  p { color:#cbd5e1; line-height:1.6; max-width:420px; margin:0 auto 24px; }
  .btn { background:#f59e0b; color:#111; padding:12px 26px; border-radius:12px; border:none; font-weight:700; font-size:15px; }
  .card { margin-top:28px; background:rgba(255,255,255,.08); padding:18px; border-radius:16px; border:1px solid rgba(255,255,255,.16); }
</style>
</head>
<body>
  <span class="badge">LIVE WEB STUDIO</span>
  <h1>Build Real Websites</h1>
  <p>Edit this HTML, CSS &amp; JS right on your phone and preview instantly. Export as a real .html website file!</p>
  <button class="btn" onclick="alert('Welcome from OmniTools Web Lab!')">Say Hello</button>
  <div class="card"><strong>Offline Sandbox</strong><br><small>Fast • Zero Setup • Export Ready</small></div>
</body>
</html>"""
    ),
    HtmlTemplate(
        "Counter App",
        """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<style>
  body { font-family:system-ui; display:flex; align-items:center; justify-content:center; min-height:92vh; margin:0; background:#111827; color:#f9fafb; }
  .box { background:#1f2937; padding:28px; border-radius:22px; text-align:center; width:260px; box-shadow:0 20px 40px rgba(0,0,0,.4); }
  #num { font-size:58px; font-weight:800; color:#38bdf8; margin:12px 0; }
  button { font-size:18px; font-weight:700; border:none; border-radius:12px; padding:12px 20px; margin:4px; color:#fff; }
  .plus { background:#10b981; } .minus { background:#ef4444; } .reset { background:#64748b; font-size:14px; }
</style>
</head>
<body>
  <div class="box">
    <h3>Interactive Counter</h3>
    <div id="num">0</div>
    <button class="minus" onclick="chg(-1)">-</button>
    <button class="plus" onclick="chg(1)">+</button><br>
    <button class="reset" onclick="count=0;render()">Reset</button>
  </div>
<script>
  let count = 0;
  function render(){ document.getElementById('num').innerText = count; }
  function chg(v){ count += v; render(); }
</script>
</body>
</html>"""
    ),
    HtmlTemplate(
        "Profile Card",
        """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<style>
  body { margin:0; padding:32px 16px; background:#f1f5f9; font-family:system-ui; display:flex; justify-content:center; }
  .card { width:100%; max-width:340px; background:#fff; border-radius:24px; padding:24px; text-align:center; box-shadow:0 12px 30px rgba(15,23,42,.1); }
  .avatar { width:78px; height:78px; border-radius:50%; background:linear-gradient(135deg,#ec4899,#6366f1); color:#fff; display:flex; align-items:center; justify-content:center; font-size:30px; font-weight:800; margin:0 auto 12px; }
  h2 { margin:4px 0; color:#0f172a; } .role { color:#6366f1; font-weight:600; font-size:13px; margin-bottom:14px; }
  .pill { display:inline-block; background:#eef2ff; color:#3730a3; padding:5px 12px; border-radius:99px; font-size:12px; margin:3px; }
</style>
</head>
<body>
  <div class="card">
    <div class="avatar">OT</div>
    <h2>Aarav Sharma</h2>
    <div class="role">UI Designer &amp; Web Creator</div>
    <p style="font-size:13px;color:#475569;line-height:1.5">Crafting clean websites, digital cards, and interactive prototypes right from Android.</p>
    <div><span class="pill">HTML5</span><span class="pill">CSS3</span><span class="pill">JavaScript</span></div>
  </div>
</body>
</html>"""
    ),
    HtmlTemplate(
        "Digital Clock",
        """<!DOCTYPE html>
<html>
<head>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<style>
  body { margin:0; height:92vh; display:flex; flex-direction:column; align-items:center; justify-content:center; background:#020617; color:#22d3ee; font-family:monospace; }
  #clock { font-size:48px; font-weight:700; text-shadow:0 0 24px rgba(34,211,238,.6); }
  #date { margin-top:10px; color:#94a3b8; font-size:15px; }
</style>
</head>
<body>
  <div id="clock">--:--:--</div>
  <div id="date"></div>
<script>
  function tick(){
    const d = new Date();
    document.getElementById('clock').innerText = d.toLocaleTimeString();
    document.getElementById('date').innerText = d.toDateString();
  }
  tick(); setInterval(tick, 1000);
</script>
</body>
</html>"""
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HtmlToWebStudioScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var htmlCode by remember { mutableStateOf(StarterTemplates[0].code) }
    var viewMode by remember { mutableIntStateOf(0) } // 0=Split, 1=Code, 2=Full Preview
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("HTML to Web Live Studio", fontWeight = FontWeight.Bold) },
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
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StarterTemplates) { tpl ->
                        FilterChip(
                            selected = htmlCode == tpl.code,
                            onClick = { htmlCode = tpl.code },
                            label = { Text(tpl.name, fontSize = 12.sp) }
                        )
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Split View", "Code Only", "Full Web Preview").forEachIndexed { idx, lbl ->
                        FilterChip(
                            selected = viewMode == idx,
                            onClick = { viewMode = idx },
                            label = { Text(lbl, fontSize = 12.sp) }
                        )
                    }
                }
            }

            if (viewMode != 1) {
                item {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        SandboxedHtmlPreview(
                            html = htmlCode,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(if (viewMode == 2) 440.dp else 240.dp),
                            onWebViewReady = { webViewRef = it }
                        )
                    }
                }
            }

            if (viewMode != 2) {
                item {
                    val snippets = listOf("<h2>Heading</h2>", "<p>Text</p>", "<button onclick=\"alert('Hi')\">Btn</button>", "<hr>")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(snippets) { chip ->
                            FilterChip(
                                selected = false,
                                onClick = {
                                    htmlCode = if (htmlCode.contains("</body>")) {
                                        htmlCode.replace("</body>", "  $chip\n</body>")
                                    } else {
                                        "$htmlCode\n$chip"
                                    }
                                },
                                label = { Text("+ ${chip.take(10)}", fontSize = 11.sp, fontFamily = FontFamily.Monospace) }
                            )
                        }
                    }
                }
                item {
                    OutlinedTextField(
                        value = htmlCode,
                        onValueChange = { htmlCode = it },
                        label = { Text("HTML / CSS / JS Source Code") },
                        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 17.sp),
                        minLines = if (viewMode == 1) 16 else 8,
                        maxLines = 22,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            WebFileExportUtils.shareFile(
                                context = context,
                                filename = "omnitools_website.html",
                                content = htmlCode,
                                mimeType = "text/html",
                                chooserTitle = "Export / Share HTML Webpage"
                            )
                        },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export .HTML", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                    OutlinedButton(
                        onClick = { ImageExportUtils.copyToClipboard(context, htmlCode, "HTML Code") },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Copy Code", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = {
                        val wv = webViewRef
                        if (wv != null) {
                            val pdf = exportWebViewSnapshotPdf(context, wv)
                            if (pdf != null) {
                                ImageExportUtils.sharePdfFile(context, pdf, "Share Webpage PDF")
                            } else {
                                Toast.makeText(context, "Switch to Split or Preview mode first.", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            Toast.makeText(context, "Switch to Split or Preview mode first.", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Export Preview as PDF", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SandboxedHtmlPreview(
    html: String,
    modifier: Modifier = Modifier,
    onWebViewReady: ((WebView) -> Unit)? = null
) {
    val context = LocalContext.current
    val webView = remember(context) {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            settings.domStorageEnabled = false
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
        }
    }

    DisposableEffect(webView) {
        onWebViewReady?.invoke(webView)
        onDispose {
            webView.stopLoading()
            webView.destroy()
        }
    }

    Box(modifier = modifier) {
        AndroidView(
            factory = { webView },
            update = { view ->
                view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private fun exportWebViewSnapshotPdf(context: android.content.Context, webView: WebView): File? {
    return runCatching {
        val w = webView.width.coerceAtLeast(320)
        val h = webView.height.coerceAtLeast(480)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        webView.draw(canvas)

        val doc = PdfDocument()
        val info = PdfDocument.PageInfo.Builder(w, h, 1).create()
        val page = doc.startPage(info)
        page.canvas.drawBitmap(bmp, 0f, 0f, null)
        doc.finishPage(page)

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "OmniTools_Web_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        bmp.recycle()
        file
    }.getOrNull()
}
