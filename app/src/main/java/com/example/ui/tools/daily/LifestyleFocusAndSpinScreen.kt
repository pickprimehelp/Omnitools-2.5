package com.example.ui.tools.daily

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.IndigoPrimary
import com.example.ui.theme.RoseAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LifestyleFocusAndSpinScreen(mode: Int, onBack: () -> Unit) {
    // mode: 0=Pomodoro Timer, 1=Spin Wheel & Coin/Dice, 2=Tally/Tasbeeh Counter, 3=Random Picker
    BackHandler { onBack() }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Pomodoro state
    var phaseMinutes by remember { mutableIntStateOf(25) }
    var remainingSec by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    var completedSessions by remember { mutableIntStateOf(0) }

    LaunchedEffect(running, phaseMinutes) {
        while (running && remainingSec > 0) {
            delay(1000L)
            remainingSec--
            if (remainingSec == 0) {
                running = false
                completedSessions++
                runCatching {
                    ToneGenerator(AudioManager.STREAM_NOTIFICATION, 80).startTone(ToneGenerator.TONE_PROP_BEEP2, 500)
                }
            }
        }
    }

    // Spin Wheel state
    var optionsText by remember { mutableStateOf("Pizza\nBiryani\nBurgers\nPasta\nDosa\nMomos") }
    val wheelRotation = remember { Animatable(0f) }
    var spinWinner by remember { mutableStateOf("Tap Spin to decide!") }
    var diceCoinResult by remember { mutableStateOf("Dice / Coin Ready") }

    // Tally state
    var tallyCount by remember { mutableIntStateOf(0) }
    var tallyTarget by remember { mutableIntStateOf(108) }

    // Random generator state
    var minStr by remember { mutableStateOf("1") }
    var maxStr by remember { mutableStateOf("100") }
    var countStr by remember { mutableStateOf("5") }
    var uniqueOnly by remember { mutableStateOf(true) }
    var randomOutput by remember { mutableStateOf("Tap Generate") }

    val title = when (mode) {
        0 -> "Pomodoro Focus Timer"
        1 -> "Spin Wheel, Dice & Coin"
        2 -> "Tally & Tasbeeh Counter"
        else -> "Random Number & Winner Picker"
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
                            listOf(25 to "Focus 25m", 5 to "Break 5m", 15 to "Long 15m", 50 to "Deep 50m").forEach { (m, lbl) ->
                                FilterChip(selected = phaseMinutes == m, onClick = {
                                    running = false
                                    phaseMinutes = m
                                    remainingSec = m * 60
                                }, label = { Text(lbl, fontSize = 11.5.sp) })
                            }
                        }
                    }
                    item {
                        val mins = remainingSec / 60
                        val secs = remainingSec % 60
                        Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(String.format("%02d:%02d", mins, secs), fontSize = 54.sp, fontWeight = FontWeight.ExtraBold, color = IndigoPrimary)
                                LinearProgressIndicator(
                                    progress = { 1f - (remainingSec.toFloat() / (phaseMinutes * 60f).coerceAtLeast(1f)) },
                                    modifier = Modifier.fillMaxWidth().height(8.dp)
                                )
                                Text("Sessions Completed Today: $completedSessions", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(onClick = { running = !running }, modifier = Modifier.weight(1f).height(48.dp)) {
                                        Icon(if (running) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text(if (running) "Pause" else "Start", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(onClick = {
                                        running = false
                                        remainingSec = phaseMinutes * 60
                                    }, modifier = Modifier.height(48.dp)) {
                                        Icon(Icons.Default.RestartAlt, contentDescription = "Reset")
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val items = optionsText.lines().map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("Yes", "No") }
                    val sliceColors = listOf(IndigoPrimary, RoseAccent, GoldAccent, EmeraldSuccess, Color(0xFF0284C7), Color(0xFF9333EA))
                    item {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Box(contentAlignment = Alignment.TopCenter) {
                                Canvas(modifier = Modifier.size(220.dp).padding(top = 12.dp)) {
                                    val sweep = 360f / items.size
                                    items.forEachIndexed { idx, _ ->
                                        drawArc(
                                            color = sliceColors[idx % sliceColors.size],
                                            startAngle = wheelRotation.value + idx * sweep - 90f,
                                            sweepAngle = sweep,
                                            useCenter = true
                                        )
                                    }
                                    drawCircle(Color.White, radius = 20f)
                                }
                                Text("▼", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onSurface)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(spinWinner, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = EmeraldSuccess)
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                scope.launch {
                                    val extra = 1080f + Random.nextFloat() * 720f
                                    val target = wheelRotation.value + extra
                                    wheelRotation.animateTo(target, animationSpec = tween(2200, easing = FastOutSlowInEasing))
                                    val norm = (360f - (target % 360f)) % 360f
                                    val idx = ((norm / (360f / items.size)).toInt()) % items.size
                                    spinWinner = "Winner: ${items[idx]}!"
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.Casino, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("SPIN THE WHEEL", fontWeight = FontWeight.Bold)
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(onClick = { diceCoinResult = "Coin: ${if (Random.nextBoolean()) "HEADS" else "TAILS"}" }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text("Toss Coin")
                            }
                            OutlinedButton(onClick = { diceCoinResult = "Dice Rolled: ${Random.nextInt(1, 7)}" }, modifier = Modifier.weight(1f).height(48.dp)) {
                                Text("Roll Dice")
                            }
                        }
                        Text(diceCoinResult, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.padding(top = 6.dp))
                    }
                    item {
                        OutlinedTextField(value = optionsText, onValueChange = { optionsText = it }, label = { Text("Wheel Choices (one per line)") }, minLines = 4, modifier = Modifier.fillMaxWidth())
                    }
                }
                2 -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(33, 100, 108, 1000).forEach { goal ->
                                FilterChip(selected = tallyTarget == goal, onClick = { tallyTarget = goal }, label = { Text("Goal $goal") })
                            }
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                                Text("$tallyCount / $tallyTarget", fontSize = 46.sp, fontWeight = FontWeight.ExtraBold, color = IndigoPrimary)
                                LinearProgressIndicator(progress = { (tallyCount.toFloat() / tallyTarget.coerceAtLeast(1)).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(10.dp))
                                Button(
                                    onClick = {
                                        tallyCount++
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.size(130.dp)
                                ) {
                                    Text("+1", fontSize = 32.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    OutlinedButton(onClick = { if (tallyCount > 0) tallyCount-- }, modifier = Modifier.weight(1f).height(48.dp)) { Text("-1 Undo") }
                                    OutlinedButton(onClick = { tallyCount = 0 }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Reset") }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = minStr, onValueChange = { minStr = it.filter { c -> c.isDigit() } }, label = { Text("Min") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = maxStr, onValueChange = { maxStr = it.filter { c -> c.isDigit() } }, label = { Text("Max") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                            OutlinedTextField(value = countStr, onValueChange = { countStr = it.filter { c -> c.isDigit() } }, label = { Text("Count") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Unique Numbers Only (No Duplicates)", fontSize = 13.sp)
                            Switch(checked = uniqueOnly, onCheckedChange = { uniqueOnly = it })
                        }
                    }
                    item {
                        Button(
                            onClick = {
                                val lo = minStr.toIntOrNull() ?: 1
                                val hi = (maxStr.toIntOrNull() ?: 100).coerceAtLeast(lo)
                                val cnt = (countStr.toIntOrNull() ?: 1).coerceIn(1, 50)
                                randomOutput = if (uniqueOnly) {
                                    (lo..hi).shuffled().take(cnt).joinToString(", ")
                                } else {
                                    (1..cnt).map { Random.nextInt(lo, hi + 1) }.joinToString(", ")
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Generate Random Numbers", fontWeight = FontWeight.Bold)
                        }
                    }
                    item {
                        Card(shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(randomOutput, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(18.dp))
                        }
                    }
                }
            }
        }
    }
}
