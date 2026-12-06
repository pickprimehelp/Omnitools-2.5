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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoPrimary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.log10

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthAndPlannerToolsScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0=Water Intake, 1=Calorie/BMR/Macros, 2=Body Fat %, 3=Due Date Calc,
    //       4=World Meeting Planner, 5=Aspect Ratio & PPI, 6=Goal Date Countdown
    BackHandler { onBack() }

    // Health shared
    var weightKg by remember { mutableStateOf("68") }
    var heightCm by remember { mutableStateOf("172") }
    var ageYrs by remember { mutableStateOf("26") }
    var isMale by remember { mutableStateOf(true) }
    var activityMins by remember { mutableFloatStateOf(45f) }
    var activityFactor by remember { mutableStateOf(1.55) }
    var waistCm by remember { mutableStateOf("82") }
    var neckCm by remember { mutableStateOf("37") }
    var hipCm by remember { mutableStateOf("95") }

    // Due date & Goal countdown
    var daysOffset by remember { mutableFloatStateOf(60f) }
    var lmpDaysAgo by remember { mutableFloatStateOf(84f) }
    var goalName by remember { mutableStateOf("Final Exam / Big Launch") }

    // World meeting
    var istHour by remember { mutableIntStateOf(18) }

    // Aspect ratio
    var pxWidth by remember { mutableStateOf("1920") }
    var pxHeight by remember { mutableStateOf("1080") }
    var screenInch by remember { mutableStateOf("6.7") }

    val dateFmt = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }
    val istFmt = remember { SimpleDateFormat("hh:mm a • EEE, dd MMM", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("Asia/Kolkata") } }

    val title = when (mode) {
        0 -> "Daily Water Intake"
        1 -> "Calorie, BMR & Macro Pro"
        2 -> "Body Fat % & Lean Mass"
        3 -> "Pregnancy Due Date Tracker"
        4 -> "Global Meeting Time Planner"
        5 -> "Aspect Ratio & PPI Checker"
        else -> "Goal & Exam Countdown"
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
                    val w = weightKg.toDoubleOrNull() ?: 65.0
                    val liters = (w * 0.033) + (activityMins / 30.0) * 0.35
                    val glasses = (liters / 0.25).toInt()
                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp)) {
                                Text("Recommended Daily Water", fontSize = 13.sp)
                                Text(String.format("%.2f Liters / day", liters), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = IndigoPrimary)
                                Text("Approx. $glasses glasses (250ml each)", fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    item {
                        OutlinedTextField(value = weightKg, onValueChange = { weightKg = it }, label = { Text("Body Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Column {
                            Text("Daily Exercise / Workout: ${activityMins.toInt()} mins", fontWeight = FontWeight.SemiBold)
                            Slider(value = activityMins, onValueChange = { activityMins = it }, valueRange = 0f..150f)
                        }
                    }
                }
                1 -> {
                    val w = weightKg.toDoubleOrNull() ?: 68.0
                    val h = heightCm.toDoubleOrNull() ?: 172.0
                    val a = ageYrs.toDoubleOrNull() ?: 26.0
                    val bmr = (10 * w) + (6.25 * h) - (5 * a) + (if (isMale) 5 else -161)
                    val tdee = bmr * activityFactor
                    val fatLoss = (tdee - 450).coerceAtLeast(1200.0)
                    val proteinG = (w * 1.8).toInt()
                    val fatG = ((tdee * 0.25) / 9.0).toInt()
                    val carbsG = ((tdee - (proteinG * 4) - (fatG * 9)) / 4.0).toInt().coerceAtLeast(50)

                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Maintenance Calories: ${tdee.toInt()} kcal/day", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                                Text("BMR (Resting): ${bmr.toInt()} kcal • Fat Loss Target: ${fatLoss.toInt()} kcal", fontSize = 13.sp)
                                Text("Macros: Protein ${proteinG}g • Carbs ${carbsG}g • Fats ${fatG}g", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Male") })
                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Female") })
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = weightKg, onValueChange = { weightKg = it }, label = { Text("Weight kg") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = heightCm, onValueChange = { heightCm = it }, label = { Text("Height cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = ageYrs, onValueChange = { ageYrs = it }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1.2 to "Sedentary", 1.55 to "Moderate", 1.725 to "Active").forEach { (f, lbl) ->
                                FilterChip(selected = activityFactor == f, onClick = { activityFactor = f }, label = { Text(lbl, fontSize = 11.5.sp) })
                            }
                        }
                    }
                }
                2 -> {
                    val h = (heightCm.toDoubleOrNull() ?: 172.0).coerceAtLeast(100.0)
                    val w = (weightKg.toDoubleOrNull() ?: 68.0).coerceAtLeast(30.0)
                    val waist = (waistCm.toDoubleOrNull() ?: 82.0).coerceAtLeast(40.0)
                    val neck = (neckCm.toDoubleOrNull() ?: 37.0).coerceAtLeast(20.0)
                    val hip = (hipCm.toDoubleOrNull() ?: 95.0).coerceAtLeast(50.0)
                    val bf = if (isMale) {
                        val diff = (waist - neck).coerceAtLeast(5.0)
                        495.0 / (1.0324 - 0.19077 * log10(diff) + 0.15456 * log10(h)) - 450.0
                    } else {
                        val sum = (waist + hip - neck).coerceAtLeast(10.0)
                        495.0 / (1.29579 - 0.35004 * log10(sum) + 0.22100 * log10(h)) - 450.0
                    }.coerceIn(3.0, 60.0)
                    val leanMass = w * (1.0 - bf / 100.0)
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Estimated Body Fat: ${String.format("%.1f%%", bf)}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = IndigoPrimary)
                                Text("Lean Muscle Mass: ${String.format("%.1f kg", leanMass)} • Fat Mass: ${String.format("%.1f kg", w - leanMass)}", fontSize = 13.5.sp)
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = isMale, onClick = { isMale = true }, label = { Text("Male") })
                            FilterChip(selected = !isMale, onClick = { isMale = false }, label = { Text("Female") })
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = weightKg, onValueChange = { weightKg = it }, label = { Text("Weight kg") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = heightCm, onValueChange = { heightCm = it }, label = { Text("Height cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = waistCm, onValueChange = { waistCm = it }, label = { Text("Waist cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = neckCm, onValueChange = { neckCm = it }, label = { Text("Neck cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            if (!isMale) OutlinedTextField(value = hipCm, onValueChange = { hipCm = it }, label = { Text("Hip cm") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                    }
                }
                3 -> {
                    val lmpCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -lmpDaysAgo.toInt()) }
                    val dueCal = (lmpCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 280) }
                    val weeks = (lmpDaysAgo / 7f).toInt()
                    val trimester = when {
                        weeks < 13 -> "1st Trimester"
                        weeks < 27 -> "2nd Trimester"
                        else -> "3rd Trimester"
                    }
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Estimated Due Date", fontSize = 13.sp)
                                Text(dateFmt.format(dueCal.time), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                                Text("LMP: ${dateFmt.format(lmpCal.time)} • Progress: Week $weeks ($trimester)", fontSize = 13.5.sp)
                            }
                        }
                    }
                    item {
                        Column {
                            Text("Days since Last Period (LMP): ${lmpDaysAgo.toInt()} days", fontWeight = FontWeight.SemiBold)
                            Slider(value = lmpDaysAgo, onValueChange = { lmpDaysAgo = it }, valueRange = 7f..275f)
                        }
                    }
                }
                4 -> {
                    val istCal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
                        set(Calendar.HOUR_OF_DAY, istHour)
                        set(Calendar.MINUTE, 0)
                    }
                    val zones = listOf(
                        "India (IST)" to "Asia/Kolkata",
                        "New York (EST/EDT)" to "America/New_York",
                        "San Francisco (PST)" to "America/Los_Angeles",
                        "London (GMT/BST)" to "Europe/London",
                        "Dubai (GST)" to "Asia/Dubai",
                        "Singapore (SGT)" to "Asia/Singapore",
                        "Tokyo (JST)" to "Asia/Tokyo"
                    )
                    item {
                        Text("Selected India Time: ${istFmt.format(istCal.time)}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Slider(value = istHour.toFloat(), onValueChange = { istHour = it.toInt() }, valueRange = 0f..23f)
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            zones.forEach { (label, zoneId) ->
                                val zFmt = SimpleDateFormat("hh:mm a • EEE, dd MMM", Locale.getDefault()).apply {
                                    timeZone = TimeZone.getTimeZone(zoneId)
                                }
                                Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                                    Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(label, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                        Text(zFmt.format(istCal.time), fontSize = 13.sp, color = IndigoPrimary, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
                5 -> {
                    val w = (pxWidth.toIntOrNull() ?: 1920).coerceAtLeast(1)
                    val h = (pxHeight.toIntOrNull() ?: 1080).coerceAtLeast(1)
                    val g = gcd(w, h)
                    val diag = (screenInch.toDoubleOrNull() ?: 6.7).coerceAtLeast(0.5)
                    val ppi = kotlin.math.sqrt((w * w + h * h).toDouble()) / diag
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Aspect Ratio: ${w / g} : ${h / g}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = IndigoPrimary)
                                Text("Pixel Density: ${ppi.toInt()} PPI • Total Pixels: ${String.format("%.2f MP", (w * h) / 1_000_000.0)}", fontSize = 13.sp)
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = pxWidth, onValueChange = { pxWidth = it.filter { c -> c.isDigit() } }, label = { Text("Width px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = pxHeight, onValueChange = { pxHeight = it.filter { c -> c.isDigit() } }, label = { Text("Height px") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = screenInch, onValueChange = { screenInch = it }, label = { Text("Diagonal \"") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        }
                    }
                }
                else -> {
                    val targetCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, daysOffset.toInt()) }
                    val weeksLeft = daysOffset.toInt() / 7
                    val hrsLeft = daysOffset.toInt() * 24
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(goalName.ifBlank { "Target Milestone" }, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("${daysOffset.toInt()} Days Left", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                                Text("Target Date: ${dateFmt.format(targetCal.time)} • $weeksLeft Weeks • $hrsLeft Hours", fontSize = 13.sp)
                            }
                        }
                    }
                    item {
                        OutlinedTextField(value = goalName, onValueChange = { goalName = it }, label = { Text("Goal / Event / Exam Name") }, modifier = Modifier.fillMaxWidth())
                        Slider(value = daysOffset, onValueChange = { daysOffset = it }, valueRange = 1f..365f)
                    }
                }
            }
        }
    }
}

private fun gcd(a: Int, b: Int): Int = if (b == 0) a else gcd(b, a % b)
