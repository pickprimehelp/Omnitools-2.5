package com.example.ui.tools.pdf

import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.ImageExportUtils
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextDevAndMarkdownToolsScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0=Line Cleaner & Sorter, 1=Find & Replace Pro, 2=JSON Formatter, 3=Markdown to PDF
    BackHandler { onBack() }
    val context = LocalContext.current

    var rawText by remember(mode) {
        mutableStateOf(
            when (mode) {
                2 -> "{\"app\":\"OmniTools\",\"tools\":105,\"features\":[\"Resume\",\"QR\",\"Finance\"],\"offline\":true}"
                3 -> "# Project Notes\n\n## Key Goals\n- Launch 105+ pro tools\n- Export clean A4 PDFs\n\nThank you for using OmniTools!"
                else -> "Apple\nBanana\nApple\nMango\n\nOrange\nBanana"
            }
        )
    }

    var removeDuplicates by remember { mutableStateOf(true) }
    var removeBlank by remember { mutableStateOf(true) }
    var sortMode by remember { mutableIntStateOf(0) } // 0=none, 1=A-Z, 2=Z-A
    var addLineNumbers by remember { mutableStateOf(false) }

    var findWord by remember { mutableStateOf("Apple") }
    var replaceWord by remember { mutableStateOf("Kiwi") }
    var caseSensitive by remember { mutableStateOf(false) }

    var minifyJson by remember { mutableStateOf(false) }

    val cleaned = remember(rawText, removeDuplicates, removeBlank, sortMode, addLineNumbers) {
        var lines = rawText.lines().map { it.trim() }
        if (removeBlank) lines = lines.filter { it.isNotEmpty() }
        if (removeDuplicates) lines = lines.distinct()
        lines = when (sortMode) {
            1 -> lines.sorted()
            2 -> lines.sortedDescending()
            else -> lines
        }
        if (addLineNumbers) lines = lines.mapIndexed { idx, s -> "${idx + 1}. $s" }
        lines.joinToString("\n")
    }
    val replaced = remember(rawText, findWord, replaceWord, caseSensitive) {
        if (findWord.isEmpty()) rawText else rawText.replace(findWord, replaceWord, ignoreCase = !caseSensitive)
    }
    val formatted = remember(rawText, minifyJson) {
        val t = rawText.trim()
        runCatching {
            when {
                t.startsWith("{") -> {
                    val obj = JSONObject(t)
                    if (minifyJson) obj.toString() else obj.toString(2)
                }
                t.startsWith("[") -> {
                    val arr = JSONArray(t)
                    if (minifyJson) arr.toString() else arr.toString(2)
                }
                else -> "JSON must start with { or ["
            }
        }.getOrElse { "Syntax Error: ${it.message}" }
    }
    val plainPreview = remember(rawText) {
        rawText.lines().joinToString("\n") { line ->
            when {
                line.startsWith("# ") -> line.removePrefix("# ").uppercase()
                line.startsWith("## ") -> line.removePrefix("## ")
                line.startsWith("- ") -> "• " + line.removePrefix("- ")
                else -> line
            }
        }
    }

    val title = when (mode) {
        0 -> "Line Cleaner & Sorter"
        1 -> "Find & Replace Pro"
        2 -> "JSON Formatter & Validator"
        else -> "Markdown to PDF Studio"
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.Bold) },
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
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("Input Content") },
                    minLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            when (mode) {
                0 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Remove Duplicate Lines", fontSize = 13.sp)
                                Switch(checked = removeDuplicates, onCheckedChange = { removeDuplicates = it })
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Remove Empty Lines", fontSize = 13.sp)
                                Switch(checked = removeBlank, onCheckedChange = { removeBlank = it })
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Add Line Numbers", fontSize = 13.sp)
                                Switch(checked = addLineNumbers, onCheckedChange = { addLineNumbers = it })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf("Original", "Sort A→Z", "Sort Z→A").forEachIndexed { i, lbl ->
                                    FilterChip(selected = sortMode == i, onClick = { sortMode = i }, label = { Text(lbl, fontSize = 12.sp) })
                                }
                            }
                        }
                    }
                    item { OutputCopyCard(cleaned, context) }
                }
                1 -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = findWord, onValueChange = { findWord = it }, label = { Text("Find Text") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = replaceWord, onValueChange = { replaceWord = it }, label = { Text("Replace With") }, modifier = Modifier.fillMaxWidth())
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Case Sensitive Match", fontSize = 13.sp)
                                Switch(checked = caseSensitive, onCheckedChange = { caseSensitive = it })
                            }
                        }
                    }
                    item { OutputCopyCard(replaced, context) }
                }
                2 -> {
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Minify JSON (Compact single-line)", fontSize = 13.sp)
                            Switch(checked = minifyJson, onCheckedChange = { minifyJson = it })
                        }
                    }
                    item { OutputCopyCard(formatted, context) }
                }
                else -> {
                    item {
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(plainPreview, modifier = Modifier.padding(14.dp), fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    val pdf = exportPlainTextPdf(context, plainPreview)
                                    if (pdf != null) ImageExportUtils.sharePdfFile(context, pdf, "Share Markdown PDF")
                                },
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Share PDF", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    val pdf = exportPlainTextPdf(context, plainPreview)
                                    if (pdf != null) ImageExportUtils.openPdfFile(context, pdf)
                                },
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Text("Open PDF", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OutputCopyCard(text: String, context: android.content.Context) {
    Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            Text(text, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
            Button(onClick = { ImageExportUtils.copyToClipboard(context, text) }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                Icon(Icons.Default.ContentCopy, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Copy Result", fontWeight = FontWeight.Bold)
            }
        }
    }
}

private fun exportPlainTextPdf(context: android.content.Context, content: String): File? {
    return runCatching {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(15, 23, 42)
            textSize = 13f
        }
        val layout = StaticLayout.Builder.obtain(content, 0, content.length, tp, 515)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .build()
        page.canvas.save()
        page.canvas.translate(40f, 48f)
        layout.draw(page.canvas)
        page.canvas.restore()
        doc.finishPage(page)

        val dir = File(context.cacheDir, "pdfs").apply { mkdirs() }
        val file = File(dir, "OmniTools_Doc_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        file
    }.getOrNull()
}
