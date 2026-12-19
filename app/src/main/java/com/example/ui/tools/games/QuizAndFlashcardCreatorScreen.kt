package com.example.ui.tools.games

import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.RoseAccent
import com.example.util.WebFileExportUtils
import org.json.JSONArray
import org.json.JSONObject

private data class QuizQuestion(
    val prompt: String,
    val options: List<String>,
    val correctIndex: Int
)

private data class Flashcard(
    val front: String,
    val back: String,
    val mastered: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizGameCreatorScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var quizTitle by remember { mutableStateOf("My Brain Challenge Quiz") }
    val questions = remember {
        mutableStateListOf<QuizQuestion>().apply {
            addAll(loadSavedQuiz(context))
        }
    }
    var playMode by remember { mutableStateOf(false) }
    var currentIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var selectedOpt by remember { mutableIntStateOf(-1) }

    var newPrompt by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }

    fun persist() = saveQuiz(context, questions)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Custom Quiz Game Creator", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } },
                actions = {
                    if (questions.isNotEmpty()) {
                        IconButton(onClick = {
                            playMode = !playMode
                            currentIdx = 0; score = 0; selectedOpt = -1
                        }) { Icon(Icons.Default.PlayArrow, contentDescription = "Play Quiz") }
                    }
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
                    FilterChip(selected = !playMode, onClick = { playMode = false }, label = { Text("Build (${questions.size} Qs)") })
                    FilterChip(selected = playMode, onClick = { playMode = true; currentIdx = 0; score = 0; selectedOpt = -1 }, label = { Text("Play Game") })
                }
            }

            if (playMode) {
                if (questions.isEmpty()) {
                    item { Text("Add at least 1 question first!") }
                } else if (currentIdx >= questions.size) {
                    item {
                        Card(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Quiz Complete!", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                                Text("You scored $score / ${questions.size}", fontSize = 20.sp, color = EmeraldSuccess, fontWeight = FontWeight.Bold)
                                Button(onClick = { currentIdx = 0; score = 0; selectedOpt = -1 }) { Text("Play Again") }
                            }
                        }
                    }
                } else {
                    val q = questions[currentIdx]
                    item {
                        LinearProgressIndicator(progress = { (currentIdx + 1f) / questions.size }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(6.dp))
                        Text("Question ${currentIdx + 1} of ${questions.size} • Score: $score", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                    item {
                        Card(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(q.prompt, modifier = Modifier.padding(18.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    itemsIndexed(q.options) { idx, opt ->
                        val isPicked = selectedOpt == idx
                        val isCorrect = idx == q.correctIndex
                        val containerColor = when {
                            selectedOpt == -1 -> MaterialTheme.colorScheme.surfaceVariant
                            isCorrect -> EmeraldSuccess.copy(alpha = 0.25f)
                            isPicked -> RoseAccent.copy(alpha = 0.25f)
                            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        }
                        Card(
                            colors = CardDefaults.cardColors(containerColor = containerColor),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().clickable(enabled = selectedOpt == -1) {
                                selectedOpt = idx
                                if (idx == q.correctIndex) score++
                            }
                        ) {
                            Text("${'A' + idx}. $opt", modifier = Modifier.padding(16.dp), fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        }
                    }
                    if (selectedOpt != -1) {
                        item {
                            Button(onClick = { currentIdx++; selectedOpt = -1 }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Text(if (currentIdx + 1 < questions.size) "Next Question" else "See Final Score", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                item { OutlinedTextField(value = quizTitle, onValueChange = { quizTitle = it }, label = { Text("Quiz Title") }, modifier = Modifier.fillMaxWidth()) }
                item {
                    Card(shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Add New Question", fontWeight = FontWeight.Bold)
                            OutlinedTextField(value = newPrompt, onValueChange = { newPrompt = it }, label = { Text("Question") }, modifier = Modifier.fillMaxWidth())
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") }, modifier = Modifier.weight(1f))
                                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") }, modifier = Modifier.weight(1f))
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                                    FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text("Ans: $lbl") })
                                }
                            }
                            Button(onClick = {
                                if (newPrompt.isNotBlank() && optA.isNotBlank() && optB.isNotBlank()) {
                                    questions.add(
                                        QuizQuestion(
                                            newPrompt.trim(),
                                            listOf(optA.trim(), optB.trim(), optC.trim().ifBlank { "None" }, optD.trim().ifBlank { "All" }),
                                            correctIdx
                                        )
                                    )
                                    persist()
                                    newPrompt = ""; optA = ""; optB = ""; optC = ""; optD = ""
                                    Toast.makeText(context, "Question added!", Toast.LENGTH_SHORT).show()
                                }
                            }, modifier = Modifier.fillMaxWidth().height(48.dp)) {
                                Icon(Icons.Default.Add, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Add Question", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                itemsIndexed(questions) { idx, q ->
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${idx + 1}. ${q.prompt}", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text("Correct: ${q.options[q.correctIndex]}", fontSize = 12.sp, color = EmeraldSuccess)
                            }
                            IconButton(onClick = { questions.removeAt(idx); persist() }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete Question")
                            }
                        }
                    }
                }
                item {
                    OutlinedButton(
                        onClick = {
                            val html = buildPlayableHtmlQuiz(quizTitle, questions)
                            WebFileExportUtils.shareFile(context, "quiz_game.html", html, "text/html", "Share Playable HTML Quiz Game")
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export as Playable Web Quiz (.HTML)", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlashcardDeckScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    val cards = remember { mutableStateListOf<Flashcard>().apply { addAll(loadSavedFlashcards(context)) } }
    var studyMode by remember { mutableStateOf(true) }
    var cardIdx by remember { mutableIntStateOf(0) }
    var flipped by remember { mutableStateOf(false) }
    var newFront by remember { mutableStateOf("") }
    var newBack by remember { mutableStateOf("") }

    fun persist() = saveFlashcards(context, cards)
    val masteredCount = cards.count { it.mastered }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Smart Flashcard Study Deck", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = studyMode, onClick = { studyMode = true }, label = { Text("Study Deck") })
                    FilterChip(selected = !studyMode, onClick = { studyMode = false }, label = { Text("Manage (${cards.size})") })
                }
            }
            if (studyMode && cards.isNotEmpty()) {
                val safeIdx = cardIdx % cards.size
                val c = cards[safeIdx]
                item {
                    LinearProgressIndicator(progress = { masteredCount.toFloat() / cards.size.coerceAtLeast(1) }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(4.dp))
                    Text("Mastered $masteredCount / ${cards.size} cards", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                item {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = if (flipped) EmeraldSuccess.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth().height(230.dp).clickable { flipped = !flipped }
                    ) {
                        Box(Modifier.fillMaxSize().padding(20.dp), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(if (flipped) "ANSWER" else "QUESTION", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                                Spacer(Modifier.height(10.dp))
                                Text(if (flipped) c.back else c.front, fontSize = 22.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(16.dp))
                                Text("Tap card to flip", fontSize = 11.sp)
                            }
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { flipped = false; cardIdx = (safeIdx + 1) % cards.size }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text("Review Again")
                        }
                        Button(onClick = {
                            cards[safeIdx] = c.copy(mastered = true)
                            persist()
                            flipped = false
                            cardIdx = (safeIdx + 1) % cards.size
                        }, modifier = Modifier.weight(1f).height(48.dp)) {
                            Text("Know It ✓", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                item {
                    OutlinedTextField(value = newFront, onValueChange = { newFront = it }, label = { Text("Front (Prompt / Word)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(6.dp))
                    OutlinedTextField(value = newBack, onValueChange = { newBack = it }, label = { Text("Back (Answer / Meaning)") }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = {
                        if (newFront.isNotBlank() && newBack.isNotBlank()) {
                            cards.add(Flashcard(newFront.trim(), newBack.trim()))
                            persist()
                            newFront = ""; newBack = ""
                        }
                    }, modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Add Flashcard", fontWeight = FontWeight.Bold) }
                }
                itemsIndexed(cards) { idx, c ->
                    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(c.front, fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
                                Text(c.back, fontSize = 12.sp)
                            }
                            IconButton(onClick = { cards.removeAt(idx); persist() }) { Icon(Icons.Default.Delete, contentDescription = "Delete Card") }
                        }
                    }
                }
            }
        }
    }
}

private fun saveQuiz(context: Context, list: List<QuizQuestion>) {
    val arr = JSONArray()
    list.forEach { q ->
        val obj = JSONObject()
        obj.put("p", q.prompt)
        obj.put("c", q.correctIndex)
        obj.put("o", JSONArray(q.options))
        arr.put(obj)
    }
    context.getSharedPreferences("omnitools_games", Context.MODE_PRIVATE).edit().putString("custom_quiz", arr.toString()).apply()
}

private fun loadSavedQuiz(context: Context): List<QuizQuestion> {
    val raw = context.getSharedPreferences("omnitools_games", Context.MODE_PRIVATE).getString("custom_quiz", null)
    if (raw.isNullOrBlank()) {
        return listOf(
            QuizQuestion("Which planet is known as the Red Planet?", listOf("Earth", "Mars", "Jupiter", "Venus"), 1),
            QuizQuestion("What does HTML stand for?", listOf("HyperText Markup Language", "High Tech Machine Logic", "Home Tool Markup", "Hyperlink Text Mode"), 0),
            QuizQuestion("How many degrees are in a right angle?", listOf("45°", "60°", "90°", "180°"), 2)
        )
    }
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val oa = o.getJSONArray("o")
            QuizQuestion(o.getString("p"), (0 until oa.length()).map { oa.getString(it) }, o.getInt("c"))
        }
    }.getOrDefault(emptyList())
}

private fun saveFlashcards(context: Context, list: List<Flashcard>) {
    val arr = JSONArray()
    list.forEach { c ->
        arr.put(JSONObject().put("f", c.front).put("b", c.back).put("m", c.mastered))
    }
    context.getSharedPreferences("omnitools_games", Context.MODE_PRIVATE).edit().putString("flashcards", arr.toString()).apply()
}

private fun loadSavedFlashcards(context: Context): List<Flashcard> {
    val raw = context.getSharedPreferences("omnitools_games", Context.MODE_PRIVATE).getString("flashcards", null)
    if (raw.isNullOrBlank()) {
        return listOf(
            Flashcard("Algorithm", "A step-by-step procedure for solving a problem"),
            Flashcard("UI vs UX", "UI is visual look & layout; UX is overall user experience"),
            Flashcard("Compound Interest", "Interest calculated on principal plus accumulated interest")
        )
    }
    return runCatching {
        val arr = JSONArray(raw)
        (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Flashcard(o.getString("f"), o.getString("b"), o.optBoolean("m", false))
        }
    }.getOrDefault(emptyList())
}

private fun buildPlayableHtmlQuiz(title: String, list: List<QuizQuestion>): String {
    val arr = JSONArray()
    list.forEach { q ->
        arr.put(JSONObject().put("q", q.prompt).put("o", JSONArray(q.options)).put("a", q.correctIndex))
    }
    val safeTitle = title.replace("<", "&lt;").replace(">", "&gt;")
    return """<!DOCTYPE html><html><head><meta name='viewport' content='width=device-width,initial-scale=1'><title>$safeTitle</title>
<style>body{font-family:system-ui;background:#0f172a;color:#fff;margin:0;padding:24px;display:flex;justify-content:center}.card{max-width:420px;width:100%;background:#1e293b;padding:24px;border-radius:20px}button{display:block;width:100%;margin:8px 0;padding:12px;border:none;border-radius:12px;background:#334155;color:#fff;font-size:15px;font-weight:700;cursor:pointer}button.ok{background:#10b981}button.bad{background:#ef4444}</style></head>
<body><div class='card'><h2 id='t'>$safeTitle</h2><p id='q'></p><div id='opts'></div><p id='s'></p></div>
<script>const data=$arr;let i=0,sc=0;function show(){if(i>=data.length){document.getElementById('q').innerText='Final Score: '+sc+' / '+data.length;document.getElementById('opts').innerHTML='<button class=ok onclick="i=0;sc=0;show()">Play Again</button>';return;}const x=data[i];document.getElementById('q').innerText=(i+1)+'. '+x.q;document.getElementById('opts').innerHTML='';x.o.forEach((op,idx)=>{const b=document.createElement('button');b.innerText=op;b.onclick=()=>{if(idx===x.a){sc++;b.className='ok'}else b.className='bad';setTimeout(()=>{i++;show()},500)};document.getElementById('opts').appendChild(b)});document.getElementById('s').innerText='Score: '+sc;}show();</script></body></html>"""
}
