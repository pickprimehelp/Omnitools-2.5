package com.example.ui.tools.pdf

import android.util.Base64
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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.material3.OutlinedButton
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
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.util.ImageExportUtils
import java.net.URLDecoder
import java.net.URLEncoder
import java.security.SecureRandom
import kotlin.math.log2

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordAndSecurityToolsScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0 = Password Generator, 1 = Secret Message Encryptor / Base64 / URL, 2 = Morse & Binary
    BackHandler { onBack() }
    val context = LocalContext.current

    // Password state
    var length by remember { mutableFloatStateOf(16f) }
    var useUpper by remember { mutableStateOf(true) }
    var useLower by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSymbols by remember { mutableStateOf(true) }
    var regenTick by remember { mutableIntStateOf(0) }

    val generatedPassword = remember(length, useUpper, useLower, useDigits, useSymbols, regenTick) {
        generateSecurePassword(length.toInt(), useUpper, useLower, useDigits, useSymbols)
    }

    // Encryptor state
    var cipherInput by remember { mutableStateOf("Meet at 6 PM near Central Park!") }
    var cipherKey by remember { mutableStateOf("omnikey") }
    var cipherMode by remember { mutableIntStateOf(0) } // 0=Encrypt Keyed, 1=Decrypt Keyed, 2=Base64 Enc, 3=Base64 Dec, 4=URL Enc

    // Morse / Binary state
    var codeInput by remember { mutableStateOf("HELLO OMNITOOLS") }
    var codeMode by remember { mutableIntStateOf(0) } // 0=Text->Morse, 1=Morse->Text, 2=Text->Binary, 3=Binary->Text

    val cipherResult = remember(cipherInput, cipherKey, cipherMode) {
        runCatching {
            when (cipherMode) {
                0 -> xorEncrypt(cipherInput, cipherKey.ifBlank { "key" })
                1 -> xorDecrypt(cipherInput, cipherKey.ifBlank { "key" })
                2 -> Base64.encodeToString(cipherInput.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
                3 -> String(Base64.decode(cipherInput.trim(), Base64.DEFAULT), Charsets.UTF_8)
                else -> URLEncoder.encode(cipherInput, "UTF-8")
            }
        }.getOrElse { "Invalid encoded input for this mode." }
    }
    val translated = remember(codeInput, codeMode) {
        when (codeMode) {
            0 -> textToMorse(codeInput)
            1 -> morseToText(codeInput)
            2 -> codeInput.toByteArray(Charsets.UTF_8).joinToString(" ") { b -> Integer.toBinaryString(b.toInt() and 0xFF).padStart(8, '0') }
            else -> runCatching {
                val bytes = codeInput.trim().split(Regex("\\s+")).filter { it.isNotBlank() }.map { it.toInt(2).toByte() }.toByteArray()
                String(bytes, Charsets.UTF_8)
            }.getOrElse { "Enter space-separated 8-bit binary bytes (e.g. 01001000 01101001)" }
        }
    }

    val title = when (mode) {
        0 -> "Password & Strength Studio"
        1 -> "Message Encryptor & Base64"
        else -> "Morse & Binary Translator"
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
                    val poolSize = (if (useUpper) 26 else 0) + (if (useLower) 26 else 0) + (if (useDigits) 10 else 0) + (if (useSymbols) 22 else 0)
                    val entropy = if (poolSize > 1) length * log2(poolSize.toDouble()) else 0.0
                    val strengthProgress = (entropy / 110.0).toFloat().coerceIn(0.1f, 1f)
                    val strengthLabel = when {
                        entropy >= 80 -> "Unbreakable (${entropy.toInt()} bits)"
                        entropy >= 55 -> "Very Strong (${entropy.toInt()} bits)"
                        entropy >= 36 -> "Moderate (${entropy.toInt()} bits)"
                        else -> "Weak (${entropy.toInt()} bits)"
                    }

                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Generated Password", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(generatedPassword, fontSize = 20.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                                LinearProgressIndicator(
                                    progress = { strengthProgress },
                                    modifier = Modifier.fillMaxWidth().height(8.dp),
                                    color = if (entropy >= 55) EmeraldSuccess else GoldAccent
                                )
                                Text(strengthLabel, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = { ImageExportUtils.copyToClipboard(context, generatedPassword, "Password") }, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Copy", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(onClick = { regenTick++ }, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Icon(Icons.Default.Refresh, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Regenerate", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Password Length: ${length.toInt()} characters", fontWeight = FontWeight.Bold)
                            Slider(value = length, onValueChange = { length = it }, valueRange = 6f..32f)
                            ToggleLine("Uppercase Letters (A-Z)", useUpper) { useUpper = it }
                            ToggleLine("Lowercase Letters (a-z)", useLower) { useLower = it }
                            ToggleLine("Numbers (0-9)", useDigits) { useDigits = it }
                            ToggleLine("Special Symbols (!@#\$%)", useSymbols) { useSymbols = it }
                        }
                    }
                }
                1 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Encrypt", "Decrypt", "Base64+", "Base64-", "URL+").forEachIndexed { idx, lbl ->
                                FilterChip(selected = cipherMode == idx, onClick = { cipherMode = idx }, label = { Text(lbl, fontSize = 11.sp) })
                            }
                        }
                    }
                    item {
                        OutlinedTextField(value = cipherInput, onValueChange = { cipherInput = it }, label = { Text("Input Message") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    }
                    if (cipherMode <= 1) {
                        item {
                            OutlinedTextField(value = cipherKey, onValueChange = { cipherKey = it }, label = { Text("Secret Passphrase Key") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                Text(cipherResult, fontFamily = FontFamily.Monospace, fontSize = 13.5.sp)
                                Button(onClick = { ImageExportUtils.copyToClipboard(context, cipherResult, "Output") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy Result", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Text→Morse", "Morse→Text", "Text→Binary", "Binary→Text").forEachIndexed { idx, lbl ->
                                FilterChip(selected = codeMode == idx, onClick = { codeMode = idx }, label = { Text(lbl, fontSize = 11.sp) })
                            }
                        }
                    }
                    item {
                        OutlinedTextField(value = codeInput, onValueChange = { codeInput = it }, label = { Text("Input") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(translated, fontFamily = FontFamily.Monospace, fontSize = 14.sp)
                                Button(onClick = { ImageExportUtils.copyToClipboard(context, translated, "Translation") }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy Output", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleLine(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 13.5.sp)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

private fun generateSecurePassword(len: Int, upper: Boolean, lower: Boolean, digits: Boolean, symbols: Boolean): String {
    val u = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    val l = "abcdefghijklmnopqrstuvwxyz"
    val d = "0123456789"
    val s = "!@#\$%^&*()-_=+[]{}?"
    val pool = buildString {
        if (upper) append(u)
        if (lower) append(l)
        if (digits) append(d)
        if (symbols) append(s)
    }.ifEmpty { l + d }
    val rnd = SecureRandom()
    return (1..len).map { pool[rnd.nextInt(pool.length)] }.joinToString("")
}

private fun xorEncrypt(plain: String, key: String): String {
    val pBytes = plain.toByteArray(Charsets.UTF_8)
    val kBytes = key.toByteArray(Charsets.UTF_8)
    val out = ByteArray(pBytes.size) { i -> (pBytes[i].toInt() xor kBytes[i % kBytes.size].toInt()).toByte() }
    return Base64.encodeToString(out, Base64.NO_WRAP)
}

private fun xorDecrypt(cipher: String, key: String): String {
    val cBytes = Base64.decode(cipher.trim(), Base64.DEFAULT)
    val kBytes = key.toByteArray(Charsets.UTF_8)
    val out = ByteArray(cBytes.size) { i -> (cBytes[i].toInt() xor kBytes[i % kBytes.size].toInt()).toByte() }
    return String(out, Charsets.UTF_8)
}

private val MORSE_MAP = mapOf(
    'A' to ".-", 'B' to "-...", 'C' to "-.-.", 'D' to "-..", 'E' to ".", 'F' to "..-.",
    'G' to "--.", 'H' to "....", 'I' to "..", 'J' to ".---", 'K' to "-.-", 'L' to ".-..",
    'M' to "--", 'N' to "-.", 'O' to "---", 'P' to ".--.", 'Q' to "--.-", 'R' to ".-.",
    'S' to "...", 'T' to "-", 'U' to "..-", 'V' to "...-", 'W' to ".--", 'X' to "-..-",
    'Y' to "-.--", 'Z' to "--..", '0' to "-----", '1' to ".----", '2' to "..---", '3' to "...--",
    '4' to "....-", '5' to ".....", '6' to "-....", '7' to "--...", '8' to "---..", '9' to "----.", ' ' to "/"
)

private fun textToMorse(text: String): String =
    text.uppercase().mapNotNull { MORSE_MAP[it] }.joinToString(" ")

private fun morseToText(morse: String): String {
    val rev = MORSE_MAP.entries.associate { (k, v) -> v to k }
    return morse.trim().split(Regex("\\s+")).map { rev[it] ?: '?' }.joinToString("")
}
