package com.example.ui.tools.creator

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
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
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.ImageExportUtils
import java.net.URLEncoder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppDirectAndRepeaterScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0 = WhatsApp Direct Chat, 1 = Text Repeater, 2 = Invisible Blank Message
    BackHandler { onBack() }
    val context = LocalContext.current

    var countryCode by remember { mutableStateOf("91") }
    var phoneNumber by remember { mutableStateOf("") }
    var waMessage by remember { mutableStateOf("Hello! Reaching out to you.") }

    var repeatSource by remember { mutableStateOf("Sorry! ") }
    var repeatCount by remember { mutableFloatStateOf(25f) }
    var newLineEach by remember { mutableStateOf(false) }
    var numberLines by remember { mutableStateOf(false) }

    var blankLinesCount by remember { mutableFloatStateOf(5f) }

    val repeatOutput = remember(repeatSource, repeatCount, newLineEach, numberLines) {
        val n = repeatCount.toInt().coerceIn(1, 500)
        val sep = if (newLineEach || numberLines) "\n" else " "
        (1..n).joinToString(sep) { idx ->
            if (numberLines) "$idx. $repeatSource" else repeatSource
        }
    }
    val blankPayload = remember(blankLinesCount) {
        val filler = "\u3164"
        List(blankLinesCount.toInt()) { filler }.joinToString("\n")
    }

    val title = when (mode) {
        0 -> "WhatsApp Direct Chat"
        1 -> "Text Repeater (1000x)"
        else -> "Blank / Invisible Message"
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
            when (mode) {
                0 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("91" to "🇮🇳 +91", "1" to "🇺🇸 +1", "971" to "🇦🇪 +971", "44" to "🇬🇧 +44").forEach { (code, label) ->
                                FilterChip(selected = countryCode == code, onClick = { countryCode = code }, label = { Text(label, fontSize = 11.5.sp) })
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = countryCode,
                                onValueChange = { countryCode = it.filter { c -> c.isDigit() } },
                                label = { Text("Code") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.width(88.dp)
                            )
                            OutlinedTextField(
                                value = phoneNumber,
                                onValueChange = { phoneNumber = it.filter { c -> c.isDigit() } },
                                label = { Text("Phone Number (without saving)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = waMessage,
                            onValueChange = { waMessage = it },
                            label = { Text("Optional Message") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Button(
                            onClick = {
                                val full = (countryCode + phoneNumber).trim()
                                if (full.length < 8) {
                                    Toast.makeText(context, "Enter a valid phone number", Toast.LENGTH_SHORT).show()
                                } else {
                                    val encoded = URLEncoder.encode(waMessage, "UTF-8")
                                    val url = "https://wa.me/$full?text=$encoded"
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }.onFailure {
                                        Toast.makeText(context, "Unable to open WhatsApp/Browser", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Open Chat Directly", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                1 -> {
                    item {
                        OutlinedTextField(value = repeatSource, onValueChange = { repeatSource = it }, label = { Text("Text or Emoji to Repeat") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Column {
                            Text("Repeat Count: ${repeatCount.toInt()} times", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Slider(value = repeatCount, onValueChange = { repeatCount = it }, valueRange = 1f..500f)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Put each repeat on a New Line", fontSize = 13.sp)
                                Switch(checked = newLineEach, onCheckedChange = { newLineEach = it })
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Add Line Numbers (1., 2., ...)", fontSize = 13.sp)
                                Switch(checked = numberLines, onCheckedChange = { numberLines = it })
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(repeatOutput.take(400) + if (repeatOutput.length > 400) "..." else "", modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { ImageExportUtils.copyToClipboard(context, repeatOutput, "Repeated Text") }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Copy All", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = { ImageExportUtils.shareText(context, repeatOutput) }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Share", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Text("Send invisible blank messages on WhatsApp or create clean empty spacing in Instagram Bio!", fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Blank Rows: ${blankLinesCount.toInt()}", fontWeight = FontWeight.Bold)
                        Slider(value = blankLinesCount, onValueChange = { blankLinesCount = it }, valueRange = 1f..30f)
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(onClick = { ImageExportUtils.copyToClipboard(context, blankPayload, "Invisible Text") }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Copy Blank Message", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(onClick = { ImageExportUtils.shareText(context, blankPayload) }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Icon(Icons.Default.Share, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Send", fontWeight = FontWeight.Bold)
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
fun StylishGamingAndEmojiArtScreen(isEmojiArt: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var nameInput by remember(isEmojiArt) { mutableStateOf(if (isEmojiArt) "LOVE" else "SHADOW KING") }

    val results = remember(nameInput, isEmojiArt) {
        val text = nameInput.ifBlank { "PRO" }
        if (isEmojiArt) {
            val emojis = listOf("🔥", "❤️", "✨", "⚡", "👑", "💎")
            emojis.map { em ->
                "$em$em$em $text $em$em$em\n" +
                    "★━━━━━━━━━━━━━━★\n" +
                    "  ${text.uppercase().toCharArray().joinToString(" $em ")}\n" +
                    "★━━━━━━━━━━━━━━★"
            }
        } else {
            val bold = toUnicodeStyle(text, 0x1D400, 0x1D41A)
            val script = toUnicodeStyle(text, 0x1D4D0, 0x1D4EA)
            val monospace = toUnicodeStyle(text, 0x1D670, 0x1D68A)
            listOf(
                "꧁༒☬$bold☬༒꧂",
                "★彡[$bold]彡★",
                "亗 $monospace 亗",
                "▄︻デ$text══━一",
                "『$script』",
                "×͜× ᴄʀᴀᴢʏ $text ×͜×",
                "♛ ＫＩＮＧ • $bold ♛",
                "⚡ $monospace ⚡",
                "✿•˖✶ $script ✶˖•✿",
                "◥▓▓ $bold ▓▓◤"
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEmojiArt) "Emoji & Symbol Art Maker" else "Stylish Gaming Name Maker", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text(if (isEmojiArt) "Enter Word or Greeting" else "Enter Gaming ID / Bio Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(results) { styled ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { ImageExportUtils.copyToClipboard(context, styled, "Styled Text") }
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(styled, modifier = Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        IconButton(onClick = { ImageExportUtils.copyToClipboard(context, styled, "Styled Text") }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                        }
                    }
                }
            }
        }
    }
}

private fun toUnicodeStyle(input: String, upperBase: Int, lowerBase: Int): String {
    val sb = StringBuilder()
    for (ch in input) {
        when (ch) {
            in 'A'..'Z' -> sb.appendCodePoint(upperBase + (ch - 'A'))
            in 'a'..'z' -> sb.appendCodePoint(lowerBase + (ch - 'a'))
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}
