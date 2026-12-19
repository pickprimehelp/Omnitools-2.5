package com.example.ui.tools.games

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.RoseAccent
import com.example.util.UsageTracker
import kotlinx.coroutines.delay
import kotlin.random.Random

private data class MathQ(val expr: String, val answer: Int, val options: List<Int>)

private fun makeMathQuestion(level: Int): MathQ {
    val max = 12 + level * 6
    val op = Random.nextInt(if (level > 1) 3 else 2)
    val a = Random.nextInt(2, max)
    val b = Random.nextInt(2, max)
    val (expr, ans) = when (op) {
        0 -> "$a + $b = ?" to (a + b)
        1 -> {
            val hi = maxOf(a, b)
            val lo = minOf(a, b)
            "$hi − $lo = ?" to (hi - lo)
        }
        else -> {
            val x = Random.nextInt(2, 14)
            val y = Random.nextInt(2, 12)
            "$x × $y = ?" to (x * y)
        }
    }
    val opts = mutableSetOf(ans)
    while (opts.size < 4) {
        opts.add((ans + Random.nextInt(-10, 11)).coerceAtLeast(0))
    }
    return MathQ(expr, ans, opts.shuffled())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MathBlitzGameScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var playing by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(45) }
    var score by remember { mutableIntStateOf(0) }
    var streak by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(UsageTracker.getHighScore(context, "math_blitz")) }
    var q by remember { mutableStateOf(makeMathQuestion(1)) }
    var feedback by remember { mutableStateOf("") }

    LaunchedEffect(playing) {
        if (playing) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            playing = false
            if (UsageTracker.saveHighScoreIfBetter(context, "math_blitz", score)) {
                best = score
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Speed Math Brain Blitz", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoreBadge("TIME", "${timeLeft}s", RoseAccent, Modifier.weight(1f))
                ScoreBadge("SCORE", "$score", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                ScoreBadge("BEST", "$best", GoldAccent, Modifier.weight(1f))
            }
            if (!playing) {
                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (timeLeft == 0) "Time's Up! Score: $score" else "45-Second Mental Math Blitz", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                        Text("Solve fast to build x2, x3 & x5 streak multipliers!", fontSize = 13.5.sp, textAlign = TextAlign.Center)
                        Button(onClick = {
                            score = 0; streak = 0; timeLeft = 45; feedback = ""; q = makeMathQuestion(1); playing = true
                        }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Text(if (timeLeft == 0) "Play Again" else "Start Blitz", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Card(shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        val mult = when { streak >= 8 -> 5; streak >= 5 -> 3; streak >= 3 -> 2; else -> 1 }
                        Text("STREAK $streak • ${mult}× MULTIPLIER", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(10.dp))
                        Text(q.expr, fontSize = 36.sp, fontWeight = FontWeight.ExtraBold)
                        if (feedback.isNotEmpty()) {
                            Spacer(Modifier.height(6.dp))
                            Text(feedback, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = if (feedback.startsWith("+")) EmeraldSuccess else RoseAccent)
                        }
                    }
                }
                q.options.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEach { opt ->
                            Button(
                                onClick = {
                                    if (opt == q.answer) {
                                        streak++
                                        val mult = when { streak >= 8 -> 5; streak >= 5 -> 3; streak >= 3 -> 2; else -> 1 }
                                        val pts = 10 * mult
                                        score += pts
                                        feedback = "+$pts Correct!"
                                    } else {
                                        streak = 0
                                        feedback = "Wrong! Ans was ${q.answer}"
                                    }
                                    q = makeMathQuestion(1 + score / 100)
                                },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(64.dp)
                            ) {
                                Text("$opt", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val StroopColors = listOf(
    "RED" to Color(0xFFEF4444),
    "BLUE" to Color(0xFF3B82F6),
    "GREEN" to Color(0xFF10B981),
    "YELLOW" to Color(0xFFF59E0B)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StroopFocusGameScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var playing by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(30) }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(UsageTracker.getHighScore(context, "stroop_focus")) }
    var wordIdx by remember { mutableIntStateOf(0) }
    var inkIdx by remember { mutableIntStateOf(1) }

    fun nextRound() {
        wordIdx = Random.nextInt(StroopColors.size)
        inkIdx = Random.nextInt(StroopColors.size)
    }

    LaunchedEffect(playing) {
        if (playing) {
            while (timeLeft > 0) {
                delay(1000)
                timeLeft--
            }
            playing = false
            if (UsageTracker.saveHighScoreIfBetter(context, "stroop_focus", score)) best = score
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Color Focus Reflex Game", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoreBadge("TIME", "${timeLeft}s", RoseAccent, Modifier.weight(1f))
                ScoreBadge("SCORE", "$score", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                ScoreBadge("BEST", "$best", GoldAccent, Modifier.weight(1f))
            }
            if (!playing) {
                Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(if (timeLeft == 0) "Round Over! Score: $score" else "Tap the INK COLOR, not the word!", fontWeight = FontWeight.ExtraBold, fontSize = 19.sp, textAlign = TextAlign.Center)
                        Text("Train focus and reflex speed under 30 seconds.", fontSize = 13.5.sp)
                        Button(onClick = { score = 0; timeLeft = 30; nextRound(); playing = true }, modifier = Modifier.fillMaxWidth().height(50.dp)) {
                            Text("Start Focus Test", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), modifier = Modifier.fillMaxWidth().height(170.dp)) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("TAP INK COLOR", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(6.dp))
                            Text(StroopColors[wordIdx].first, color = StroopColors[inkIdx].second, fontSize = 44.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
                StroopColors.chunked(2).forEach { pair ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (label, col) ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(68.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(col)
                                    .clickable {
                                        if (label == StroopColors[inkIdx].first) score += 10 else score = (score - 5).coerceAtLeast(0)
                                        nextRound()
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

private val ScrambleWords = listOf(
    "ANDROID" to "Popular mobile OS",
    "RESUME" to "Job application document",
    "CREATOR" to "Makes videos and designs",
    "MANDALA" to "Circular symmetry art",
    "INVOICE" to "Business payment bill",
    "PYTHON" to "Famous coding language",
    "GALAXY" to "Collection of stars",
    "PUZZLE" to "Mind teasing game",
    "BROWSER" to "Opens websites online",
    "PIXEL" to "Tiny dot on a screen",
    "STREAK" to "Daily consistency count",
    "STUDIO" to "Creative workspace"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordScrambleGameScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var current by remember { mutableStateOf(ScrambleWords.random()) }
    var scrambled by remember(current) { mutableStateOf(scrambleWord(current.first)) }
    var guess by remember { mutableStateOf("") }
    var showHint by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var score by remember { mutableIntStateOf(0) }
    var best by remember { mutableIntStateOf(UsageTracker.getHighScore(context, "word_scramble")) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Word Scramble IQ Game", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ScoreBadge("SCORE", "$score", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                ScoreBadge("BEST", "$best", GoldAccent, Modifier.weight(1f))
            }
            Card(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(24.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Unscramble the Word", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(scrambled, fontSize = 32.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 4.sp)
                    if (showHint) Text("Hint: ${current.second}", fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                    if (status.isNotEmpty()) Text(status, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, color = if (status.startsWith("Correct")) EmeraldSuccess else RoseAccent)
                }
            }
            OutlinedTextField(value = guess, onValueChange = { guess = it.uppercase() }, label = { Text("Type your answer") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = {
                    if (guess.trim().equals(current.first, ignoreCase = true)) {
                        score += if (showHint) 10 else 20
                        if (UsageTracker.saveHighScoreIfBetter(context, "word_scramble", score)) best = score
                        status = "Correct! It was ${current.first}"
                        guess = ""; showHint = false
                        current = ScrambleWords.filter { it != current }.random()
                    } else {
                        status = "Try again!"
                    }
                }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Check Answer", fontWeight = FontWeight.Bold) }
                OutlinedButton(onClick = { showHint = true }, modifier = Modifier.height(48.dp)) { Text("Hint") }
                OutlinedButton(onClick = {
                    guess = ""; showHint = false; status = "Skipped (${current.first})"
                    current = ScrambleWords.filter { it != current }.random()
                }, modifier = Modifier.height(48.dp)) { Text("Skip") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TicTacToeAndReactionScreen(isReactionMode: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    // Tic-Tac-Toe states
    var cells by remember { mutableStateOf(List(9) { "" }) }
    var xTurn by remember { mutableStateOf(true) }
    var vsAi by remember { mutableStateOf(true) }
    var xWins by remember { mutableIntStateOf(0) }
    var oWins by remember { mutableIntStateOf(0) }
    val winner = checkTttWinner(cells)
    val isDraw = winner == null && cells.all { it.isNotEmpty() }

    // Reaction states
    var phase by remember { mutableIntStateOf(0) } // 0=idle, 1=waiting, 2=go, 3=result, 4=tooSoon
    var goTimeMs by remember { mutableLongStateOf(0L) }
    var lastMs by remember { mutableIntStateOf(0) }
    var bestMs by remember { mutableIntStateOf(UsageTracker.getLowScore(context, "reaction_ms")) }

    LaunchedEffect(phase) {
        if (phase == 1) {
            delay(Random.nextLong(1400L, 3800L))
            goTimeMs = System.currentTimeMillis()
            phase = 2
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isReactionMode) "Reaction Speed Tester" else "Tic-Tac-Toe vs Smart AI", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
                actions = {
                    if (!isReactionMode) {
                        IconButton(onClick = { cells = List(9) { "" }; xTurn = true }) {
                            Icon(Icons.Default.Refresh, contentDescription = "New Round")
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (isReactionMode) {
            val boxColor = when (phase) {
                1 -> Color(0xFFDC2626)
                2 -> Color(0xFF10B981)
                4 -> Color(0xFFF59E0B)
                else -> Color(0xFF312E81)
            }
            val prompt = when (phase) {
                0 -> "Tap to Start Reflex Test"
                1 -> "Wait for GREEN..."
                2 -> "TAP NOW!"
                3 -> "$lastMs ms!\nTap to retry"
                else -> "Too Soon!\nTap to retry"
            }
            Column(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreBadge("LAST", if (lastMs == 0) "-" else "${lastMs}ms", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    ScoreBadge("BEST", if (bestMs == 0) "-" else "${bestMs}ms", EmeraldSuccess, Modifier.weight(1f))
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(26.dp))
                        .background(boxColor)
                        .clickable {
                            when (phase) {
                                0, 3, 4 -> phase = 1
                                1 -> phase = 4
                                2 -> {
                                    val ms = (System.currentTimeMillis() - goTimeMs).toInt().coerceAtLeast(1)
                                    lastMs = ms
                                    if (UsageTracker.saveLowScoreIfBetter(context, "reaction_ms", ms)) bestMs = ms
                                    phase = 3
                                }
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(prompt, color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
                }
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = vsAi, onClick = { vsAi = true; cells = List(9) { "" }; xTurn = true }, label = { Text("Vs Smart AI") })
                        FilterChip(selected = !vsAi, onClick = { vsAi = false; cells = List(9) { "" }; xTurn = true }, label = { Text("2 Players") })
                    }
                }
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ScoreBadge("X WINS", "$xWins", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                        ScoreBadge(if (vsAi) "AI (O)" else "O WINS", "$oWins", RoseAccent, Modifier.weight(1f))
                    }
                }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        for (r in 0..2) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                for (c in 0..2) {
                                    val idx = r * 3 + c
                                    val mark = cells[idx]
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable(enabled = mark.isEmpty() && winner == null && !isDraw) {
                                                val next = cells.toMutableList()
                                                next[idx] = if (xTurn) "X" else "O"
                                                val w1 = checkTttWinner(next)
                                                if (w1 == "X") xWins++ else if (w1 == "O") oWins++
                                                if (vsAi && w1 == null && next.any { it.isEmpty() }) {
                                                    val aiMove = findBestAiMove(next)
                                                    if (aiMove != -1) {
                                                        next[aiMove] = "O"
                                                        if (checkTttWinner(next) == "O") oWins++
                                                    }
                                                } else {
                                                    xTurn = !xTurn
                                                }
                                                cells = next
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            mark,
                                            fontSize = 46.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (mark == "X") MaterialTheme.colorScheme.primary else RoseAccent
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item {
                    val statusText = when {
                        winner != null -> "$winner Wins the Round!"
                        isDraw -> "It's a Draw!"
                        vsAi -> "Your turn (X)"
                        else -> if (xTurn) "Player X Turn" else "Player O Turn"
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(statusText, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
                        Button(onClick = { cells = List(9) { "" }; xTurn = true }) { Text("New Game") }
                    }
                }
            }
        }
    }
}

private fun scrambleWord(w: String): String {
    var s = w
    repeat(6) {
        s = w.toCharArray().apply { shuffle() }.concatToString()
        if (s != w) return s
    }
    return s
}

private val WinLines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6)
)

private fun checkTttWinner(cells: List<String>): String? {
    for (line in WinLines) {
        val a = cells[line[0]]
        if (a.isNotEmpty() && a == cells[line[1]] && a == cells[line[2]]) return a
    }
    return null
}

private fun findBestAiMove(cells: List<String>): Int {
    var bestScore = Int.MIN_VALUE
    var move = -1
    for (i in 0..8) {
        if (cells[i].isEmpty()) {
            val next = cells.toMutableList()
            next[i] = "O"
            val score = minimax(next, false)
            if (score > bestScore) {
                bestScore = score
                move = i
            }
        }
    }
    return move
}

private fun minimax(cells: List<String>, isMax: Boolean): Int {
    val w = checkTttWinner(cells)
    if (w == "O") return 10
    if (w == "X") return -10
    if (cells.all { it.isNotEmpty() }) return 0

    var best = if (isMax) Int.MIN_VALUE else Int.MAX_VALUE
    for (i in 0..8) {
        if (cells[i].isEmpty()) {
            val next = cells.toMutableList()
            next[i] = if (isMax) "O" else "X"
            val s = minimax(next, !isMax)
            best = if (isMax) maxOf(best, s) else minOf(best, s)
        }
    }
    return best
}
