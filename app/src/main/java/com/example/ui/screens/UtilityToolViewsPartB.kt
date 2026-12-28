package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.QuickNote
import com.example.tools.UtilityToolsEngine
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import kotlinx.coroutines.delay
import java.util.Locale

private fun copyText(context: Context, label: String, text: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(context, "$label copied!", Toast.LENGTH_SHORT).show()
}

// ---------- 7. Word Counter & Text Tools ----------

@Composable
internal fun WordCounterToolView() {
    val context = LocalContext.current
    var text by remember { mutableStateOf("") }
    val stats = remember(text) { UtilityToolsEngine.computeTextStats(text) }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text("Paste script, caption or text") },
                minLines = 4,
                maxLines = 8,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = KineYellow,
                    unfocusedBorderColor = StudioBorder,
                    focusedTextColor = StudioTextPrimary,
                    unfocusedTextColor = StudioTextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(onClick = { text = text.uppercase(Locale.US) }) { Text("UPPER", color = Color.White) }
                OutlinedButton(onClick = { text = text.lowercase(Locale.US) }) { Text("lower", color = Color.White) }
                OutlinedButton(onClick = { text = UtilityToolsEngine.toTitleCase(text) }) { Text("Title", color = Color.White) }
                OutlinedButton(onClick = { text = UtilityToolsEngine.toHashtags(text) }) { Text("#Tags", color = ChromaTeal) }
                OutlinedButton(onClick = { text = text.replace(Regex("\\s+"), " ").trim() }) { Text("Clean", color = KineYellow) }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { if (text.isNotEmpty()) copyText(context, "Text", text) },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Copy")
                }
                OutlinedButton(
                    onClick = { text = "" },
                    modifier = Modifier.height(48.dp)
                ) { Text("Clear", color = StudioTextSecondary) }
            }
        }
        ToolCardBox {
            ResultStatRow("Words", stats.words.toString(), KineYellow)
            ResultStatRow("Characters", stats.characters.toString(), ChromaTeal)
            ResultStatRow("Without Spaces", stats.noSpaces.toString(), StudioTextPrimary)
            ResultStatRow("Sentences", stats.sentences.toString(), StudioTextPrimary)
            ResultStatRow("Lines", stats.lines.toString(), StudioTextPrimary)
            ResultStatRow("Read Time", "~${stats.readTimeSec} sec", Color(0xFF4ADE80))
        }
    }
}

// ---------- 8. Password Generator ----------

@Composable
internal fun PasswordGenToolView() {
    val context = LocalContext.current
    var length by remember { mutableFloatStateOf(16f) }
    var upper by remember { mutableStateOf(true) }
    var lower by remember { mutableStateOf(true) }
    var digits by remember { mutableStateOf(true) }
    var symbols by remember { mutableStateOf(true) }
    var password by remember {
        mutableStateOf(UtilityToolsEngine.generatePassword(16, true, true, true, true))
    }
    val strength = remember(password) { UtilityToolsEngine.passwordStrengthLabel(password) }
    val strengthColor = when (strength) {
        "Very Strong" -> Color(0xFF4ADE80)
        "Strong" -> ChromaTeal
        "Good" -> KineYellow
        else -> CinemaCrimson
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text(
                text = password,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold),
                color = KineYellow
            )
            ResultStatRow("Strength", strength, strengthColor)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { password = UtilityToolsEngine.generatePassword(length.toInt(), upper, lower, digits, symbols) },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Generate")
                }
                OutlinedButton(
                    onClick = { copyText(context, "Password", password) },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = ChromaTeal)
                    Spacer(Modifier.width(4.dp))
                    Text("Copy", color = ChromaTeal)
                }
            }
        }
        ToolCardBox {
            Text("Length: ${length.toInt()} chars", color = StudioTextPrimary, fontWeight = FontWeight.Bold)
            Slider(
                value = length,
                onValueChange = { length = it },
                valueRange = 6f..32f,
                colors = SliderDefaults.colors(thumbColor = KineYellow, activeTrackColor = KineYellow)
            )
            ToggleOptionRow("Uppercase (A-Z)", upper) { upper = it }
            ToggleOptionRow("Lowercase (a-z)", lower) { lower = it }
            ToggleOptionRow("Numbers (0-9)", digits) { digits = it }
            ToggleOptionRow("Symbols (!@#\$%)", symbols) { symbols = it }
        }
    }
}

@Composable
private fun ToggleOptionRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = StudioTextPrimary, style = MaterialTheme.typography.bodyMedium)
        Switch(checked = checked, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = ChromaTeal))
    }
}

// ---------- 9. Color Picker ----------

@Composable
internal fun ColorPickerToolView() {
    val context = LocalContext.current
    var r by remember { mutableFloatStateOf(205f) }
    var g by remember { mutableFloatStateOf(26f) }
    var b by remember { mutableFloatStateOf(47f) }

    val color = Color(r.toInt(), g.toInt(), b.toInt())
    val hex = String.format(Locale.US, "#%02X%02X%02X", r.toInt(), g.toInt(), b.toInt())
    val rgb = "rgb(${r.toInt()}, ${g.toInt()}, ${b.toInt()})"
    val presets = listOf(
        Triple(205, 26, 47), Triple(255, 214, 0), Triple(0, 229, 184),
        Triple(24, 119, 242), Triple(225, 48, 108), Triple(16, 185, 129),
        Triple(124, 58, 237), Triple(255, 255, 255), Triple(15, 23, 42)
    )

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(color)
                    .border(1.dp, StudioBorder, RoundedCornerShape(12.dp))
            )
            ResultStatRow("HEX Code", hex, KineYellow)
            ResultStatRow("RGB Value", rgb, ChromaTeal)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { copyText(context, "HEX", hex) },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Copy HEX") }
                OutlinedButton(
                    onClick = { copyText(context, "RGB", rgb) },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Copy RGB", color = Color.White) }
            }
        }
        ToolCardBox {
            Text("Red (${r.toInt()})", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
            Slider(value = r, onValueChange = { r = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Red, activeTrackColor = Color.Red))
            Text("Green (${g.toInt()})", color = Color(0xFF4ADE80), fontWeight = FontWeight.Bold)
            Slider(value = g, onValueChange = { g = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color.Green, activeTrackColor = Color.Green))
            Text("Blue (${b.toInt()})", color = Color(0xFF60A5FA), fontWeight = FontWeight.Bold)
            Slider(value = b, onValueChange = { b = it }, valueRange = 0f..255f, colors = SliderDefaults.colors(thumbColor = Color(0xFF3B82F6), activeTrackColor = Color(0xFF3B82F6)))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.forEach { (pr, pg, pb) ->
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color(pr, pg, pb))
                            .border(1.5.dp, Color.White.copy(alpha = 0.5f), CircleShape)
                            .clickable { r = pr.toFloat(); g = pg.toFloat(); b = pb.toFloat() }
                    )
                }
            }
        }
    }
}

// ---------- 10. Quick Notes ----------

@Composable
internal fun QuickNotesToolView() {
    val context = LocalContext.current
    var notes by remember { mutableStateOf(UtilityToolsEngine.loadNotes(context)) }
    var titleDraft by remember { mutableStateOf("") }
    var bodyDraft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            OutlinedTextField(
                value = titleDraft,
                onValueChange = { titleDraft = it },
                label = { Text("Note title (e.g. Video Hook)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = bodyDraft,
                onValueChange = { bodyDraft = it },
                label = { Text("Write script, idea or reminder...") },
                minLines = 2,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = {
                    val b = bodyDraft.trim()
                    val t = titleDraft.trim().ifEmpty { "Note ${notes.size + 1}" }
                    if (b.isNotEmpty() || titleDraft.isNotBlank()) {
                        val next = listOf(QuickNote(title = t, body = b)) + notes
                        notes = next
                        UtilityToolsEngine.saveNotes(context, next)
                        titleDraft = ""
                        bodyDraft = ""
                        Toast.makeText(context, "Note saved!", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Save Note", fontWeight = FontWeight.Bold)
            }
        }

        if (notes.isEmpty()) {
            ToolCardBox {
                Text("No saved notes yet. Notes stay saved offline on your device.", color = StudioTextSecondary)
            }
        } else {
            notes.forEach { note ->
                ToolCardBox {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(note.title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow, modifier = Modifier.weight(1f))
                        IconButton(onClick = { copyText(context, "Note", "${note.title}\n${note.body}".trim()) }) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy note", tint = ChromaTeal)
                        }
                        IconButton(onClick = {
                            val next = notes.filterNot { it.id == note.id }
                            notes = next
                            UtilityToolsEngine.saveNotes(context, next)
                        }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note", tint = CinemaCrimson)
                        }
                    }
                    if (note.body.isNotBlank()) {
                        Text(note.body, style = MaterialTheme.typography.bodyMedium, color = StudioTextPrimary)
                    }
                }
            }
        }
    }
}

// ---------- 11. Stopwatch & Timer ----------

@Composable
internal fun StopwatchToolView() {
    var running by remember { mutableStateOf(false) }
    var elapsedMs by remember { mutableLongStateOf(0L) }
    var countdownMode by remember { mutableStateOf(false) }
    var timerPresetSec by remember { mutableIntStateOf(60) }
    var remainingMs by remember { mutableLongStateOf(60_000L) }

    LaunchedEffect(running, countdownMode) {
        if (!running) return@LaunchedEffect
        var last = System.currentTimeMillis()
        while (running) {
            delay(50L)
            val now = System.currentTimeMillis()
            val dt = (now - last).coerceAtLeast(0L)
            last = now
            if (countdownMode) {
                remainingMs = (remainingMs - dt).coerceAtLeast(0L)
                if (remainingMs == 0L) running = false
            } else {
                elapsedMs += dt
            }
        }
    }

    val shownMs = if (countdownMode) remainingMs else elapsedMs
    val mins = (shownMs / 60_000L)
    val secs = (shownMs / 1000L) % 60L
    val tenths = (shownMs / 100L) % 10L
    val formatted = String.format(Locale.US, "%02d:%02d.%d", mins, secs, tenths)

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { running = false; countdownMode = false },
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Stopwatch", color = if (!countdownMode) KineYellow else StudioTextSecondary) }
            OutlinedButton(
                onClick = { running = false; countdownMode = true; remainingMs = timerPresetSec * 1000L },
                modifier = Modifier.weight(1f).height(48.dp)
            ) { Text("Timer", color = if (countdownMode) KineYellow else StudioTextSecondary) }
        }
        ToolCardBox {
            Text(
                text = formatted,
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace),
                color = if (countdownMode && remainingMs == 0L) CinemaCrimson else KineYellow,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
            if (countdownMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    listOf(30 to "30s", 60 to "1m", 180 to "3m", 300 to "5m").forEach { (sec, label) ->
                        OutlinedButton(
                            onClick = { running = false; timerPresetSec = sec; remainingMs = sec * 1000L },
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) { Text(label, color = Color.White, fontSize = 12.sp) }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { running = !running },
                    colors = ButtonDefaults.buttonColors(containerColor = if (running) Color(0xFFD97706) else ChromaTeal),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text(if (running) "Pause" else "Start", color = Color.Black, fontWeight = FontWeight.Bold) }
                OutlinedButton(
                    onClick = {
                        running = false
                        if (countdownMode) remainingMs = timerPresetSec * 1000L else elapsedMs = 0L
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Reset", color = Color.White) }
            }
        }
    }
}

// ---------- 12. Bill Splitter ----------

@Composable
internal fun BillSplitterToolView() {
    var billText by remember { mutableStateOf("1200") }
    var tipText by remember { mutableStateOf("10") }
    var peopleText by remember { mutableStateOf("4") }

    val res = remember(billText, tipText, peopleText) {
        UtilityToolsEngine.splitBill(
            bill = billText.toDoubleOrNull() ?: 0.0,
            tipPct = tipText.toDoubleOrNull() ?: 0.0,
            people = peopleText.toIntOrNull() ?: 1
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            ToolNumberField("Total Bill Amount", billText, { billText = it }, Color(0xFFF59E0B))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Tip %", tipText, { tipText = it }, ChromaTeal, Modifier.weight(1f))
                ToolNumberField("People", peopleText, { peopleText = it.filter(Char::isDigit) }, KineYellow, Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("0", "5", "10", "15", "20").forEach { tip ->
                    OutlinedButton(
                        onClick = { tipText = tip },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) { Text("$tip%", color = Color.White, fontSize = 11.sp) }
                }
            }
        }
        ToolCardBox {
            Text("Per Person", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Text(
                UtilityToolsEngine.formatMoney(res.perPerson),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = KineYellow
            )
            ResultStatRow("Tip Amount", UtilityToolsEngine.formatMoney(res.tipAmount), ChromaTeal)
            ResultStatRow("Grand Total", UtilityToolsEngine.formatMoney(res.totalAmount), Color(0xFF4ADE80))
        }
    }
}
