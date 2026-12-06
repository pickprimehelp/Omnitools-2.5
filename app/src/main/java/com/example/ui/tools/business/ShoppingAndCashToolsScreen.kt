package com.example.ui.tools.business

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.util.ImageExportUtils
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingAndCashToolsScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0=Gold Jewellery, 1=Split Bill, 2=Fuel & Mileage, 3=Electricity Bill, 4=Cash Counter
    BackHandler { onBack() }
    val context = LocalContext.current
    val inr = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 2 } }

    // Gold states
    var goldRate10g by remember { mutableStateOf("78500") }
    var goldGrams by remember { mutableStateOf("10") }
    var purityFactor by remember { mutableStateOf(0.916) } // 22K
    var makingPercent by remember { mutableStateOf("12") }

    // Split bill states
    val members = remember {
        mutableStateListOf("Rahul" to 1200.0, "Priya" to 600.0, "Amit" to 0.0)
    }
    var newMemberName by remember { mutableStateOf("") }
    var newMemberPaid by remember { mutableStateOf("") }

    // Fuel states
    var distanceKm by remember { mutableStateOf("350") }
    var mileageKmL by remember { mutableStateOf("18") }
    var fuelPrice by remember { mutableStateOf("104.5") }

    // Electricity states
    var unitsKwh by remember { mutableStateOf("320") }
    var perUnitRate by remember { mutableStateOf("7.2") }
    var fixedCharge by remember { mutableStateOf("120") }

    // Cash Counter states
    val notes = listOf(500, 200, 100, 50, 20, 10, 5, 2, 1)
    val noteCounts = remember { mutableStateMapOf<Int, String>() }

    val title = when (mode) {
        0 -> "Gold Jewellery Calculator"
        1 -> "Trip & Group Bill Splitter"
        2 -> "Fuel Cost & Mileage Pro"
        3 -> "Electricity Bill Estimator"
        else -> "Cash Denomination Counter"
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
                    val r10 = goldRate10g.toDoubleOrNull() ?: 0.0
                    val g = goldGrams.toDoubleOrNull() ?: 0.0
                    val mk = makingPercent.toDoubleOrNull() ?: 0.0
                    val metalVal = (r10 / 10.0) * purityFactor * g
                    val makingVal = metalVal * (mk / 100.0)
                    val gstVal = (metalVal + makingVal) * 0.03
                    val grand = metalVal + makingVal + gstVal

                    item {
                        Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = GoldAccent.copy(alpha = 0.16f)), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Final Jewellery Bill (incl. 3% GST)", fontSize = 12.5.sp)
                                Text(inr.format(grand), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Gold Value: ${inr.format(metalVal)} • Making: ${inr.format(makingVal)} • GST: ${inr.format(gstVal)}", fontSize = 12.sp)
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(1.0 to "24K (99.9%)", 0.916 to "22K (916)", 0.750 to "18K (750)").forEach { (pf, lbl) ->
                                FilterChip(selected = purityFactor == pf, onClick = { purityFactor = pf }, label = { Text(lbl, fontSize = 11.5.sp) })
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = goldRate10g, onValueChange = { goldRate10g = it }, label = { Text("24K Gold Rate per 10g (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = goldGrams, onValueChange = { goldGrams = it }, label = { Text("Jewellery Weight (grams)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = makingPercent, onValueChange = { makingPercent = it }, label = { Text("Making Charges (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                1 -> {
                    val totalSpent = members.sumOf { it.second }
                    val perHead = if (members.isNotEmpty()) totalSpent / members.size else 0.0

                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Total Group Expense: ${inr.format(totalSpent)}", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("Per Person Share: ${inr.format(perHead)}", fontSize = 14.sp, color = EmeraldSuccess, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    item {
                        members.forEachIndexed { idx, (name, paid) ->
                            Surface(color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
                                Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("$name paid ${inr.format(paid)}", Modifier.weight(1f), fontWeight = FontWeight.Medium)
                                    IconButton(onClick = { members.removeAt(idx) }) { Icon(Icons.Default.Delete, contentDescription = "Remove") }
                                }
                            }
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            OutlinedTextField(value = newMemberName, onValueChange = { newMemberName = it }, label = { Text("Name") }, modifier = Modifier.weight(1f))
                            OutlinedTextField(value = newMemberPaid, onValueChange = { newMemberPaid = it }, label = { Text("Paid ₹") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                            Button(onClick = {
                                if (newMemberName.isNotBlank()) {
                                    members.add(newMemberName.trim() to (newMemberPaid.toDoubleOrNull() ?: 0.0))
                                    newMemberName = ""
                                    newMemberPaid = ""
                                }
                            }, modifier = Modifier.height(52.dp)) { Icon(Icons.Default.Add, contentDescription = "Add") }
                        }
                    }
                    item {
                        val settlements = remember(members.toList()) { computeSettlements(members) }
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Who Owes Whom", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                if (settlements.isEmpty()) Text("Everyone is settled up!")
                                settlements.forEach { Text("• $it", fontSize = 13.5.sp) }
                                Spacer(Modifier.height(4.dp))
                                OutlinedButton(onClick = {
                                    val txt = "Group Expense: ${inr.format(totalSpent)}\nPer Person: ${inr.format(perHead)}\n" + settlements.joinToString("\n")
                                    ImageExportUtils.shareText(context, txt, "Split Bill Summary")
                                }, modifier = Modifier.fillMaxWidth()) {
                                    Icon(Icons.Default.Share, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share Settlement")
                                }
                            }
                        }
                    }
                }
                2 -> {
                    val dist = distanceKm.toDoubleOrNull() ?: 0.0
                    val mil = (mileageKmL.toDoubleOrNull() ?: 1.0).coerceAtLeast(0.1)
                    val price = fuelPrice.toDoubleOrNull() ?: 0.0
                    val fuelNeeded = dist / mil
                    val cost = fuelNeeded * price
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Total Trip Fuel Cost: ${inr.format(cost)}", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Fuel Required: ${String.format("%.2f", fuelNeeded)} Liters • Cost/km: ${inr.format(price / mil)}", fontSize = 13.sp)
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = distanceKm, onValueChange = { distanceKm = it }, label = { Text("Trip Distance (km)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = mileageKmL, onValueChange = { mileageKmL = it }, label = { Text("Vehicle Mileage (km/L)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = fuelPrice, onValueChange = { fuelPrice = it }, label = { Text("Fuel Price per Liter (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                3 -> {
                    val units = unitsKwh.toDoubleOrNull() ?: 0.0
                    val rate = perUnitRate.toDoubleOrNull() ?: 0.0
                    val fixed = fixedCharge.toDoubleOrNull() ?: 0.0
                    val energyCost = units * rate
                    val duty = energyCost * 0.05
                    val totalBill = energyCost + fixed + duty
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Estimated Monthly Bill", fontSize = 12.5.sp)
                                Text(inr.format(totalBill), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                                Text("Energy: ${inr.format(energyCost)} • Fixed: ${inr.format(fixed)} • Duty (5%): ${inr.format(duty)}", fontSize = 12.sp)
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = unitsKwh, onValueChange = { unitsKwh = it }, label = { Text("Monthly Units Consumed (kWh)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = perUnitRate, onValueChange = { perUnitRate = it }, label = { Text("Average Unit Tariff (₹/kWh)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = fixedCharge, onValueChange = { fixedCharge = it }, label = { Text("Fixed Meter / Load Charge (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
                else -> {
                    val grandTotal = notes.sumOf { denom ->
                        denom.toLong() * (noteCounts[denom]?.toLongOrNull() ?: 0L)
                    }
                    val totalNotes = notes.sumOf { denom -> noteCounts[denom]?.toLongOrNull() ?: 0L }
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Total Cash Count ($totalNotes notes/coins)", fontSize = 12.5.sp)
                                Text("₹ $grandTotal", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                            }
                        }
                    }
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            notes.forEach { denom ->
                                val qty = noteCounts[denom] ?: ""
                                val sub = denom.toLong() * (qty.toLongOrNull() ?: 0L)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("₹$denom ×", fontWeight = FontWeight.Bold, modifier = Modifier.width(64.dp))
                                    OutlinedTextField(
                                        value = qty,
                                        onValueChange = { noteCounts[denom] = it.filter { c -> c.isDigit() } },
                                        placeholder = { Text("0") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text("= ₹$sub", fontWeight = FontWeight.SemiBold, modifier = Modifier.width(96.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun computeSettlements(members: List<Pair<String, Double>>): List<String> {
    if (members.size < 2) return emptyList()
    val avg = members.sumOf { it.second } / members.size
    val debtors = mutableListOf<Pair<String, Double>>()
    val creditors = mutableListOf<Pair<String, Double>>()
    members.forEach { (name, paid) ->
        val diff = paid - avg
        if (diff < -0.5) debtors.add(name to abs(diff))
        else if (diff > 0.5) creditors.add(name to diff)
    }
    val res = mutableListOf<String>()
    var i = 0
    var j = 0
    while (i < debtors.size && j < creditors.size) {
        val (dName, dAmt) = debtors[i]
        val (cName, cAmt) = creditors[j]
        val settle = minOf(dAmt, cAmt)
        res.add("$dName pays $cName ₹${String.format("%.0f", settle)}")
        if (dAmt - settle < 0.5) i++ else debtors[i] = dName to (dAmt - settle)
        if (cAmt - settle < 0.5) j++ else creditors[j] = cName to (cAmt - settle)
    }
    return res
}
