package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tools.ExtendedToolsEngine
import com.example.tools.UtilityToolsEngine
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.abs
import kotlin.math.pow

@Composable
internal fun FinanceToolView(toolId: String) {
    var a by remember(toolId) { mutableStateOf(if (toolId == "sip_calc" || toolId == "rd_calc") "5000" else "100000") }
    var b by remember(toolId) { mutableStateOf(if (toolId == "ppf_calc") "7.1" else "12") }
    var c by remember(toolId) { mutableStateOf(if (toolId == "ppf_calc") "15" else "5") }

    val va = a.toDoubleOrNull() ?: 0.0
    val vb = b.toDoubleOrNull() ?: 0.0
    val vc = c.toDoubleOrNull() ?: 1.0

    val (labelA, labelB, labelC, showC) = when (toolId) {
        "sip_calc" -> listOf("Monthly SIP (₹)", "Expected Return % / yr", "Duration (Years)", "true")
        "fd_calc" -> listOf("Deposit Amount (₹)", "Interest Rate % / yr", "Tenure (Years)", "true")
        "rd_calc" -> listOf("Monthly Deposit (₹)", "Interest Rate % / yr", "Months", "true")
        "simple_interest" -> listOf("Principal (₹)", "Rate % / yr", "Time (Years)", "true")
        "compound_interest" -> listOf("Principal (₹)", "Rate % / yr", "Years", "true")
        "ppf_calc" -> listOf("Yearly Deposit (₹)", "PPF Rate %", "Years (max 15)", "true")
        "income_tax" -> listOf("Annual Income (₹)", "", "", "false")
        "profit_loss" -> listOf("Cost Price", "Selling Price", "", "false")
        "margin_markup" -> listOf("Cost Price", "Selling Price", "", "false")
        "percentage_calc" -> listOf("Percentage (%)", "Of Total Value", "", "false")
        "percent_change" -> listOf("Old Value", "New Value", "", "false")
        "sale_discount" -> listOf("Original Price", "Discount %", "", "false")
        "roi_calc" -> listOf("Investment Cost", "Final Return Value", "", "false")
        "break_even" -> listOf("Fixed Costs", "Selling Price / Unit", "Variable Cost / Unit", "true")
        else -> listOf("Distance (km)", "Mileage (km/L)", "Fuel Price / L", "true")
    }

    androidx.compose.foundation.layout.Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ToolCardBox {
            ToolNumberField(labelA, a, { a = it }, KineYellow)
            if (labelB.isNotEmpty()) ToolNumberField(labelB, b, { b = it }, ChromaTeal)
            if (showC == "true") ToolNumberField(labelC, c, { c = it }, Color(0xFF60A5FA))
        }
        ToolCardBox {
            when (toolId) {
                "sip_calc" -> {
                    val (inv, gain, tot) = ExtendedToolsEngine.sipMaturity(va, vb, vc.toInt())
                    ResultStatRow("Invested", UtilityToolsEngine.formatMoney(inv), StudioTextPrimary)
                    ResultStatRow("Est. Returns", UtilityToolsEngine.formatMoney(gain), Color(0xFF4ADE80))
                    ResultStatRow("Total Value", UtilityToolsEngine.formatMoney(tot), KineYellow)
                }
                "fd_calc" -> {
                    val (inv, gain, tot) = ExtendedToolsEngine.fdMaturity(va, vb, vc)
                    ResultStatRow("Principal", UtilityToolsEngine.formatMoney(inv), StudioTextPrimary)
                    ResultStatRow("Interest Earned", UtilityToolsEngine.formatMoney(gain), Color(0xFF4ADE80))
                    ResultStatRow("Maturity Value", UtilityToolsEngine.formatMoney(tot), KineYellow)
                }
                "rd_calc" -> {
                    val (inv, gain, tot) = ExtendedToolsEngine.rdMaturity(va, vb, vc.toInt())
                    ResultStatRow("Total Deposited", UtilityToolsEngine.formatMoney(inv), StudioTextPrimary)
                    ResultStatRow("Interest Earned", UtilityToolsEngine.formatMoney(gain), Color(0xFF4ADE80))
                    ResultStatRow("Maturity Value", UtilityToolsEngine.formatMoney(tot), KineYellow)
                }
                "simple_interest" -> {
                    val si = va * vb * vc / 100.0
                    ResultStatRow("Simple Interest", UtilityToolsEngine.formatMoney(si), ChromaTeal)
                    ResultStatRow("Total Amount", UtilityToolsEngine.formatMoney(va + si), KineYellow)
                }
                "compound_interest" -> {
                    val (ci, tot) = ExtendedToolsEngine.compoundInterest(va, vb, vc, 1)
                    ResultStatRow("Compound Interest", UtilityToolsEngine.formatMoney(ci), Color(0xFF4ADE80))
                    ResultStatRow("Total Amount", UtilityToolsEngine.formatMoney(tot), KineYellow)
                }
                "ppf_calc" -> {
                    val yrs = vc.toInt().coerceIn(1, 50)
                    val r = vb / 100.0
                    var tot = 0.0
                    repeat(yrs) { tot = (tot + va) * (1 + r) }
                    val inv = va * yrs
                    ResultStatRow("Invested", UtilityToolsEngine.formatMoney(inv), StudioTextPrimary)
                    ResultStatRow("Tax-Free Interest", UtilityToolsEngine.formatMoney((tot - inv).coerceAtLeast(0.0)), Color(0xFF4ADE80))
                    ResultStatRow("Maturity Value", UtilityToolsEngine.formatMoney(tot), KineYellow)
                }
                "income_tax" -> {
                    val tax = ExtendedToolsEngine.estimateIndianTaxNewRegime(va)
                    ResultStatRow("Est. Tax (New Regime + 4% Cess)", UtilityToolsEngine.formatMoney(tax), KineYellow)
                    ResultStatRow("Take-Home Annual", UtilityToolsEngine.formatMoney((va - tax).coerceAtLeast(0.0)), Color(0xFF4ADE80))
                }
                "profit_loss" -> {
                    val diff = vb - va
                    val pct = if (va > 0) (diff / va) * 100.0 else 0.0
                    ResultStatRow(if (diff >= 0) "Profit" else "Loss", UtilityToolsEngine.formatMoney(abs(diff)), if (diff >= 0) Color(0xFF4ADE80) else CinemaCrimson)
                    ResultStatRow("Percentage", String.format(Locale.US, "%.2f%%", pct), KineYellow)
                }
                "margin_markup" -> {
                    val profit = vb - va
                    val margin = if (vb > 0) profit / vb * 100.0 else 0.0
                    val markup = if (va > 0) profit / va * 100.0 else 0.0
                    ResultStatRow("Profit Margin", String.format(Locale.US, "%.2f%%", margin), KineYellow)
                    ResultStatRow("Markup %", String.format(Locale.US, "%.2f%%", markup), ChromaTeal)
                }
                "percentage_calc" -> {
                    val res = va * vb / 100.0
                    ResultStatRow("${UtilityToolsEngine.formatNumber(va)}% of ${UtilityToolsEngine.formatNumber(vb)}", UtilityToolsEngine.formatNumber(res), KineYellow)
                }
                "percent_change" -> {
                    val pct = if (va != 0.0) (vb - va) / va * 100.0 else 0.0
                    ResultStatRow("Change", String.format(Locale.US, "%+.2f%%", pct), if (pct >= 0) Color(0xFF4ADE80) else CinemaCrimson)
                }
                "sale_discount" -> {
                    val save = va * vb.coerceIn(0.0, 100.0) / 100.0
                    ResultStatRow("You Save", UtilityToolsEngine.formatMoney(save), Color(0xFF4ADE80))
                    ResultStatRow("Final Price", UtilityToolsEngine.formatMoney(va - save), KineYellow)
                }
                "roi_calc" -> {
                    val net = vb - va
                    val roi = if (va > 0) net / va * 100.0 else 0.0
                    ResultStatRow("Net Profit", UtilityToolsEngine.formatMoney(net), if (net >= 0) Color(0xFF4ADE80) else CinemaCrimson)
                    ResultStatRow("ROI %", String.format(Locale.US, "%.2f%%", roi), KineYellow)
                }
                "break_even" -> {
                    val contrib = (vb - vc).coerceAtLeast(0.0001)
                    val units = if (vb > vc) va / contrib else 0.0
                    ResultStatRow("Break-Even Units", if (vb > vc) UtilityToolsEngine.formatNumber(units) else "Invalid (SP ≤ VC)", KineYellow)
                }
                else -> { // fuel_cost
                    val liters = if (vb > 0) va / vb else 0.0
                    ResultStatRow("Fuel Required", String.format(Locale.US, "%.2f L", liters), ChromaTeal)
                    ResultStatRow("Total Trip Cost", UtilityToolsEngine.formatMoney(liters * vc), KineYellow)
                }
            }
        }
    }
}

@Composable
internal fun EverydayAndDateToolView(toolId: String) {
    val fmt = remember { SimpleDateFormat("EEE, dd MMM yyyy", Locale.US) }
    var v1 by remember(toolId) { mutableStateOf("45") }
    var v2 by remember(toolId) { mutableStateOf("100") }
    var d1 by remember { mutableStateOf("1") }; var m1 by remember { mutableStateOf("1") }; var y1 by remember { mutableStateOf("2026") }
    var d2 by remember { mutableStateOf("31") }; var m2 by remember { mutableStateOf("12") }; var y2 by remember { mutableStateOf("2026") }
    var listText by remember { mutableStateOf("10, 20, 30, 40, 20") }
    var sciOut by remember { mutableStateOf("0") }

    androidx.compose.foundation.layout.Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (toolId) {
            "sci_calc" -> {
                ToolCardBox {
                    ToolNumberField("Input Value (degrees for trig)", v1, { v1 = it }, KineYellow)
                    Text(sciOut, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold), color = ChromaTeal)
                    val ops = listOf("sin", "cos", "tan", "sqrt", "log", "ln", "x²", "x³", "1/x", "n!")
                    ops.chunked(5).forEach { row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { op ->
                                OutlinedButton(
                                    onClick = {
                                        val x = v1.toDoubleOrNull() ?: 0.0
                                        val r = ExtendedToolsEngine.applySciOp(op, x)
                                        sciOut = if (r.isFinite()) UtilityToolsEngine.formatNumber(r) else "Invalid"
                                    },
                                    modifier = Modifier.weight(1f).height(48.dp)
                                ) { Text(op, color = Color.White, fontSize = 11.sp, maxLines = 1) }
                            }
                        }
                    }
                }
            }
            "date_diff" -> {
                ToolCardBox {
                    Text("Start Date (D / M / Y)", color = StudioTextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToolNumberField("D", d1, { d1 = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                        ToolNumberField("M", m1, { m1 = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                        ToolNumberField("Y", y1, { y1 = it.filter(Char::isDigit).take(4) }, KineYellow, Modifier.weight(1.3f))
                    }
                    Text("End Date (D / M / Y)", color = StudioTextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToolNumberField("D", d2, { d2 = it.filter(Char::isDigit).take(2) }, ChromaTeal, Modifier.weight(1f))
                        ToolNumberField("M", m2, { m2 = it.filter(Char::isDigit).take(2) }, ChromaTeal, Modifier.weight(1f))
                        ToolNumberField("Y", y2, { y2 = it.filter(Char::isDigit).take(4) }, ChromaTeal, Modifier.weight(1.3f))
                    }
                }
                val c1 = ExtendedToolsEngine.calendarOf(d1.toIntOrNull() ?: 1, m1.toIntOrNull() ?: 1, y1.toIntOrNull() ?: 2026)
                val c2 = ExtendedToolsEngine.calendarOf(d2.toIntOrNull() ?: 1, m2.toIntOrNull() ?: 1, y2.toIntOrNull() ?: 2026)
                ToolCardBox {
                    if (c1 != null && c2 != null) {
                        val days = abs((c2.timeInMillis - c1.timeInMillis) / 86_400_000L)
                        ResultStatRow("Total Days", "$days days", KineYellow)
                        ResultStatRow("Weeks", String.format(Locale.US, "%.1f weeks", days / 7.0), ChromaTeal)
                        ResultStatRow("Hours", "${days * 24} hrs", Color(0xFF4ADE80))
                    } else Text("Enter valid dates", color = StudioTextSecondary)
                }
            }
            "add_days" -> {
                ToolCardBox {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToolNumberField("D", d1, { d1 = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                        ToolNumberField("M", m1, { m1 = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                        ToolNumberField("Y", y1, { y1 = it.filter(Char::isDigit).take(4) }, KineYellow, Modifier.weight(1.3f))
                    }
                    ToolNumberField("Days to Add (use - to subtract)", v1, { v1 = it }, ChromaTeal)
                    val base = ExtendedToolsEngine.calendarOf(d1.toIntOrNull() ?: 1, m1.toIntOrNull() ?: 1, y1.toIntOrNull() ?: 2026)
                    if (base != null) {
                        base.add(Calendar.DAY_OF_YEAR, v1.toIntOrNull() ?: 0)
                        ResultStatRow("Result Date", fmt.format(base.time), KineYellow)
                    }
                }
            }
            "event_countdown", "day_of_week" -> {
                ToolCardBox {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ToolNumberField("Day", d2, { d2 = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                        ToolNumberField("Month", m2, { m2 = it.filter(Char::isDigit).take(2) }, KineYellow, Modifier.weight(1f))
                        ToolNumberField("Year", y2, { y2 = it.filter(Char::isDigit).take(4) }, KineYellow, Modifier.weight(1.3f))
                    }
                    val target = ExtendedToolsEngine.calendarOf(d2.toIntOrNull() ?: 1, m2.toIntOrNull() ?: 1, y2.toIntOrNull() ?: 2027)
                    if (target != null) {
                        val today = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }
                        val diff = (target.timeInMillis - today.timeInMillis) / 86_400_000L
                        ResultStatRow("Weekday", SimpleDateFormat("EEEE", Locale.US).format(target.time), ChromaTeal)
                        ResultStatRow("From Today", if (diff >= 0) "$diff days left" else "${-diff} days ago", KineYellow)
                    }
                }
            }
            "leap_year" -> {
                ToolCardBox {
                    ToolNumberField("Year", y1, { y1 = it.filter(Char::isDigit).take(4) }, KineYellow)
                    val yr = y1.toIntOrNull() ?: 2026
                    val isLeap = ExtendedToolsEngine.isLeapYear(yr)
                    var next = yr + 1
                    while (!ExtendedToolsEngine.isLeapYear(next)) next++
                    ResultStatRow("Leap Year?", if (isLeap) "YES (366 days)" else "NO (365 days)", if (isLeap) Color(0xFF4ADE80) else CinemaCrimson)
                    ResultStatRow("Next Leap Year", "$next", KineYellow)
                }
            }
            "avg_stats" -> {
                ToolCardBox {
                    DocTextField("Numbers (comma or space separated)", listText, { listText = it }, minLines = 2)
                    val nums = listText.split(Regex("[,\\s]+")).mapNotNull { it.toDoubleOrNull() }.sorted()
                    if (nums.isNotEmpty()) {
                        val sum = nums.sum()
                        val mean = sum / nums.size
                        val med = if (nums.size % 2 == 1) nums[nums.size / 2] else (nums[nums.size / 2 - 1] + nums[nums.size / 2]) / 2.0
                        val mode = nums.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key ?: nums.first()
                        ResultStatRow("Count", "${nums.size}", StudioTextPrimary)
                        ResultStatRow("Sum", UtilityToolsEngine.formatNumber(sum), ChromaTeal)
                        ResultStatRow("Average (Mean)", UtilityToolsEngine.formatNumber(mean), KineYellow)
                        ResultStatRow("Median", UtilityToolsEngine.formatNumber(med), Color(0xFF4ADE80))
                        ResultStatRow("Mode", UtilityToolsEngine.formatNumber(mode), StudioTextPrimary)
                    }
                }
            }
            "cgpa_percent" -> {
                ToolCardBox {
                    ToolNumberField("CGPA (out of 10)", v1, { v1 = it }, KineYellow)
                    val cg = v1.toDoubleOrNull() ?: 0.0
                    ResultStatRow("Percentage (×9.5)", String.format(Locale.US, "%.2f%%", (cg * 9.5).coerceIn(0.0, 100.0)), KineYellow)
                    ResultStatRow("Percentage (×10)", String.format(Locale.US, "%.2f%%", (cg * 10.0).coerceIn(0.0, 100.0)), ChromaTeal)
                }
            }
            "gpa_calc", "marks_grade" -> {
                ToolCardBox {
                    ToolNumberField("Marks Obtained", v1, { v1 = it }, KineYellow)
                    ToolNumberField("Total Marks", v2, { v2 = it }, ChromaTeal)
                    val pct = if ((v2.toDoubleOrNull() ?: 0.0) > 0) (v1.toDoubleOrNull() ?: 0.0) / (v2.toDoubleOrNull() ?: 1.0) * 100.0 else 0.0
                    val grade = when {
                        pct >= 90 -> "A+ (Outstanding)"
                        pct >= 80 -> "A (Excellent)"
                        pct >= 70 -> "B+ (Very Good)"
                        pct >= 60 -> "B (Good)"
                        pct >= 50 -> "C (Average)"
                        pct >= 35 -> "D (Pass)"
                        else -> "F (Fail)"
                    }
                    ResultStatRow("Percentage", String.format(Locale.US, "%.2f%%", pct), KineYellow)
                    ResultStatRow("Grade", grade, ChromaTeal)
                }
            }
            "ratio_solver" -> {
                ToolCardBox {
                    ToolNumberField("First Number (A)", v1, { v1 = it }, KineYellow)
                    ToolNumberField("Second Number (B)", v2, { v2 = it }, ChromaTeal)
                    val aL = (v1.toDoubleOrNull() ?: 0.0).toLong().coerceAtLeast(1L)
                    val bL = (v2.toDoubleOrNull() ?: 0.0).toLong().coerceAtLeast(1L)
                    val g = ExtendedToolsEngine.gcd(aL, bL)
                    ResultStatRow("Simplified Ratio", "${aL / g} : ${bL / g}", KineYellow)
                }
            }
            "rule_72" -> {
                ToolCardBox {
                    ToolNumberField("Annual Interest / Return %", v1, { v1 = it }, KineYellow)
                    val r = (v1.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.1)
                    ResultStatRow("Years to Double Money", String.format(Locale.US, "%.1f years", 72.0 / r), KineYellow)
                }
            }
            "electricity_bill" -> {
                ToolCardBox {
                    ToolNumberField("Appliance Watts (W)", v1, { v1 = it }, KineYellow)
                    ToolNumberField("Hours / Day", v2, { v2 = it }, ChromaTeal)
                    val w = v1.toDoubleOrNull() ?: 0.0
                    val h = v2.toDoubleOrNull() ?: 0.0
                    val kwhMonth = (w * h * 30.0) / 1000.0
                    ResultStatRow("Monthly Units (kWh)", String.format(Locale.US, "%.2f units", kwhMonth), ChromaTeal)
                    ResultStatRow("Est. Bill (@ ₹7/unit)", UtilityToolsEngine.formatMoney(kwhMonth * 7.0), KineYellow)
                }
            }
            else -> { // time_duration
                ToolCardBox {
                    ToolNumberField("Start Hour (0–23)", d1, { d1 = it.filter(Char::isDigit).take(2) }, KineYellow)
                    ToolNumberField("Start Min (0–59)", m1, { m1 = it.filter(Char::isDigit).take(2) }, KineYellow)
                    ToolNumberField("End Hour (0–23)", d2, { d2 = it.filter(Char::isDigit).take(2) }, ChromaTeal)
                    ToolNumberField("End Min (0–59)", m2, { m2 = it.filter(Char::isDigit).take(2) }, ChromaTeal)
                    val s = (d1.toIntOrNull() ?: 0) * 60 + (m1.toIntOrNull() ?: 0)
                    var e = (d2.toIntOrNull() ?: 0) * 60 + (m2.toIntOrNull() ?: 0)
                    if (e < s) e += 1440
                    val diff = e - s
                    ResultStatRow("Duration", "${diff / 60}h ${diff % 60}m", KineYellow)
                    ResultStatRow("Total Minutes", "$diff min", ChromaTeal)
                }
            }
        }
    }
}

@Composable
internal fun HealthToolView(toolId: String) {
    var weight by remember { mutableStateOf("68") }
    var height by remember { mutableStateOf("172") }
    var age by remember { mutableStateOf("25") }
    var isMale by remember { mutableStateOf(true) }
    var distKm by remember { mutableStateOf("5") }
    var timeMin by remember { mutableStateOf("28") }

    val w = weight.toDoubleOrNull() ?: 0.0
    val h = height.toDoubleOrNull() ?: 0.0
    val a = age.toIntOrNull() ?: 25
    val bmr = if (isMale) 10 * w + 6.25 * h - 5 * a + 5 else 10 * w + 6.25 * h - 5 * a - 161

    androidx.compose.foundation.layout.Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (toolId == "sleep_cycle") {
            ToolCardBox {
                Text("Best Wake-Up Times (if sleeping now)", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = KineYellow)
                val fmt = SimpleDateFormat("hh:mm a", Locale.US)
                listOf(4, 5, 6).forEach { cycles ->
                    val cal = Calendar.getInstance().apply { add(Calendar.MINUTE, 15 + cycles * 90) }
                    ResultStatRow("$cycles Cycles (${cycles * 1.5} hrs)", fmt.format(cal.time), if (cycles >= 5) Color(0xFF4ADE80) else ChromaTeal)
                }
            }
            return@Column
        }
        if (toolId == "pace_calc") {
            ToolCardBox {
                ToolNumberField("Distance (km)", distKm, { distKm = it }, KineYellow)
                ToolNumberField("Time (minutes)", timeMin, { timeMin = it }, ChromaTeal)
                val d = (distKm.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.01)
                val t = (timeMin.toDoubleOrNull() ?: 0.0).coerceAtLeast(0.01)
                val pace = t / d
                val pMin = pace.toInt()
                val pSec = ((pace - pMin) * 60).toInt()
                ResultStatRow("Pace", String.format(Locale.US, "%d:%02d min/km", pMin, pSec), KineYellow)
                ResultStatRow("Speed", String.format(Locale.US, "%.2f km/h", d / (t / 60.0)), ChromaTeal)
            }
            return@Column
        }
        ToolCardBox {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Male") })
                FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Female") })
            }
            ToolNumberField("Weight (kg)", weight, { weight = it }, Color(0xFF4ADE80))
            ToolNumberField("Height (cm)", height, { height = it }, ChromaTeal)
            ToolNumberField("Age (years)", age, { age = it.filter(Char::isDigit) }, KineYellow)
        }
        ToolCardBox {
            when (toolId) {
                "bmr_calc" -> ResultStatRow("BMR (Resting Burn)", "${bmr.toInt()} kcal/day", KineYellow)
                "tdee_calc" -> {
                    ResultStatRow("Sedentary", "${(bmr * 1.2).toInt()} kcal", StudioTextPrimary)
                    ResultStatRow("Moderate Exercise", "${(bmr * 1.55).toInt()} kcal", KineYellow)
                    ResultStatRow("Weight Loss Goal", "${(bmr * 1.55 - 450).toInt()} kcal", Color(0xFF4ADE80))
                }
                "ideal_weight" -> {
                    val inchesOver5ft = ((h / 2.54) - 60.0).coerceAtLeast(0.0)
                    val base = if (isMale) 50.0 + 2.3 * inchesOver5ft else 45.5 + 2.3 * inchesOver5ft
                    ResultStatRow("Ideal Weight (Devine)", String.format(Locale.US, "%.1f kg", base), KineYellow)
                    ResultStatRow("Healthy Range", String.format(Locale.US, "%.1f – %.1f kg", base - 4, base + 4), Color(0xFF4ADE80))
                }
                "water_intake" -> ResultStatRow("Daily Water Target", String.format(Locale.US, "%.2f Liters", w * 0.033), ChromaTeal)
                "body_fat" -> {
                    val hM = (h / 100.0).coerceAtLeast(0.5)
                    val bmi = w / (hM * hM)
                    val bf = (1.20 * bmi + 0.23 * a - (if (isMale) 16.2 else 5.4)).coerceIn(3.0, 60.0)
                    ResultStatRow("Est. Body Fat %", String.format(Locale.US, "%.1f%%", bf), KineYellow)
                }
                "heart_rate" -> {
                    val maxHr = (220 - a).coerceAtLeast(100)
                    ResultStatRow("Max Heart Rate", "$maxHr BPM", CinemaCrimson)
                    ResultStatRow("Fat Burn Zone (60-70%)", "${(maxHr * 0.6).toInt()}–${(maxHr * 0.7).toInt()} BPM", Color(0xFF4ADE80))
                    ResultStatRow("Cardio Zone (70-85%)", "${(maxHr * 0.7).toInt()}–${(maxHr * 0.85).toInt()} BPM", KineYellow)
                }
                else -> { // protein_calc
                    ResultStatRow("Maintenance (0.8g/kg)", String.format(Locale.US, "%.0f g/day", w * 0.8), StudioTextPrimary)
                    ResultStatRow("Active / Fit (1.4g/kg)", String.format(Locale.US, "%.0f g/day", w * 1.4), ChromaTeal)
                    ResultStatRow("Muscle Gain (1.8g/kg)", String.format(Locale.US, "%.0f g/day", w * 1.8), KineYellow)
                }
            }
        }
    }
}
