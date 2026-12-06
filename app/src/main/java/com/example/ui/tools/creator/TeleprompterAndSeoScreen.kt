package com.example.ui.tools.creator

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.ImageExportUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeleprompterScreen(onBack: () -> Unit) {
    BackHandler { onBack() }
    var script by remember {
        mutableStateOf(
            "Hey everyone, welcome back to the channel!\n\n" +
                "Today we are exploring 5 incredible productivity secrets that will save you hours every single week.\n\n" +
                "Make sure to hit the like button, subscribe, and let me know your favorite tip in the comments below!"
        )
    }
    var isPlaying by remember { mutableStateOf(false) }
    var speed by remember { mutableFloatStateOf(40f) }
    var fontSizeSp by remember { mutableFloatStateOf(26f) }
    var mirrorMode by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(isPlaying, speed) {
        while (isPlaying) {
            delay(30L)
            val delta = (speed / 20f).toInt().coerceAtLeast(1)
            val next = (scrollState.value + delta).coerceAtMost(scrollState.maxValue)
            scrollState.scrollTo(next)
            if (next >= scrollState.maxValue) isPlaying = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Video Script Teleprompter", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0F172A))
                    .padding(18.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(scrollState)
                        .graphicsLayer(scaleX = if (mirrorMode) -1f else 1f)
                ) {
                    Text(
                        text = script,
                        color = Color.White,
                        fontSize = fontSizeSp.sp,
                        lineHeight = (fontSizeSp * 1.45f).sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(160.dp))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = { isPlaying = !isPlaying },
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (isPlaying) "Pause" else "Start Scroll", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        isPlaying = false
                        scope.launch { scrollState.scrollTo(0) }
                    },
                    modifier = Modifier.height(48.dp)
                ) {
                    Icon(Icons.Default.RestartAlt, contentDescription = "Reset")
                }
            }

            Column {
                Text("Scroll Speed: ${speed.toInt()} • Text Size: ${fontSizeSp.toInt()}sp", fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Slider(value = speed, onValueChange = { speed = it }, valueRange = 15f..120f, modifier = Modifier.weight(1f))
                    Slider(value = fontSizeSp, onValueChange = { fontSizeSp = it }, valueRange = 18f..42f, modifier = Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Mirror Rig Flip Mode", fontSize = 12.5.sp)
                    Switch(checked = mirrorMode, onCheckedChange = { mirrorMode = it })
                }
            }

            OutlinedTextField(
                value = script,
                onValueChange = { script = it },
                label = { Text("Edit Your Script") },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChannelNameAndSeoSlugScreen(isSeoSlug: Boolean, onBack: () -> Unit) {
    BackHandler { onBack() }
    val context = LocalContext.current

    var keyword by remember(isSeoSlug) { mutableStateOf(if (isSeoSlug) "How to Grow YouTube Channel Fast 2026" else "Tech") }
    var baseUrl by remember { mutableStateOf("https://mywebsite.com/blog/") }
    var utmSource by remember { mutableStateOf("instagram") }

    val ideas = remember(keyword, isSeoSlug, baseUrl, utmSource) {
        if (isSeoSlug) {
            val slug = keyword.lowercase().trim().replace(Regex("[^a-z0-9\\s-]"), "").replace(Regex("\\s+"), "-")
            val cleanBase = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            listOf(
                "Clean Slug" to slug,
                "Full SEO URL" to "$cleanBase$slug",
                "UTM Tracked URL" to "$cleanBase$slug?utm_source=$utmSource&utm_medium=social&utm_campaign=launch"
            )
        } else {
            val k = keyword.trim().ifBlank { "Creator" }
            val cap = k.replaceFirstChar { it.uppercase() }
            val cleanHandle = k.lowercase().replace(" ", "")
            listOf(
                "${cap}Craft Studio" to "@${cleanHandle}craft",
                "Beyond $cap" to "@beyond$cleanHandle",
                "${cap}Verse Official" to "@${cleanHandle}verse",
                "Daily $cap Lab" to "@daily${cleanHandle}lab",
                "Pro ${cap}ified" to "@pro${cleanHandle}ified",
                "Mr. $cap Insider" to "@mr${cleanHandle}insider",
                "${cap}Pulse HQ" to "@${cleanHandle}pulsehq",
                "The $cap Blueprint" to "@the${cleanHandle}blueprint"
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isSeoSlug) "SEO URL & UTM Builder" else "Channel & Brand Name Maker", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                OutlinedTextField(
                    value = keyword,
                    onValueChange = { keyword = it },
                    label = { Text(if (isSeoSlug) "Article / Video Title" else "Your Niche / Keyword (e.g. Tech, Cooking)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (isSeoSlug) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = baseUrl, onValueChange = { baseUrl = it }, label = { Text("Domain URL") }, modifier = Modifier.weight(1.4f))
                        OutlinedTextField(value = utmSource, onValueChange = { utmSource = it }, label = { Text("UTM Source") }, modifier = Modifier.weight(1f))
                    }
                }
            }
            items(ideas) { (title, sub) ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().clickable { ImageExportUtils.copyToClipboard(context, if (isSeoSlug) sub else "$title ($sub)") }
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(title, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(sub, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { ImageExportUtils.copyToClipboard(context, if (isSeoSlug) sub else title) }) {
                            Icon(Icons.Default.ContentCopy, contentDescription = "Copy")
                        }
                    }
                }
            }
        }
    }
}
