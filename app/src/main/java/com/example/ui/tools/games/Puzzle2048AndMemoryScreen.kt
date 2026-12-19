package com.example.ui.tools.games

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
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
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.util.UsageTracker
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Game2048Screen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var board by remember { mutableStateOf(new2048Board()) }
    var score by remember { mutableIntStateOf(0) }
    var bestScore by remember { mutableIntStateOf(UsageTracker.getHighScore(context, "game_2048")) }
    var prevState by remember { mutableStateOf<Pair<List<Int>, Int>?>(null) }
    var gameOver by remember { mutableStateOf(false) }

    fun applyMove(dir: Int) { // 0=Left, 1=Right, 2=Up, 3=Down
        val (next, gained, changed) = slide2048(board, dir)
        if (!changed) return
        prevState = board to score
        val withTile = spawnTile(next)
        board = withTile
        score += gained
        if (score > bestScore) {
            bestScore = score
            UsageTracker.saveHighScoreIfBetter(context, "game_2048", score)
        }
        gameOver = !has2048Moves(withTile)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("2048 Brain Merge", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
                actions = {
                    IconButton(enabled = prevState != null, onClick = {
                        prevState?.let { (b, s) ->
                            board = b
                            score = s
                            gameOver = false
                            prevState = null
                        }
                    }) { Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Undo Move") }
                    IconButton(onClick = {
                        board = new2048Board()
                        score = 0
                        prevState = null
                        gameOver = false
                    }) { Icon(Icons.Default.Refresh, contentDescription = "New Game") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ScoreBadge("SCORE", "$score", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    ScoreBadge("BEST", "$bestScore", GoldAccent, Modifier.weight(1f))
                }
            }
            item {
                var dragX = 0f
                var dragY = 0f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFF1E293B))
                        .padding(8.dp)
                        .pointerInput(board) {
                            detectDragGestures(
                                onDragStart = { dragX = 0f; dragY = 0f },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    dragX += dragAmount.x
                                    dragY += dragAmount.y
                                },
                                onDragEnd = {
                                    if (abs(dragX) > abs(dragY)) {
                                        if (abs(dragX) > 40f) applyMove(if (dragX > 0) 1 else 0)
                                    } else {
                                        if (abs(dragY) > 40f) applyMove(if (dragY > 0) 3 else 2)
                                    }
                                }
                            )
                        }
                ) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        for (r in 0..3) {
                            Row(Modifier.weight(1f).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (c in 0..3) {
                                    val v = board[r * 4 + c]
                                    val bg by animateColorAsState(tileColor(v), label = "tileBg")
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(bg),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (v > 0) {
                                            Text(
                                                text = "$v",
                                                color = if (v <= 4) Color(0xFF0F172A) else Color.White,
                                                fontSize = if (v >= 1024) 20.sp else 26.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if (gameOver) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("No moves left! Score: $score", fontWeight = FontWeight.Bold)
                            Button(onClick = { board = new2048Board(); score = 0; gameOver = false; prevState = null }) {
                                Text("Restart")
                            }
                        }
                    }
                }
            }
            item {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Swipe the board or use arrows", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedButton(onClick = { applyMove(2) }, modifier = Modifier.height(48.dp)) {
                        Icon(Icons.Default.ArrowUpward, contentDescription = "Move Up")
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { applyMove(0) }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Move Left")
                        }
                        OutlinedButton(onClick = { applyMove(3) }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = "Move Down")
                        }
                        OutlinedButton(onClick = { applyMove(1) }, modifier = Modifier.height(48.dp)) {
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Move Right")
                        }
                    }
                }
            }
        }
    }
}

private val MemoryEmojis = listOf("🚀", "🎨", "🧠", "⚡", "🎯", "💎", "🔥", "🌟", "🎵", "🏆")

private data class MemoryCard(val id: Int, val symbol: String, val isFlipped: Boolean = false, val isMatched: Boolean = false)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemoryMatchGameScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var pairCount by remember { mutableIntStateOf(6) } // 6=4x3, 8=4x4
    var cards by remember(pairCount) { mutableStateOf(createMemoryDeck(pairCount)) }
    var firstIdx by remember(pairCount) { mutableStateOf<Int?>(null) }
    var locked by remember { mutableStateOf(false) }
    var moves by remember(pairCount) { mutableIntStateOf(0) }
    var seconds by remember(pairCount) { mutableIntStateOf(0) }
    var pendingMismatch by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var bestMoves by remember(pairCount) { mutableIntStateOf(UsageTracker.getLowScore(context, "memory_$pairCount")) }

    val allMatched = cards.isNotEmpty() && cards.all { it.isMatched }

    LaunchedEffect(pairCount, allMatched) {
        if (!allMatched) {
            while (true) {
                delay(1000)
                seconds++
            }
        }
    }

    LaunchedEffect(pendingMismatch) {
        val pair = pendingMismatch ?: return@LaunchedEffect
        delay(650)
        cards = cards.mapIndexed { idx, c ->
            if (idx == pair.first || idx == pair.second) c.copy(isFlipped = false) else c
        }
        pendingMismatch = null
        locked = false
    }

    fun onTap(index: Int) {
        if (locked || cards[index].isFlipped || cards[index].isMatched) return
        val next = cards.toMutableList()
        next[index] = next[index].copy(isFlipped = true)
        cards = next

        val f = firstIdx
        if (f == null) {
            firstIdx = index
        } else {
            moves++
            firstIdx = null
            if (cards[f].symbol == cards[index].symbol) {
                val matchedList = cards.mapIndexed { idx, c ->
                    if (idx == f || idx == index) c.copy(isMatched = true) else c
                }
                cards = matchedList
                if (matchedList.all { it.isMatched }) {
                    if (UsageTracker.saveLowScoreIfBetter(context, "memory_$pairCount", moves)) {
                        bestMoves = moves
                    }
                }
            } else {
                locked = true
                pendingMismatch = f to index
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Memory Card Match", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
                actions = {
                    IconButton(onClick = {
                        cards = createMemoryDeck(pairCount)
                        firstIdx = null
                        moves = 0
                        seconds = 0
                        locked = false
                        pendingMismatch = null
                    }) { Icon(Icons.Default.Refresh, contentDescription = "Restart") }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = pairCount == 6, onClick = { pairCount = 6 }, label = { Text("Easy (4×3)") })
                    FilterChip(selected = pairCount == 8, onClick = { pairCount = 8 }, label = { Text("Medium (4×4)") })
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScoreBadge("MOVES", "$moves", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
                    ScoreBadge("TIME", "${seconds}s", Color(0xFF06B6D4), Modifier.weight(1f))
                    ScoreBadge("BEST", if (bestMoves == 0) "-" else "$bestMoves", GoldAccent, Modifier.weight(1f))
                }
            }
            item {
                val rows = cards.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    rows.forEachIndexed { rIdx, rowItems ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            rowItems.forEachIndexed { cIdx, card ->
                                val idx = rIdx * 4 + cIdx
                                val bg by animateColorAsState(
                                    when {
                                        card.isMatched -> EmeraldSuccess.copy(alpha = 0.25f)
                                        card.isFlipped -> MaterialTheme.colorScheme.primaryContainer
                                        else -> Color(0xFF334155)
                                    },
                                    label = "cardBg"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(bg)
                                        .clickable { onTap(idx) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (card.isFlipped || card.isMatched) card.symbol else "?",
                                        fontSize = if (card.isFlipped || card.isMatched) 30.sp else 24.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (allMatched) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = EmeraldSuccess.copy(alpha = 0.16f)), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Brain Master! Completed in $moves moves (${seconds}s)", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { cards = createMemoryDeck(pairCount); moves = 0; seconds = 0; firstIdx = null }) {
                                Text("Play Again")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun ScoreBadge(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = color.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
    ) {
        Column(Modifier.padding(vertical = 10.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = color, letterSpacing = 0.8.sp)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
        }
    }
}

private fun createMemoryDeck(pairs: Int): List<MemoryCard> {
    val picked = MemoryEmojis.shuffled().take(pairs)
    return (picked + picked).shuffled().mapIndexed { idx, sym -> MemoryCard(idx, sym) }
}

private fun new2048Board(): List<Int> {
    val empty = MutableList(16) { 0 }
    return spawnTile(spawnTile(empty))
}

private fun spawnTile(board: List<Int>): List<Int> {
    val zeros = board.indices.filter { board[it] == 0 }
    if (zeros.isEmpty()) return board
    val copy = board.toMutableList()
    copy[zeros.random()] = if (Random.nextFloat() < 0.9f) 2 else 4
    return copy
}

private fun slideRowLeft(row: List<Int>): Pair<List<Int>, Int> {
    val compact = row.filter { it != 0 }.toMutableList()
    var gained = 0
    val merged = mutableListOf<Int>()
    var i = 0
    while (i < compact.size) {
        if (i + 1 < compact.size && compact[i] == compact[i + 1]) {
            val v = compact[i] * 2
            merged.add(v)
            gained += v
            i += 2
        } else {
            merged.add(compact[i])
            i++
        }
    }
    while (merged.size < 4) merged.add(0)
    return merged to gained
}

private fun slide2048(board: List<Int>, dir: Int): Triple<List<Int>, Int, Boolean> {
    val out = MutableList(16) { 0 }
    var totalGain = 0
    for (k in 0..3) {
        val line = when (dir) {
            0 -> listOf(board[k * 4], board[k * 4 + 1], board[k * 4 + 2], board[k * 4 + 3])
            1 -> listOf(board[k * 4 + 3], board[k * 4 + 2], board[k * 4 + 1], board[k * 4])
            2 -> listOf(board[k], board[4 + k], board[8 + k], board[12 + k])
            else -> listOf(board[12 + k], board[8 + k], board[4 + k], board[k])
        }
        val (slid, gain) = slideRowLeft(line)
        totalGain += gain
        for (i in 0..3) {
            when (dir) {
                0 -> out[k * 4 + i] = slid[i]
                1 -> out[k * 4 + (3 - i)] = slid[i]
                2 -> out[i * 4 + k] = slid[i]
                else -> out[(3 - i) * 4 + k] = slid[i]
            }
        }
    }
    return Triple(out, totalGain, out != board)
}

private fun has2048Moves(board: List<Int>): Boolean {
    if (board.any { it == 0 }) return true
    for (r in 0..3) {
        for (c in 0..3) {
            val v = board[r * 4 + c]
            if (c < 3 && board[r * 4 + c + 1] == v) return true
            if (r < 3 && board[(r + 1) * 4 + c] == v) return true
        }
    }
    return false
}

private fun tileColor(v: Int): Color = when (v) {
    0 -> Color(0xFF334155)
    2 -> Color(0xFFF1F5F9)
    4 -> Color(0xFFFDE68A)
    8 -> Color(0xFFF59E0B)
    16 -> Color(0xFFF97316)
    32 -> Color(0xFFEF4444)
    64 -> Color(0xFFDC2626)
    128 -> Color(0xFF8B5CF6)
    256 -> Color(0xFF7C3AED)
    512 -> Color(0xFF06B6D4)
    1024 -> Color(0xFF10B981)
    else -> Color(0xFFEC4899)
}
