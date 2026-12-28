package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.ExtendedToolsEngine
import com.example.tools.UnitCategory
import com.example.tools.UtilityToolsEngine
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import java.util.Locale

private fun clipCopy(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied!", Toast.LENGTH_SHORT).show()
}

// ---------- Unit Converters (all 18 tools!) ----------

@Composable
internal fun ConverterToolRouterView(toolId: String) {
    val family = ExtendedToolsEngine.unitFamilies[toolId]
    if (family != null) {
        var fromUnit by remember(toolId) { mutableStateOf(family.units.first().first) }
        var toUnit by remember(toolId) { mutableStateOf(family.units.getOrElse(1) { family.units.first() }.first) }
        var input by remember { mutableStateOf("1") }
        val result = ExtendedToolsEngine.convertFamily(toolId, input.toDoubleOrNull() ?: 0.0, fromUnit, toUnit)

        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            ToolCardBox {
                ToolNumberField("Enter ${family.label} ($fromUnit)", input, { input = it }, ChromaTeal)
                Text("From", color = StudioTextSecondary, style = MaterialTheme.typography.labelSmall)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    family.units.forEach { (u, _) -> FilterChip(selected = fromUnit == u, onClick = { fromUnit = u }, label = { Text(u) }) }
                }
                Text("To", color = StudioTextSecondary, style = MaterialTheme.typography.labelSmall)
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    family.units.forEach { (u, _) -> FilterChip(selected = toUnit == u, onClick = { toUnit = u }, label = { Text(u) }) }
                }
            }
            ToolCardBox {
                Text("Result", color = StudioTextSecondary, style = MaterialTheme.typography.labelSmall)
                Text("${UtilityToolsEngine.formatNumber(result)} $toUnit", style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = KineYellow)
            }
        }
        return
    }

    var text by remember(toolId) { mutableStateOf(if (toolId == "roman_num") "2027" else if (toolId == "num_to_words") "125000" else "25") }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            when (toolId) {
                "conv_temp" -> {
                    ToolNumberField("Celsius (°C)", text, { text = it }, KineYellow)
                    val c = text.toDoubleOrNull() ?: 0.0
                    ResultStatRow("Fahrenheit (°F)", "${UtilityToolsEngine.formatNumber(UtilityToolsEngine.convertUnit(UnitCategory.TEMPERATURE, c, "°C", "°F"))} °F", KineYellow)
                    ResultStatRow("Kelvin (K)", "${UtilityToolsEngine.formatNumber(UtilityToolsEngine.convertUnit(UnitCategory.TEMPERATURE, c, "°C", "K"))} K", ChromaTeal)
                }
                "conv_fuel" -> {
                    ToolNumberField("Value (km/L)", text, { text = it }, KineYellow)
                    val kml = (text.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.01)
                    ResultStatRow("Miles per Gallon (US)", String.format(Locale.US, "%.2f mpg", kml * 2.35215), KineYellow)
                    ResultStatRow("L / 100 km", String.format(Locale.US, "%.2f L/100km", 100.0 / kml), ChromaTeal)
                }
                "conv_shoe" -> {
                    ToolNumberField("Indian / UK Shoe Size", text, { text = it }, KineYellow)
                    val uk = text.toDoubleOrNull() ?: 8.0
                    ResultStatRow("US Men", UtilityToolsEngine.formatNumber(uk + 1.0), KineYellow)
                    ResultStatRow("US Women", UtilityToolsEngine.formatNumber(uk + 2.0), ChromaTeal)
                    ResultStatRow("EU Size", UtilityToolsEngine.formatNumber(uk + 34.0), Color(0xFF4ADE80))
                }
                "roman_num" -> {
                    DocTextField("Number (1–3999) or Roman (XIV)", text, { text = it })
                    val asInt = text.trim().toIntOrNull()
                    if (asInt != null) {
                        ResultStatRow("Roman Numeral", ExtendedToolsEngine.intToRoman(asInt), KineYellow)
                    } else {
                        val decoded = ExtendedToolsEngine.romanToInt(text)
                        ResultStatRow("Decimal", decoded?.toString() ?: "Invalid Roman", KineYellow)
                    }
                }
                else -> { // num_to_words
                    ToolNumberField("Enter Number", text, { text = it.filter(Char::isDigit) }, KineYellow)
                    val n = text.toLongOrNull() ?: 0L
                    Text(ExtendedToolsEngine.numberToIndianWords(n), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = KineYellow)
                }
            }
        }
    }
}

// ---------- Text Tools (all 16 non-notes tools!) ----------

@Composable
internal fun TextUtilityRouterView(toolId: String) {
    val context = LocalContext.current
    var input by remember(toolId) { mutableStateOf("Hello World\nYT Video Editor\nHello World\nOmniTools 129") }
    var extraA by remember { mutableStateOf("") }
    var extraB by remember { mutableStateOf("") }
    var repeatCount by remember { mutableStateOf("5") }
    var styleIdx by remember { mutableIntStateOf(0) }

    val output = remember(toolId, input, extraA, extraB, repeatCount, styleIdx) {
        when (toolId) {
            "case_conv" -> "UPPER:\n${input.uppercase(Locale.US)}\n\nlower:\n${input.lowercase(Locale.US)}\n\nTitle:\n${UtilityToolsEngine.toTitleCase(input)}"
            "dedupe_lines" -> input.lines().distinct().joinToString("\n")
            "sort_lines" -> input.lines().sorted().joinToString("\n")
            "reverse_text" -> input.reversed()
            "clean_spaces" -> input.lines().map { it.replace(Regex("\\s+"), " ").trim() }.filter { it.isNotEmpty() }.joinToString("\n")
            "find_replace" -> if (extraA.isEmpty()) input else input.replace(extraA, extraB)
            "prefix_suffix" -> input.lines().joinToString("\n") { "$extraA$it$extraB" }
            "line_numbers" -> input.lines().mapIndexed { i, l -> "${i + 1}. $l" }.joinToString("\n")
            "lorem_gen" -> List((repeatCount.toIntOrNull() ?: 3).coerceIn(1, 10)) {
                "Lorem ipsum dolor sit amet, consectetur adipiscing elit, sed do eiusmod tempor incididunt ut labore et dolore magna aliqua."
            }.joinToString("\n\n")
            "text_repeater" -> List((repeatCount.toIntOrNull() ?: 5).coerceIn(1, 100)) { input }.joinToString("\n")
            "text_hashtags" -> UtilityToolsEngine.toHashtags(input)
            "text_slug" -> input.lowercase(Locale.US).replace(Regex("[^a-z0-9]+"), "-").trim('-')
            "morse_code" -> if (input.all { it in ".- /" }) ExtendedToolsEngine.fromMorse(input) else ExtendedToolsEngine.toMorse(input)
            "char_freq" -> input.lowercase(Locale.US).filter { !it.isWhitespace() }.groupingBy { it }.eachCount()
                .entries.sortedByDescending { it.value }.take(12).joinToString("  •  ") { "'${it.key}': ${it.value}" }
            else -> ExtendedToolsEngine.toFancyUnicode(input, styleIdx) // fancy_text
        }
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            if (toolId != "lorem_gen") DocTextField("Input Text", input, { input = it }, minLines = 3)
            when (toolId) {
                "find_replace" -> {
                    DocTextField("Find", extraA, { extraA = it })
                    DocTextField("Replace With", extraB, { extraB = it })
                }
                "prefix_suffix" -> {
                    DocTextField("Prefix", extraA, { extraA = it })
                    DocTextField("Suffix", extraB, { extraB = it })
                }
                "lorem_gen", "text_repeater" -> ToolNumberField("Count", repeatCount, { repeatCount = it.filter(Char::isDigit) }, KineYellow)
                "fancy_text" -> Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Bold", "Italic", "Double", "Bubble").forEachIndexed { idx, name ->
                        FilterChip(selected = styleIdx == idx, onClick = { styleIdx = idx }, label = { Text(name) })
                    }
                }
            }
        }
        ToolCardBox {
            Text("Output", color = ChromaTeal, fontWeight = FontWeight.Bold)
            Text(output, color = StudioTextPrimary, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { clipCopy(context, "Output", output) },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Copy Output")
            }
        }
    }
}

// ---------- Developer & Security Tools ----------

@Composable
internal fun DevSecurityRouterView(toolId: String) {
    val context = LocalContext.current
    var input by remember(toolId) { mutableStateOf(if (toolId == "json_format") "{\"app\":\"YT Video Editor\",\"tools\":129}" else "Hello OmniTools!") }
    var extra by remember(toolId) { mutableStateOf(if (toolId == "caesar_cipher") "3" else if (toolId == "pin_gen") "6" else if (toolId == "uuid_gen") "5" else "[0-9]+") }
    var decodeMode by remember { mutableStateOf(false) }
    var genSeed by remember { mutableIntStateOf(0) }

    val output = remember(toolId, input, extra, decodeMode, genSeed) {
        when (toolId) {
            "password_check" -> {
                val label = UtilityToolsEngine.passwordStrengthLabel(input)
                "Strength: $label\nLength: ${input.length} chars\nDigits: ${input.any(Char::isDigit)}\nUppercase: ${input.any(Char::isUpperCase)}\nSymbols: ${input.any { !it.isLetterOrDigit() }}"
            }
            "pin_gen" -> ExtendedToolsEngine.generatePin(extra.toIntOrNull() ?: 6)
            "base64_tool" -> if (decodeMode) ExtendedToolsEngine.base64Decode(input) else ExtendedToolsEngine.base64Encode(input)
            "url_encode" -> if (decodeMode) ExtendedToolsEngine.urlDecode(input) else ExtendedToolsEngine.urlEncode(input)
            "json_format" -> ExtendedToolsEngine.formatJson(input)
            "hash_md5" -> ExtendedToolsEngine.hashString(input, "MD5")
            "hash_sha1" -> ExtendedToolsEngine.hashString(input, "SHA-1")
            "hash_sha256" -> ExtendedToolsEngine.hashString(input, "SHA-256")
            "base_conv" -> {
                val n = input.trim().toLongOrNull()
                if (n == null) "Enter a valid decimal integer"
                else "DEC: $n\nHEX: ${n.toString(16).uppercase(Locale.US)}\nBIN: ${n.toString(2)}\nOCT: ${n.toString(8)}"
            }
            "binary_text" -> if (decodeMode) ExtendedToolsEngine.binaryToText(input) else ExtendedToolsEngine.textToBinary(input)
            "uuid_gen" -> ExtendedToolsEngine.generateUuids(extra.toIntOrNull() ?: 5)
            "regex_test" -> runCatching {
                val matches = Regex(extra).findAll(input).map { it.value }.toList()
                if (matches.isEmpty()) "No matches found." else "Matches (${matches.size}):\n${matches.joinToString("\n")}"
            }.getOrElse { "Invalid Regex: ${it.message}" }
            else -> ExtendedToolsEngine.caesarCipher(input, (extra.toIntOrNull() ?: 3) * if (decodeMode) -1 else 1)
        }
    }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            if (toolId !in listOf("pin_gen", "uuid_gen")) {
                DocTextField("Input", input, { input = it }, minLines = 3)
            }
            if (toolId in listOf("base64_tool", "url_encode", "binary_text", "caesar_cipher")) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !decodeMode, onClick = { decodeMode = false }, label = { Text("Encode / Encrypt") })
                    FilterChip(selected = decodeMode, onClick = { decodeMode = true }, label = { Text("Decode / Decrypt") })
                }
            }
            if (toolId in listOf("caesar_cipher", "pin_gen", "uuid_gen", "regex_test")) {
                DocTextField(if (toolId == "regex_test") "Regex Pattern" else if (toolId == "caesar_cipher") "Shift Amount" else "Length / Count", extra, { extra = it })
            }
            if (toolId in listOf("pin_gen", "uuid_gen")) {
                OutlinedButton(onClick = { genSeed++ }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                    Text("Regenerate", color = KineYellow)
                }
            }
        }
        ToolCardBox {
            Text(output, color = KineYellow, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.bodyMedium)
            Button(
                onClick = { clipCopy(context, "Result", output) },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Copy Result") }
        }
    }
}

// ---------- Time, Utilities & Fun ----------

@Composable
internal fun FunUtilityRouterView(toolId: String) {
    var tally by remember { mutableIntStateOf(0) }
    var dice by remember { mutableStateOf(listOf(6)) }
    var coin by remember { mutableStateOf("Tap Flip!") }
    var minText by remember { mutableStateOf("1") }
    var maxText by remember { mutableStateOf("100") }
    var pickedNum by remember { mutableStateOf("—") }

    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ToolCardBox {
            when (toolId) {
                "tally_counter" -> {
                    Text("$tally", style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.ExtraBold), color = KineYellow)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { tally++ }, colors = ButtonDefaults.buttonColors(containerColor = ChromaTeal), modifier = Modifier.weight(1f).height(52.dp)) { Text("+1", color = Color.Black, fontSize = 20.sp, fontWeight = FontWeight.Bold) }
                        OutlinedButton(onClick = { tally = (tally - 1).coerceAtLeast(0) }, modifier = Modifier.weight(1f).height(52.dp)) { Text("-1", color = Color.White, fontSize = 18.sp) }
                        OutlinedButton(onClick = { tally = 0 }, modifier = Modifier.height(52.dp)) { Text("Reset", color = CinemaCrimson) }
                    }
                }
                "dice_roller" -> {
                    Text(dice.joinToString("  •  ") { "🎲 $it" }, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = KineYellow)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 3).forEach { n ->
                            Button(onClick = { dice = ExtendedToolsEngine.rollDice(n) }, colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson), modifier = Modifier.weight(1f).height(48.dp)) { Text("Roll $n") }
                        }
                    }
                }
                "coin_flip" -> {
                    Text(coin, style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold), color = ChromaTeal)
                    Button(onClick = { coin = ExtendedToolsEngine.flipCoin() }, colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson), modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Flip Coin") }
                }
                else -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ToolNumberField("Min", minText, { minText = it }, KineYellow, Modifier.weight(1f))
                        ToolNumberField("Max", maxText, { maxText = it }, ChromaTeal, Modifier.weight(1f))
                    }
                    Text(pickedNum, style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold), color = KineYellow)
                    Button(
                        onClick = { pickedNum = ExtendedToolsEngine.randomInRange(minText.toIntOrNull() ?: 1, maxText.toIntOrNull() ?: 100).toString() },
                        colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text("Pick Random Number") }
                }
            }
        }
    }
}
