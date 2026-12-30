package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapHoriz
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.UnitCategory
import com.example.tools.UtilityToolsEngine
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Share
import androidx.compose.ui.platform.LocalContext
import com.example.tools.ExtendedToolsEngine
import java.util.Locale

@Composable
internal fun ToolCardBox(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StudioCard)
            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        content()
    }
}

@Composable
internal fun ToolNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    accent: Color = ChromaTeal,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = accent,
            unfocusedBorderColor = StudioBorder,
            focusedTextColor = StudioTextPrimary,
            unfocusedTextColor = StudioTextPrimary,
            focusedLabelColor = accent,
            unfocusedLabelColor = StudioTextSecondary
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
internal fun ResultStatRow(label: String, value: String, valueColor: Color = KineYellow) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = StudioTextSecondary)
        Text(
            value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = valueColor
        )
    }
}

// ---------- 1. Calculator ----------

@Composable
internal fun CalculatorToolView() {
    var expression by remember { mutableStateOf("") }
    var displayResult by remember { mutableStateOf("0") }

    val buttons = listOf(
        listOf("C", "(", ")", "⌫"),
        listOf("7", "8", "9", "÷"),
        listOf("4", "5", "6", "×"),
        listOf("1", "2", "3", "−"),
        listOf("0", ".", "%", "+"),
        listOf("=")
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ToolCardBox {
            Text(
                text = expression.ifEmpty { "0" },
                style = MaterialTheme.typography.titleLarge,
                color = StudioTextSecondary,
                textAlign = TextAlign.End,
                maxLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = displayResult,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                color = KineYellow,
                textAlign = TextAlign.End,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
        }

        buttons.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { key ->
                    val isOp = key in listOf("÷", "×", "−", "+", "%")
                    val isEq = key == "="
                    val isClear = key == "C" || key == "⌫"
                    val bgColor = when {
                        isEq -> CinemaCrimson
                        isOp -> Color(0xFF1F2937)
                        isClear -> Color(0xFF2B1A1D)
                        else -> StudioSurface
                    }
                    val txtColor = when {
                        isEq -> Color.White
                        isOp -> ChromaTeal
                        isClear -> Color(0xFFFF8A80)
                        else -> StudioTextPrimary
                    }
                    Surface(
                        color = bgColor,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, if (isEq) CinemaCrimson else StudioBorder, RoundedCornerShape(14.dp))
                            .clickable {
                                when (key) {
                                    "C" -> {
                                        expression = ""
                                        displayResult = "0"
                                    }
                                    "⌫" -> {
                                        if (expression.isNotEmpty()) {
                                            expression = expression.dropLast(1)
                                            displayResult = if (expression.isEmpty()) "0"
                                            else UtilityToolsEngine.evaluateExpression(expression)
                                                .let { if (it == "Error") displayResult else it }
                                        }
                                    }
                                    "=" -> {
                                        val res = UtilityToolsEngine.evaluateExpression(expression)
                                        displayResult = res
                                        if (res != "Error") expression = res
                                    }
                                    else -> {
                                        expression += key
                                        val live = UtilityToolsEngine.evaluateExpression(expression)
                                        if (live != "Error") displayResult = live
                                    }
                                }
                            }
                            .testTag("calc_btn_$key")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = key,
                                fontSize = if (isEq) 24.sp else 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = txtColor
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------- 2. Unit Converter ----------

@Composable
internal fun UnitConverterToolView() {
    var category by remember { mutableStateOf(UnitCategory.LENGTH) }
    var fromUnit by remember(category) { mutableStateOf(category.units.first()) }
    var toUnit by remember(category) { mutableStateOf(category.units.getOrElse(1) { category.units.first() }) }
    var inputText by remember { mutableStateOf("1") }

    val parsed = inputText.toDoubleOrNull() ?: 0.0
    val output = remember(category, parsed, fromUnit, toUnit) {
        UtilityToolsEngine.convertUnit(category, parsed, fromUnit, toUnit)
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UnitCategory.entries.forEach { cat ->
                FilterChip(
                    selected = category == cat,
                    onClick = { category = cat },
                    label = { Text(cat.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChromaTeal.copy(alpha = 0.28f),
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        ToolCardBox {
            ToolNumberField("Value ($fromUnit)", inputText, { inputText = it }, ChromaTeal)

            Text("From", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                category.units.forEach { u ->
                    FilterChip(
                        selected = fromUnit == u,
                        onClick = { fromUnit = u },
                        label = { Text(u) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = KineYellow.copy(alpha = 0.28f),
                            selectedLabelColor = KineYellow
                        )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                IconButton(
                    onClick = {
                        val tmp = fromUnit
                        fromUnit = toUnit
                        toUnit = tmp
                    }
                ) {
                    Icon(Icons.Rounded.SwapHoriz, contentDescription = "Swap units", tint = ChromaTeal)
                }
            }

            Text("To", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                category.units.forEach { u ->
                    FilterChip(
                        selected = toUnit == u,
                        onClick = { toUnit = u },
                        label = { Text(u) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChromaTeal.copy(alpha = 0.28f),
                            selectedLabelColor = ChromaTeal
                        )
                    )
                }
            }
        }

        ToolCardBox {
            Text("Converted Result", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Text(
                text = "${UtilityToolsEngine.formatNumber(output)} $toUnit",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = KineYellow
            )
        }
    }
}

// ---------- 3. Age Calculator ----------

@Composable
internal fun AgeCalculatorToolView() {
    var dayText by remember { mutableStateOf("15") }
    var monthText by remember { mutableStateOf("8") }
    var yearText by remember { mutableStateOf("2000") }

    val result = remember(dayText, monthText, yearText) {
        val d = dayText.toIntOrNull()
        val m = monthText.toIntOrNull()
        val y = yearText.toIntOrNull()
        if (d != null && m != null && y != null) UtilityToolsEngine.calculateAge(d, m, y) else null
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("Enter Date of Birth", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Day", dayText, { dayText = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                ToolNumberField("Month", monthText, { monthText = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                ToolNumberField("Year", yearText, { yearText = it.filter(Char::isDigit).take(4) }, KineYellow, Modifier.weight(1.3f))
            }
        }

        ToolCardBox {
            if (result == null) {
                Text("Enter a valid past date (e.g. 15 / 8 / 2000).", color = StudioTextSecondary)
            } else {
                Text("Your Exact Age", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
                Text(
                    "${result.years} yrs • ${result.months} mos • ${result.days} days",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = KineYellow
                )
                Spacer(Modifier.height(4.dp))
                ResultStatRow("Total Days Lived", String.format(Locale.US, "%,d days", result.totalDays), ChromaTeal)
                ResultStatRow("Next Birthday In", "${result.daysUntilNextBirthday} days", Color(0xFF4ADE80))
            }
        }
    }
}

// ---------- 4. BMI Calculator ----------

@Composable
internal fun BmiCalculatorToolView() {
    var weightText by remember { mutableStateOf("65") }
    var heightText by remember { mutableStateOf("170") }

    val result = remember(weightText, heightText) {
        val w = weightText.toDoubleOrNull()
        val h = heightText.toDoubleOrNull()
        if (w != null && h != null) UtilityToolsEngine.calculateBmi(w, h) else null
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            ToolNumberField("Weight (kg)", weightText, { weightText = it }, Color(0xFF4ADE80))
            ToolNumberField("Height (cm)", heightText, { heightText = it }, Color(0xFF4ADE80))
        }
        ToolCardBox {
            if (result == null) {
                Text("Enter valid positive height and weight.", color = StudioTextSecondary)
            } else {
                val color = when (result.category) {
                    "Underweight" -> Color(0xFF38BDF8)
                    "Normal" -> Color(0xFF4ADE80)
                    "Overweight" -> KineYellow
                    else -> CinemaCrimson
                }
                Text("Your BMI Score", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
                Text(
                    String.format(Locale.US, "%.1f", result.bmi),
                    style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = color
                )
                ResultStatRow("Category", result.category, color)
                Text(
                    "Normal range: 18.5 – 24.9",
                    style = MaterialTheme.typography.labelSmall,
                    color = StudioTextSecondary
                )
            }
        }
    }
}

// ---------- 5. Pro Indian GST & Discount Calculator ----------

@Composable
internal fun GstDiscountToolView() {
    val context = LocalContext.current
    var priceText by remember { mutableStateOf("1000") }
    var qtyText by remember { mutableStateOf("1") }
    var discountText by remember { mutableStateOf("0") }
    var gstRateText by remember { mutableStateOf("18") }
    var inclusive by remember { mutableStateOf(false) }
    var intraState by remember { mutableStateOf(true) } // true = CGST+SGST, false = IGST

    val unitPrice = priceText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val qty = qtyText.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 1.0
    val grossBeforeDisc = unitPrice * qty
    val gstRate = gstRateText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0
    val discPct = discountText.toDoubleOrNull()?.coerceIn(0.0, 100.0) ?: 0.0

    val res = remember(grossBeforeDisc, discPct, gstRate, inclusive) {
        UtilityToolsEngine.calculateGst(
            price = grossBeforeDisc,
            gstRate = gstRate,
            discountPct = discPct,
            inclusive = inclusive
        )
    }
    val halfRate = UtilityToolsEngine.formatNumber(gstRate / 2.0)
    val words = ExtendedToolsEngine.numberToIndianWords(res.finalAmount.toLong())

    fun buildSummary(): String = buildString {
        appendLine("GST Calculation (${if (inclusive) "Inclusive" else "Exclusive"})")
        appendLine("Unit Price: ₹${UtilityToolsEngine.formatMoney(unitPrice)} × ${UtilityToolsEngine.formatNumber(qty)}")
        if (discPct > 0.0) appendLine("Discount ($discPct%): - ₹${UtilityToolsEngine.formatMoney(res.discountAmount)}")
        appendLine("Taxable Value: ₹${UtilityToolsEngine.formatMoney(res.baseAmount)}")
        if (intraState) {
            appendLine("CGST ($halfRate%): ₹${UtilityToolsEngine.formatMoney(res.taxAmount / 2.0)}")
            appendLine("SGST ($halfRate%): ₹${UtilityToolsEngine.formatMoney(res.taxAmount / 2.0)}")
        } else {
            appendLine("IGST (${UtilityToolsEngine.formatNumber(gstRate)}%): ₹${UtilityToolsEngine.formatMoney(res.taxAmount)}")
        }
        appendLine("Total GST: ₹${UtilityToolsEngine.formatMoney(res.taxAmount)}")
        appendLine("Grand Total: ₹${UtilityToolsEngine.formatMoney(res.finalAmount)}")
        append("In Words: $words Rupees Only")
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            Text("GST Mode", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilterChip(
                    selected = !inclusive,
                    onClick = { inclusive = false },
                    label = { Text("+ Add GST (Excl.)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = KineYellow.copy(alpha = 0.25f), selectedLabelColor = KineYellow),
                    modifier = Modifier.weight(1f).testTag("gst_mode_exclusive")
                )
                FilterChip(
                    selected = inclusive,
                    onClick = { inclusive = true },
                    label = { Text("− Remove GST (Incl.)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChromaTeal.copy(alpha = 0.25f), selectedLabelColor = ChromaTeal),
                    modifier = Modifier.weight(1f).testTag("gst_mode_inclusive")
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Unit Price (₹)", priceText, { priceText = it }, KineYellow, Modifier.weight(1.3f))
                ToolNumberField("Qty", qtyText, { qtyText = it }, ChromaTeal, Modifier.weight(0.7f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Discount %", discountText, { discountText = it }, Color(0xFF4ADE80), Modifier.weight(1f))
                ToolNumberField("GST Rate %", gstRateText, { gstRateText = it }, KineYellow, Modifier.weight(1f))
            }
            Text("Quick GST Slabs", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("0", "3", "5", "12", "18", "28").forEach { rate ->
                    FilterChip(
                        selected = gstRateText == rate,
                        onClick = { gstRateText = rate },
                        label = { Text("$rate%") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = KineYellow.copy(alpha = 0.25f), selectedLabelColor = KineYellow)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(if (intraState) "Intra-State (CGST + SGST)" else "Inter-State (IGST)", color = StudioTextPrimary, style = MaterialTheme.typography.bodyMedium)
                Switch(
                    checked = intraState,
                    onCheckedChange = { intraState = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = ChromaTeal)
                )
            }
        }
        ToolCardBox {
            Text("GST Breakdown", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
            if (discPct > 0.0) {
                ResultStatRow("Discount Saved", "- ₹${UtilityToolsEngine.formatMoney(res.discountAmount)}", Color(0xFF4ADE80))
            }
            ResultStatRow("Taxable Amount", "₹${UtilityToolsEngine.formatMoney(res.baseAmount)}", StudioTextPrimary)
            if (intraState) {
                ResultStatRow("CGST ($halfRate%)", "₹${UtilityToolsEngine.formatMoney(res.taxAmount / 2.0)}", ChromaTeal)
                ResultStatRow("SGST ($halfRate%)", "₹${UtilityToolsEngine.formatMoney(res.taxAmount / 2.0)}", ChromaTeal)
            } else {
                ResultStatRow("IGST (${UtilityToolsEngine.formatNumber(gstRate)}%)", "₹${UtilityToolsEngine.formatMoney(res.taxAmount)}", ChromaTeal)
            }
            ResultStatRow("Total GST", "₹${UtilityToolsEngine.formatMoney(res.taxAmount)}", Color(0xFFFB923C))
            Spacer(Modifier.height(4.dp))
            Text("Final Payable Amount", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
            Text(
                text = "₹${UtilityToolsEngine.formatMoney(res.finalAmount)}",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = KineYellow
            )
            Text(
                text = "$words Rupees Only",
                style = MaterialTheme.typography.labelSmall,
                color = StudioTextSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        cm.setPrimaryClip(ClipData.newPlainText("GST Summary", buildSummary()))
                        Toast.makeText(context, "GST breakdown copied!", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f).height(48.dp).testTag("gst_copy_button")
                ) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = ChromaTeal)
                    Spacer(Modifier.width(6.dp))
                    Text("Copy", color = ChromaTeal)
                }
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, buildSummary())
                        }
                        context.startActivity(Intent.createChooser(intent, "Share GST Summary"))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("gst_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Share", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ---------- 6. Loan / EMI Calculator ----------

@Composable
internal fun EmiCalculatorToolView() {
    var principalText by remember { mutableStateOf("500000") }
    var rateText by remember { mutableStateOf("9.5") }
    var monthsText by remember { mutableStateOf("36") }

    val res = remember(principalText, rateText, monthsText) {
        UtilityToolsEngine.calculateEmi(
            principal = principalText.toDoubleOrNull() ?: 0.0,
            annualRatePct = rateText.toDoubleOrNull() ?: 0.0,
            tenureMonths = monthsText.toIntOrNull() ?: 1
        )
    }

    Column(
        modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            ToolNumberField("Loan Amount", principalText, { principalText = it }, Color(0xFF60A5FA))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ToolNumberField("Interest % / yr", rateText, { rateText = it }, Color(0xFF60A5FA), Modifier.weight(1f))
                ToolNumberField("Tenure (Months)", monthsText, { monthsText = it.filter(Char::isDigit) }, Color(0xFF60A5FA), Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(12 to "1Y", 24 to "2Y", 36 to "3Y", 60 to "5Y", 120 to "10Y").forEach { (m, label) ->
                    OutlinedButton(
                        onClick = { monthsText = m.toString() },
                        modifier = Modifier.weight(1f).height(48.dp)
                    ) {
                        Text(label, maxLines = 1, fontSize = 11.sp, color = Color.White)
                    }
                }
            }
        }
        ToolCardBox {
            Text("Monthly EMI", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
            Text(
                UtilityToolsEngine.formatMoney(res.monthlyEmi),
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = KineYellow
            )
            ResultStatRow("Total Interest", UtilityToolsEngine.formatMoney(res.totalInterest), CinemaCrimson)
            ResultStatRow("Total Payment", UtilityToolsEngine.formatMoney(res.totalPayable), ChromaTeal)
        }
    }
}
