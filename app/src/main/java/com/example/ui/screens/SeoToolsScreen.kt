package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.TopBannerAd
import com.example.seo.SeoLanguage
import com.example.seo.SeoNiche
import com.example.seo.SeoPlatform
import com.example.seo.SeoScoreDetail
import com.example.seo.SeoToolsEngine
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

private val YouTubeAccent = Color(0xFFFF1A3C)
private val InstagramAccent = Color(0xFFE1306C)
private val FacebookAccent = Color(0xFF1877F2)

@Composable
fun SeoToolsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    BackHandler(onBack = onBack)

    var platform by remember { mutableStateOf(SeoPlatform.YOUTUBE) }
    var topicInput by remember { mutableStateOf("") }
    var customTitle by remember { mutableStateOf("") }
    var niche by remember { mutableStateOf(SeoNiche.SHORTS) }
    var language by remember { mutableStateOf(SeoLanguage.HINGLISH) }

    val platformAccent by animateColorAsState(
        targetValue = when (platform) {
            SeoPlatform.YOUTUBE -> YouTubeAccent
            SeoPlatform.INSTAGRAM -> InstagramAccent
            SeoPlatform.FACEBOOK -> FacebookAccent
        },
        label = "seoPlatformAccent"
    )

    val ytPack = remember(topicInput, niche, language, customTitle) {
        SeoToolsEngine.generateYouTube(topicInput, niche, language, customTitle)
    }
    val igPack = remember(topicInput, niche, language) {
        SeoToolsEngine.generateInstagram(topicInput, niche, language)
    }
    val fbPack = remember(topicInput, niche, language) {
        SeoToolsEngine.generateFacebook(topicInput, niche, language)
    }

    val copyText: (String, String) -> Unit = { label, text ->
        runCatching {
            val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            cb.setPrimaryClip(ClipData.newPlainText(label, text))
            Toast.makeText(context, "$label copied!", Toast.LENGTH_SHORT).show()
        }.onFailure {
            Toast.makeText(context, "Could not copy text", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = StudioBg,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("seo_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "SEO Tools",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = StudioTextPrimary
                        )
                        Text(
                            text = "YouTube • Instagram • Facebook",
                            style = MaterialTheme.typography.labelSmall,
                            color = StudioTextSecondary
                        )
                    }
                    Surface(
                        color = platformAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .border(1.dp, platformAccent.copy(alpha = 0.6f), RoundedCornerShape(50))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = platformAccent, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "PRO",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = platformAccent
                            )
                        }
                    }
                }

                // 3-Platform Switcher
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SeoPlatform.entries.forEach { p ->
                        val selected = platform == p
                        val accent = when (p) {
                            SeoPlatform.YOUTUBE -> YouTubeAccent
                            SeoPlatform.INSTAGRAM -> InstagramAccent
                            SeoPlatform.FACEBOOK -> FacebookAccent
                        }
                        Surface(
                            color = if (selected) accent else StudioCard,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .border(
                                    width = if (selected) 0.dp else 1.dp,
                                    color = if (selected) Color.Transparent else StudioBorder,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { platform = p }
                                .testTag("seo_platform_${p.name.lowercase()}")
                        ) {
                            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                                Text(
                                    text = p.label,
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
                HorizontalDivider(color = StudioBorder, thickness = 1.dp)
            }
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StudioSurface)
                    .navigationBarsPadding()
            ) {
                HorizontalDivider(color = StudioBorder, thickness = 1.dp)
                TopBannerAd()
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Input & Options Card
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(StudioCard)
                            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Enter Video Topic / Main Keyword",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        OutlinedTextField(
                            value = topicInput,
                            onValueChange = { topicInput = it },
                            placeholder = { Text("e.g. Video Editing Tips, Green Screen, Vlog") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = platformAccent,
                                unfocusedBorderColor = StudioBorder,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                cursorColor = platformAccent,
                                focusedPlaceholderColor = StudioTextSecondary,
                                unfocusedPlaceholderColor = StudioTextSecondary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("seo_topic_input")
                        )

                        // Language Switcher (Hinglish / English)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Style:", style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
                            SeoLanguage.entries.forEach { lang ->
                                FilterChip(
                                    selected = language == lang,
                                    onClick = { language = lang },
                                    label = { Text(lang.label, fontWeight = FontWeight.SemiBold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = platformAccent.copy(alpha = 0.25f),
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("seo_lang_${lang.name.lowercase()}")
                                )
                            }
                        }

                        // Niche chips
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(SeoNiche.entries, key = { it.name }) { item ->
                                FilterChip(
                                    selected = niche == item,
                                    onClick = { niche = item },
                                    label = { Text(item.label, maxLines = 1) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KineYellow.copy(alpha = 0.25f),
                                        selectedLabelColor = KineYellow
                                    )
                                )
                            }
                        }
                    }
                }

                when (platform) {
                    SeoPlatform.YOUTUBE -> {
                        item {
                            SeoScoreCard(
                                detail = ytPack.score,
                                accent = YouTubeAccent,
                                heading = "YouTube SEO Score"
                            )
                        }
                        item {
                            OutlinedTextField(
                                value = customTitle,
                                onValueChange = { customTitle = it },
                                label = { Text("Test your own title (optional)") },
                                supportingText = { Text("${customTitle.length} / 70 ideal chars") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = YouTubeAccent,
                                    unfocusedBorderColor = StudioBorder,
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = YouTubeAccent,
                                    unfocusedLabelColor = StudioTextSecondary
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        item {
                            SeoSectionCard(
                                title = "High-CTR Title Ideas",
                                accent = YouTubeAccent,
                                onCopyAll = { copyText("YouTube Titles", ytPack.titles.joinToString("\n")) }
                            ) {
                                ytPack.titles.forEach { title ->
                                    CopyableLineRow(
                                        text = title,
                                        meta = "${title.length} chars",
                                        accent = YouTubeAccent,
                                        onCopy = { copyText("Title", title) }
                                    )
                                }
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "SEO Description (with Chapters)",
                                accent = YouTubeAccent,
                                onCopyAll = { copyText("YouTube Description", ytPack.description) }
                            ) {
                                Text(
                                    text = ytPack.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "Ranking Tags (${ytPack.tagsCharCount}/500 chars)",
                                accent = YouTubeAccent,
                                onCopyAll = { copyText("YouTube Tags", ytPack.tags.joinToString(", ")) }
                            ) {
                                LinearProgressIndicator(
                                    progress = { (ytPack.tagsCharCount / 500f).coerceIn(0f, 1f) },
                                    color = YouTubeAccent,
                                    trackColor = StudioBorder,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                                Spacer(Modifier.height(8.dp))
                                TagChipCloud(tags = ytPack.tags, accent = YouTubeAccent)
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "YouTube Hashtags",
                                accent = ChromaTeal,
                                onCopyAll = { copyText("YouTube Hashtags", ytPack.hashtags.joinToString(" ")) }
                            ) {
                                TagChipCloud(tags = ytPack.hashtags, accent = ChromaTeal)
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "Thumbnail Text Hooks",
                                accent = KineYellow,
                                onCopyAll = { copyText("Thumbnail Ideas", ytPack.thumbnailTexts.joinToString(" | ")) }
                            ) {
                                TagChipCloud(tags = ytPack.thumbnailTexts, accent = KineYellow)
                            }
                        }
                    }

                    SeoPlatform.INSTAGRAM -> {
                        item {
                            SeoScoreCard(
                                detail = igPack.score,
                                accent = InstagramAccent,
                                heading = "Instagram Reels SEO Score"
                            )
                        }
                        item {
                            SeoSectionCard(
                                title = "Scroll-Stopping Hooks",
                                accent = InstagramAccent,
                                onCopyAll = { copyText("Reels Hooks", igPack.hooks.joinToString("\n")) }
                            ) {
                                igPack.hooks.forEach { hook ->
                                    CopyableLineRow(
                                        text = hook,
                                        meta = "Line 1",
                                        accent = InstagramAccent,
                                        onCopy = { copyText("Hook", hook) }
                                    )
                                }
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "Full Reels Caption + Hashtags",
                                accent = InstagramAccent,
                                onCopyAll = { copyText("Instagram Caption", igPack.caption) }
                            ) {
                                Text(
                                    text = igPack.caption,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "3-Tier Hashtags (${igPack.allHashtags.size}/30)",
                                accent = InstagramAccent,
                                onCopyAll = { copyText("Instagram Hashtags", igPack.allHashtags.joinToString(" ")) }
                            ) {
                                Text("Broad Reach", style = MaterialTheme.typography.labelSmall, color = KineYellow)
                                Spacer(Modifier.height(4.dp))
                                TagChipCloud(tags = igPack.broadHashtags, accent = KineYellow)
                                Spacer(Modifier.height(8.dp))
                                Text("Niche Focused", style = MaterialTheme.typography.labelSmall, color = ChromaTeal)
                                Spacer(Modifier.height(4.dp))
                                TagChipCloud(tags = igPack.nicheHashtags, accent = ChromaTeal)
                                Spacer(Modifier.height(8.dp))
                                Text("Micro Viral", style = MaterialTheme.typography.labelSmall, color = InstagramAccent)
                                Spacer(Modifier.height(4.dp))
                                TagChipCloud(tags = igPack.microHashtags, accent = InstagramAccent)
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "Alt-Text (Search Boost)",
                                accent = ChromaTeal,
                                onCopyAll = { copyText("Alt Text", igPack.altText) }
                            ) {
                                Text(
                                    text = igPack.altText,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                    }

                    SeoPlatform.FACEBOOK -> {
                        item {
                            SeoScoreCard(
                                detail = fbPack.score,
                                accent = FacebookAccent,
                                heading = "Facebook Video SEO Score"
                            )
                        }
                        item {
                            SeoSectionCard(
                                title = "Post Title",
                                accent = FacebookAccent,
                                onCopyAll = { copyText("Facebook Title", fbPack.postTitle) }
                            ) {
                                Text(
                                    text = fbPack.postTitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "Post Description & Hashtags",
                                accent = FacebookAccent,
                                onCopyAll = { copyText("Facebook Description", fbPack.postDescription) }
                            ) {
                                Text(
                                    text = fbPack.postDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFE2E8F0)
                                )
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "Pinned Comment Prompts",
                                accent = KineYellow,
                                onCopyAll = { copyText("Comment Prompts", fbPack.engagementPrompts.joinToString("\n")) }
                            ) {
                                fbPack.engagementPrompts.forEach { prompt ->
                                    CopyableLineRow(
                                        text = prompt,
                                        meta = "Pin",
                                        accent = KineYellow,
                                        onCopy = { copyText("Comment", prompt) }
                                    )
                                }
                            }
                        }
                        item {
                            SeoSectionCard(
                                title = "Facebook Hashtags",
                                accent = FacebookAccent,
                                onCopyAll = { copyText("Facebook Hashtags", fbPack.hashtags.joinToString(" ")) }
                            ) {
                                TagChipCloud(tags = fbPack.hashtags, accent = FacebookAccent)
                            }
                        }
                    }
                }

                // Master Copy-All button
                item {
                    val masterLabel = "Copy Full ${platform.label} SEO Pack"
                    val masterText = when (platform) {
                        SeoPlatform.YOUTUBE -> "TITLE:\n${ytPack.titles.first()}\n\nDESCRIPTION:\n${ytPack.description}\n\nTAGS:\n${ytPack.tags.joinToString(", ")}"
                        SeoPlatform.INSTAGRAM -> igPack.caption
                        SeoPlatform.FACEBOOK -> "${fbPack.postTitle}\n\n${fbPack.postDescription}"
                    }
                    Button(
                        onClick = { copyText("${platform.label} SEO Pack", masterText) },
                        colors = ButtonDefaults.buttonColors(containerColor = platformAccent),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("seo_copy_all_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(masterLabel, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    }
}

@Composable
private fun SeoScoreCard(
    detail: SeoScoreDetail,
    accent: Color,
    heading: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), StudioCard)
                )
            )
            .border(1.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f))
                        .border(2.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${detail.score}",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        text = heading,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                    Text(
                        text = detail.label,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = accent
                    )
                }
            }
            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
        }
        LinearProgressIndicator(
            progress = { detail.score / 100f },
            color = accent,
            trackColor = StudioBorder,
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(50))
        )
        detail.tips.take(3).forEach { tip ->
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(
                    Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ChromaTeal,
                    modifier = Modifier.size(14.dp).padding(top = 2.dp)
                )
                Text(tip, style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
            }
        }
    }
}

@Composable
private fun SeoSectionCard(
    title: String,
    accent: Color,
    onCopyAll: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StudioCard)
            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Rounded.Tag, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            TextButton(onClick = onCopyAll) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = accent, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("Copy", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }
        content()
    }
}

@Composable
private fun CopyableLineRow(
    text: String,
    meta: String,
    accent: Color,
    onCopy: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(StudioSurface)
            .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
            .clickable(onClick = onCopy)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = Color.White)
            Text(meta, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
        }
        IconButton(onClick = onCopy) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy line", tint = accent, modifier = Modifier.size(16.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TagChipCloud(tags: List<String>, accent: Color) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        tags.forEach { tag ->
            Surface(
                color = accent.copy(alpha = 0.14f),
                shape = RoundedCornerShape(50),
                modifier = Modifier.border(1.dp, accent.copy(alpha = 0.4f), RoundedCornerShape(50))
            ) {
                Text(
                    text = tag,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}
