package com.example.ui.tools.daily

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess
import com.example.util.ImageExportUtils
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.log10
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.math.tan

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAndCalcToolsScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0=Scientific Calculator, 1=CGPA Calculator, 2=75% Attendance Tracker, 3=Roman & Words
    BackHandler { onBack() }
    val context = LocalContext.current

    // Scientific Calc
    var expr by remember { mutableStateOf("") }
    var calcResult by remember { mutableStateOf("0") }

    // CGPA
    val subjects = remember { mutableStateListOf(Triple("Mathematics", 4.0, 9.0), Triple("Computer Science", 4.0, 8.5), Triple("Physics", 3.0, 8.0)) }
    var subName by remember { mutableStateOf("") }
    var subCredits by remember { mutableStateOf("4") }
    var subGrade by remember { mutableStateOf("9") }

    // Attendance
    var totalClasses by remember { mutableStateOf("60") }
    var attendedClasses by remember { mutableStateOf("42") }
    var targetPct by remember { mutableStateOf("75") }

    // Number to Roman & Words
    var numInput by remember { mutableStateOf("2026") }

    val title = when (mode) {
        0 -> "Scientific Calculator"
        1 -> "CGPA / SGPA Calculator"
        2 -> "75% Attendance Tracker"
        else -> "Roman & Number to Words"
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
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.End) {
                                Text(expr.ifEmpty { "0" }, fontSize = 18.sp, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                                Spacer(Modifier.height(6.dp))
                                Text(calcResult, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.End, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                    val rows = listOf(
                        listOf("sin(", "cos(", "tan(", "√("),
                        listOf("log(", "ln(", "^", "π"),
                        listOf("(", ")", "⌫", "C"),
                        listOf("7", "8", "9", "/"),
                        listOf("4", "5", "6", "*"),
                        listOf("1", "2", "3", "-"),
                        listOf("0", ".", "=", "+")
                    )
                    items(rows.size) { rIdx ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                            rows[rIdx].forEach { token ->
                                val isEq = token == "="
                                val btnModifier = Modifier.weight(1f).height(50.dp)
                                if (isEq) {
                                    Button(onClick = { calcResult = evalExpression(expr) }, modifier = btnModifier) {
                                        Text(token, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    }
                                } else {
                                    FilledTonalButton(
                                        onClick = {
                                            when (token) {
                                                "C" -> { expr = ""; calcResult = "0" }
                                                "⌫" -> if (expr.isNotEmpty()) expr = expr.dropLast(1)
                                                else -> expr += token
                                            }
                                        },
                                        modifier = btnModifier
                                    ) {
                                        Text(token, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val totalCreds = subjects.sumOf { it.second }
                    val weighted = subjects.sumOf { it.second * it.third }
                    val cgpa = if (totalCreds > 0) weighted / totalCreds else 0.0
                    val approxPct = (cgpa * 9.5).coerceAtMost(100.0)
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp)) {
                                Text("Calculated SGPA / CGPA", fontSize = 12.5.sp)
                                Text(String.format("%.2f / 10", cgpa), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                                Text("Equivalent Percentage (~×9.5): ${String.format("%.1f%%", approxPct)} • Total Credits: ${totalCreds.toInt()}", fontSize = 12.5.sp)
                            }
                        }
                    }
                    item {
                        subjects.forEachIndexed { idx, (name, cred, gr) ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("$name • $cred Cr • Grade $gr", Modifier.weight(1f), fontWeight = FontWeight.Medium)
                                    IconButton(onClick = { subjects.removeAt(idx) }) { Icon(Icons.Default.Delete, contentDescription = "Remove") }
                                }
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = subName, onValueChange = { subName = it }, label = { Text("Subject Name") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(value = subCredits, onValueChange = { subCredits = it }, label = { Text("Credits") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                                OutlinedTextField(value = subGrade, onValueChange = { subGrade = it }, label = { Text("Grade Pt (0-10)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            }
                            Button(onClick = {
                                val c = subCredits.toDoubleOrNull() ?: 0.0
                                val g = subGrade.toDoubleOrNull() ?: 0.0
                                if (c > 0) {
                                    subjects.add(Triple(subName.ifBlank { "Subject ${subjects.size + 1}" }, c, g))
                                    subName = ""
                                }
                            }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Text(" Add Subject")
                            }
                        }
                    }
                }
                2 -> {
                    val tot = totalClasses.toIntOrNull()?.coerceAtLeast(1) ?: 1
                    val att = attendedClasses.toIntOrNull()?.coerceIn(0, tot) ?: 0
                    val tgt = (targetPct.toDoubleOrNull() ?: 75.0).coerceIn(1.0, 99.0) / 100.0
                    val currentPct = (att.toDouble() / tot) * 100.0
                    val advice = if (att.toDouble() / tot >= tgt) {
                        val bunkable = floor(att / tgt - tot).toInt().coerceAtLeast(0)
                        "Safe! You can skip up to $bunkable upcoming classes and still stay above ${(tgt * 100).toInt()}%."
                    } else {
                        val needed = ceil((tgt * tot - att) / (1.0 - tgt)).toInt().coerceAtLeast(1)
                        "Shortage! Attend the next $needed classes consecutively to reach ${(tgt * 100).toInt()}%."
                    }
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Current Attendance: ${String.format("%.1f%%", currentPct)}", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = if (currentPct >= tgt * 100) EmeraldSuccess else MaterialTheme.colorScheme.error)
                                Text(advice, fontSize = 14.sp)
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = totalClasses, onValueChange = { totalClasses = it.filter { c -> c.isDigit() } }, label = { Text("Total Classes Held") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = attendedClasses, onValueChange = { attendedClasses = it.filter { c -> c.isDigit() } }, label = { Text("Classes Attended") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = targetPct, onValueChange = { targetPct = it.filter { c -> c.isDigit() } }, label = { Text("Required Attendance % (e.g. 75)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                else -> {
                    val n = numInput.toLongOrNull()?.coerceIn(0L, 999_999_999L) ?: 0L
                    val roman = if (n in 1..3999) toRoman(n.toInt()) else "Roman supports 1 – 3999"
                    val indianWords = numberToIndianWords(n)
                    item {
                        OutlinedTextField(value = numInput, onValueChange = { numInput = it.filter { c -> c.isDigit() } }, label = { Text("Enter Number") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Roman Numeral", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(roman, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Indian Currency / Number Words", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(indianWords, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                                OutlinedButton(onClick = { ImageExportUtils.copyToClipboard(context, "$roman\n$indianWords") }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null)
                                    Text(" Copy Both")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun evalExpression(raw: String): String {
    if (raw.isBlank()) return "0"
    return runCatching {
        val clean = raw.replace("π", Math.PI.toString()).replace(" ", "")
        var pos = -1
        var ch = 0
        fun nextChar() { ch = if (++pos < clean.length) clean[pos].code else -1 }
        fun eat(charToEat: Int): Boolean {
            if (ch == charToEat) { nextChar(); return true }
            return false
        }
        lateinit var parseExpr: () -> Double
        lateinit var parseTerm: () -> Double
        lateinit var parseFactor: () -> Double

        parseFactor = {
            if (eat('+'.code)) parseFactor()
            else if (eat('-'.code)) -parseFactor()
            else {
                var x: Double
                val startPos = pos
                if (eat('('.code)) {
                    x = parseExpr()
                    eat(')'.code)
                } else if ((ch in '0'.code..'9'.code) || ch == '.'.code) {
                    while ((ch in '0'.code..'9'.code) || ch == '.'.code) nextChar()
                    x = clean.substring(startPos, pos).toDouble()
                } else if ((ch in 'a'.code..'z'.code) || ch == '√'.code) {
                    while ((ch in 'a'.code..'z'.code) || ch == '√'.code) nextChar()
                    val func = clean.substring(startPos, pos)
                    x = parseFactor()
                    x = when (func) {
                        "√", "sqrt" -> sqrt(x)
                        "sin" -> sin(Math.toRadians(x))
                        "cos" -> cos(Math.toRadians(x))
                        "tan" -> tan(Math.toRadians(x))
                        "log" -> log10(x)
                        "ln" -> ln(x)
                        else -> throw IllegalArgumentException("Unknown func $func")
                    }
                } else {
                    throw IllegalArgumentException("Unexpected char")
                }
                if (eat('^'.code)) x = x.pow(parseFactor())
                x
            }
        }
        parseTerm = {
            var x = parseFactor()
            while (true) {
                when {
                    eat('*'.code) -> x *= parseFactor()
                    eat('/'.code) -> x /= parseFactor()
                    else -> break
                }
            }
            x
        }
        parseExpr = {
            var x = parseTerm()
            while (true) {
                when {
                    eat('+'.code) -> x += parseTerm()
                    eat('-'.code) -> x -= parseTerm()
                    else -> break
                }
            }
            x
        }
        nextChar()
        val v = parseExpr()
        if (v.isNaN() || v.isInfinite()) "Error"
        else if (v == v.toLong().toDouble()) v.toLong().toString()
        else String.format("%.6f", v).trimEnd('0').trimEnd('.')
    }.getOrElse { "Syntax Error" }
}

private fun toRoman(num: Int): String {
    val vals = intArrayOf(1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1)
    val syms = arrayOf("M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I")
    var n = num
    val sb = StringBuilder()
    for (i in vals.indices) {
        while (n >= vals[i]) { n -= vals[i]; sb.append(syms[i]) }
    }
    return sb.toString()
}

private fun numberToIndianWords(n: Long): String {
    if (n == 0L) return "Zero"
    val ones = arrayOf("", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen")
    val tens = arrayOf("", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety")
    fun two(x: Int): String = if (x < 20) ones[x] else tens[x / 10] + if (x % 10 != 0) " ${ones[x % 10]}" else ""
    fun three(x: Int): String = if (x >= 100) "${ones[x / 100]} Hundred" + if (x % 100 != 0) " ${two(x % 100)}" else "" else two(x)
    val crore = (n / 10_000_000).toInt()
    val lakh = ((n / 100_000) % 100).toInt()
    val thou = ((n / 1_000) % 100).toInt()
    val rest = (n % 1_000).toInt()
    return buildString {
        if (crore > 0) append("${three(crore)} Crore ")
        if (lakh > 0) append("${two(lakh)} Lakh ")
        if (thou > 0) append("${two(thou)} Thousand ")
        if (rest > 0) append(three(rest))
    }.trim()
}
