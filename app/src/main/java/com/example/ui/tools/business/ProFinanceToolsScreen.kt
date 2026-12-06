package com.example.ui.tools.business

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.IndigoPrimary
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProFinanceToolsScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0=SIP, 1=FD/RD, 2=Compound Interest, 3=PPF, 4=ROI & CAGR
    BackHandler { onBack() }
    val inrFormat = remember { NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 } }

    var amountStr by remember(mode) {
        mutableStateOf(
            when (mode) {
                0 -> "5000"
                1 -> "100000"
                3 -> "150000"
                else -> "100000"
            }
        )
    }
    var finalAmountStr by remember { mutableStateOf("245000") }
    var ratePercent by remember(mode) { mutableFloatStateOf(if (mode == 0) 12f else if (mode == 3) 7.1f else 7.5f) }
    var years by remember(mode) { mutableFloatStateOf(if (mode == 3) 15f else 10f) }
    var stepUpPercent by remember { mutableFloatStateOf(0f) }
    var isRdMode by remember { mutableStateOf(false) }
    var compoundFreq by remember { mutableIntStateOf(4) } // 1, 2, 4, 12

    val amount = amountStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val finalAmount = finalAmountStr.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val resultSummary = remember(mode, amount, finalAmount, ratePercent, years, stepUpPercent, isRdMode, compoundFreq) {
        val yrs = years.toInt().coerceAtLeast(1)
        when (mode) {
            0 -> {
                val monthlyRate = ratePercent / 12.0 / 100.0
                var totalInvested = 0.0
                var corpus = 0.0
                var monthlySip = amount
                for (y in 1..yrs) {
                    for (m in 1..12) {
                        totalInvested += monthlySip
                        corpus = (corpus + monthlySip) * (1.0 + monthlyRate)
                    }
                    monthlySip *= (1.0 + stepUpPercent / 100.0)
                }
                Triple("Estimated SIP Corpus", totalInvested, corpus)
            }
            1 -> {
                if (!isRdMode) {
                    val maturity = amount * (1.0 + (ratePercent / 100.0) / 4.0).pow(4.0 * yrs)
                    Triple("Fixed Deposit Maturity", amount, maturity)
                } else {
                    val n = yrs * 4
                    val r = ratePercent / 100.0
                    var invested = 0.0
                    var total = 0.0
                    val months = yrs * 12
                    for (m in 1..months) {
                        invested += amount
                        val remYears = (months - m + 1) / 12.0
                        total += amount * (1.0 + r / 4.0).pow(4.0 * remYears)
                    }
                    Triple("Recurring Deposit Maturity ($n Qtrs)", invested, total)
                }
            }
            2 -> {
                val maturity = amount * (1.0 + (ratePercent / 100.0) / compoundFreq).pow(compoundFreq.toDouble() * yrs)
                Triple("Compound Maturity", amount, maturity)
            }
            3 -> {
                val r = ratePercent / 100.0
                var totalInvested = 0.0
                var balance = 0.0
                for (y in 1..yrs) {
                    totalInvested += amount
                    balance = (balance + amount) * (1.0 + r)
                }
                Triple("Tax-Free PPF Maturity", totalInvested, balance)
            }
            else -> {
                val cagr = if (amount > 0 && finalAmount > 0) ((finalAmount / amount).pow(1.0 / yrs) - 1.0) * 100.0 else 0.0
                Triple(String.format("CAGR: %.2f%% p.a.", cagr), amount, finalAmount)
            }
        }
    }

    val invested = resultSummary.second
    val totalValue = resultSummary.third
    val gain = totalValue - invested
    val investedRatio = if (totalValue > 0) (invested / totalValue).toFloat().coerceIn(0.05f, 0.95f) else 0.5f

    val title = when (mode) {
        0 -> "SIP & Mutual Fund Calculator"
        1 -> "FD & RD Calculator"
        2 -> "Compound Interest Pro"
        3 -> "PPF Retirement Calculator"
        else -> "ROI & CAGR Calculator"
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
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(resultSummary.first, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(inrFormat.format(totalValue), fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = IndigoPrimary)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("Invested", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(inrFormat.format(invested), fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            }
                            Column {
                                Text(if (gain >= 0) "Wealth Gained" else "Net Loss", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(inrFormat.format(gain), fontWeight = FontWeight.Bold, fontSize = 15.sp, color = EmeraldSuccess)
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(8.dp))) {
                            Box(Modifier.weight(investedRatio).fillMaxHeight().background(IndigoPrimary))
                            Box(Modifier.weight(1f - investedRatio).fillMaxHeight().background(EmeraldSuccess))
                        }
                    }
                }
            }

            if (mode == 1) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = !isRdMode, onClick = { isRdMode = false }, label = { Text("Fixed Deposit (FD)") })
                        FilterChip(selected = isRdMode, onClick = { isRdMode = true }, label = { Text("Recurring Deposit (RD)") })
                    }
                }
            }

            if (mode == 2) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(12 to "Monthly", 4 to "Quarterly", 2 to "Half-Yearly", 1 to "Yearly").forEach { (freq, lbl) ->
                            FilterChip(selected = compoundFreq == freq, onClick = { compoundFreq = freq }, label = { Text(lbl, fontSize = 11.5.sp) })
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = amountStr,
                    onValueChange = { amountStr = it.filter { c -> c.isDigit() || c == '.' } },
                    label = {
                        Text(
                            when {
                                mode == 0 -> "Monthly SIP Amount (₹)"
                                mode == 1 && isRdMode -> "Monthly RD Deposit (₹)"
                                mode == 3 -> "Yearly PPF Deposit (₹)"
                                mode == 4 -> "Initial Investment (₹)"
                                else -> "Principal Deposit (₹)"
                            }
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (mode == 4) {
                item {
                    OutlinedTextField(
                        value = finalAmountStr,
                        onValueChange = { finalAmountStr = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Final Value (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                item {
                    Column {
                        Text("Expected Return / Interest Rate: ${String.format("%.1f", ratePercent)}% p.a.", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Slider(value = ratePercent, onValueChange = { ratePercent = it }, valueRange = 2f..30f)
                    }
                }
            }

            item {
                Column {
                    Text("Time Period: ${years.toInt()} Years", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    Slider(
                        value = years,
                        onValueChange = { years = it },
                        valueRange = if (mode == 3) 15f..35f else 1f..40f
                    )
                }
            }

            if (mode == 0) {
                item {
                    Column {
                        Text("Annual Step-Up SIP: ${stepUpPercent.toInt()}% / year", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Slider(value = stepUpPercent, onValueChange = { stepUpPercent = it }, valueRange = 0f..25f)
                    }
                }
            }
        }
    }
}
