package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Web
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.omnitools.xkrvp.R
import com.example.ads.AdManager
import com.example.ads.findActivity
import com.example.model.ToolCategory
import com.example.model.ToolItem
import com.example.model.ToolRegistry
import com.example.notifications.DailyReminderScheduler
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.RoseAccent
import com.example.ui.theme.VioletSecondary
import com.example.util.UsageTracker

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    isDarkTheme: Boolean = false,
    onToggleTheme: () -> Unit = {},
    onSelectTool: (String) -> Unit
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    var searchQuery by remember { mutableStateOf("") }
    var isSearchVisible by remember { mutableStateOf(false) }
    var selectedCategory by remember { mutableStateOf(ToolCategory.ALL) }
    var showFavoritesOnly by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var userRating by remember { mutableIntStateOf(5) }

    var favoriteIds by remember { mutableStateOf(UsageTracker.getFavoriteToolIds(context)) }
    val recentIds = remember { UsageTracker.getRecentToolIds(context) }
    val streakCount = remember { UsageTracker.getStreak(context) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            DailyReminderScheduler.scheduleDaily(context, forceReplace = true)
            Toast.makeText(context, "Daily smart reminders activated!", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        DailyReminderScheduler.scheduleDaily(context, forceReplace = false)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !DailyReminderScheduler.hasNotificationPermission(context) &&
            !DailyReminderScheduler.wasPermissionAsked(context)
        ) {
            DailyReminderScheduler.markPermissionAsked(context)
            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val navigateWithAd: (String) -> Unit = { toolId ->
        if (activity != null) {
            AdManager.showInterstitialIfReady(activity, forceShow = false) {
                onSelectTool(toolId)
            }
        } else {
            onSelectTool(toolId)
        }
    }

    val allTools = ToolRegistry.allTools
    val toolMap = remember(allTools) { allTools.associateBy { it.id } }
    val recentTools = remember(recentIds, toolMap) { recentIds.mapNotNull { toolMap[it] } }
    val featuredTools = remember(allTools) { allTools.filter { it.isFeatured } }

    val dailyGame = remember(allTools) {
        val games = allTools.filter { it.category == ToolCategory.MIND_GAMES }
        if (games.isNotEmpty()) games[UsageTracker.getDailySeed() % games.size] else allTools.first()
    }
    val dailyStudio = remember(allTools) {
        val picks = allTools.filter {
            it.category == ToolCategory.ART_STUDIO ||
                it.category == ToolCategory.WEB_DEV ||
                it.id == "resume_maker"
        }
        if (picks.isNotEmpty()) picks[UsageTracker.getDailySeed() % picks.size] else allTools.first()
    }

    val filteredTools = remember(searchQuery, selectedCategory, showFavoritesOnly, favoriteIds) {
        allTools.filter { tool ->
            val matchesFav = !showFavoritesOnly || tool.id in favoriteIds
            val matchesCategory = showFavoritesOnly || selectedCategory == ToolCategory.ALL || tool.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                tool.title.contains(searchQuery, ignoreCase = true) ||
                tool.description.contains(searchQuery, ignoreCase = true)
            matchesFav && matchesCategory && matchesQuery
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    if (isSearchVisible) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search ${allTools.size}+ studios & games...", fontSize = 13.sp) },
                            singleLine = true,
                            trailingIcon = {
                                IconButton(onClick = {
                                    searchQuery = ""
                                    isSearchVisible = false
                                }) {
                                    Icon(Icons.Default.Close, contentDescription = "Close Search", modifier = Modifier.size(18.dp))
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("search_tools_input")
                        )
                    } else {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.omnitools_logo),
                                contentDescription = "OmniTools App Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "OmniTools",
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    fontFamily = PlusJakartaSansFamily,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "STUDIO • WEB • GAMES",
                                    color = MaterialTheme.colorScheme.primary,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                },
                actions = {
                    if (!isSearchVisible) {
                        IconButton(onClick = { isSearchVisible = true }, modifier = Modifier.testTag("search_button")) {
                            Icon(Icons.Default.Search, contentDescription = "Search Tools")
                        }
                    }
                    IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("theme_toggle_button")) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = if (isDarkTheme) "Switch to Light Theme" else "Switch to Dark Theme",
                            tint = if (isDarkTheme) GoldAccent else MaterialTheme.colorScheme.primary
                        )
                    }
                    IconButton(onClick = { showRatingDialog = true }, modifier = Modifier.testTag("rate_app_button")) {
                        Icon(Icons.Default.Star, contentDescription = "Rate App", tint = GoldAccent)
                    }
                    IconButton(onClick = { showInfoDialog = true }, modifier = Modifier.testTag("about_button")) {
                        Icon(Icons.Default.Info, contentDescription = "About, Share & Privacy")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (searchQuery.isBlank() && !showFavoritesOnly) {
                item {
                    StudioHeroBanner(
                        toolCount = allTools.size,
                        streakCount = streakCount,
                        onQuickLaunch = navigateWithAd
                    )
                }

                // 3 Flagship New Lab Portals
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PortalCard(
                            label = "Art Studio",
                            sub = "Neon • Mandala",
                            icon = Icons.Default.Palette,
                            color = Color(0xFFEC4899),
                            onClick = {
                                showFavoritesOnly = false
                                selectedCategory = ToolCategory.ART_STUDIO
                            },
                            modifier = Modifier.weight(1f)
                        )
                        PortalCard(
                            label = "Web Lab",
                            sub = "HTML • Portfolio",
                            icon = Icons.Default.Web,
                            color = Color(0xFF0EA5E9),
                            onClick = {
                                showFavoritesOnly = false
                                selectedCategory = ToolCategory.WEB_DEV
                            },
                            modifier = Modifier.weight(1f)
                        )
                        PortalCard(
                            label = "Mind Games",
                            sub = "2048 • Quiz",
                            icon = Icons.Default.Psychology,
                            color = Color(0xFFF59E0B),
                            onClick = {
                                showFavoritesOnly = false
                                selectedCategory = ToolCategory.MIND_GAMES
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Daily Challenge & Studio Pick Spotlight
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(title = "Today's Daily Picks", actionText = "Refreshes daily")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            DailySpotlightCard(
                                tag = "DAILY CHALLENGE",
                                tool = dailyGame,
                                gradient = listOf(Color(0xFF92400E), Color(0xFFF59E0B)),
                                onClick = { navigateWithAd(dailyGame.id) },
                                modifier = Modifier.weight(1f)
                            )
                            DailySpotlightCard(
                                tag = "STUDIO PICK",
                                tool = dailyStudio,
                                gradient = listOf(Color(0xFF1E3A8A), Color(0xFF06B6D4)),
                                onClick = { navigateWithAd(dailyStudio.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Recently Used Strip
                if (recentTools.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(title = "Jump Back In", actionText = "Recent")
                            LazyRow(
                                contentPadding = PaddingValues(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(recentTools, key = { "recent_${it.id}" }) { tool ->
                                    RecentToolPill(tool = tool, onClick = { navigateWithAd(tool.id) })
                                }
                            }
                        }
                    }
                }

                // Featured Studios Carousel
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionHeader(title = "Featured Studios", actionText = "Swipe →")
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(featuredTools, key = { it.id }) { tool ->
                                FeaturedToolCard(tool = tool, onClick = { navigateWithAd(tool.id) })
                            }
                        }
                    }
                }
            }

            // Category + Saved Filter Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FilterChip(
                            selected = showFavoritesOnly,
                            onClick = { showFavoritesOnly = !showFavoritesOnly },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (showFavoritesOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = "Saved (${favoriteIds.size})",
                                    fontSize = 12.sp,
                                    fontWeight = if (showFavoritesOnly) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RoseAccent.copy(alpha = 0.16f),
                                selectedLabelColor = RoseAccent
                            ),
                            modifier = Modifier.testTag("category_saved")
                        )
                    }
                    items(ToolCategory.entries) { category ->
                        val count = if (category == ToolCategory.ALL) {
                            allTools.size
                        } else {
                            allTools.count { it.category == category }
                        }
                        val isSelected = !showFavoritesOnly && selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                showFavoritesOnly = false
                                selectedCategory = category
                            },
                            label = {
                                Text(
                                    text = "${category.title} ($count)",
                                    fontSize = 12.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = category.badgeColor.copy(alpha = 0.16f),
                                selectedLabelColor = category.badgeColor
                            ),
                            modifier = Modifier.testTag("category_${category.name.lowercase()}")
                        )
                    }
                }
            }

            // Section Title + Tool Count
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> "Search Results"
                            showFavoritesOnly -> "Saved Favorites"
                            else -> selectedCategory.title
                        },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = "${filteredTools.size} Tools",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            if (filteredTools.isEmpty()) {
                item {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                if (showFavoritesOnly) Icons.Default.BookmarkBorder else Icons.Default.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                if (showFavoritesOnly) "No Saved Tools Yet" else "No matching tools",
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                if (showFavoritesOnly) "Tap the bookmark icon on any tool card to pin it here for 1-tap access." else "Try another keyword like 'Resume', 'HTML', '2048' or 'Art'.",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(filteredTools.chunked(2)) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { tool ->
                            ToolCard(
                                tool = tool,
                                isFavorite = tool.id in favoriteIds,
                                onToggleFavorite = {
                                    favoriteIds = UsageTracker.toggleFavorite(context, tool.id)
                                },
                                onClick = { navigateWithAd(tool.id) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Rating & Share CTA
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.2.dp, GoldAccent.copy(alpha = 0.45f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text("Enjoying OmniTools Studio?", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "A 5-star Play Store rating helps us keep all ${allTools.size}+ art studios, web builders, mind games & pro tools free.",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { openPlayStoreRating(context) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = GoldAccent),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Rate 5★", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { shareApp(context) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Share App", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRatingDialog) {
        AlertDialog(
            onDismissRequest = { showRatingDialog = false },
            title = { Text("Rate OmniTools Studio", fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    Text("How has your experience been?", fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { userRating = star }) {
                                Icon(
                                    Icons.Default.Star,
                                    contentDescription = "$star stars",
                                    tint = if (star <= userRating) GoldAccent else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showRatingDialog = false
                        openPlayStoreRating(context)
                    },
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Review on Play Store", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showRatingDialog = false }) { Text("Later") }
            }
        )
    }

    if (showInfoDialog) {
        AlertDialog(
            onDismissRequest = { showInfoDialog = false },
            title = { Text("About OmniTools Studio", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "OmniTools Studio brings ${allTools.size}+ pro Art Designer tools, HTML-to-Web builders, Mind Games, Quiz Creators, Resume Maker, GST invoicing, image editing, PDF & daily utilities offline on your device.",
                        fontSize = 14.sp
                    )
                    Button(
                        onClick = {
                            showInfoDialog = false
                            shareApp(context)
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Share OmniTools")
                    }
                    OutlinedButton(
                        onClick = {
                            showInfoDialog = false
                            showPrivacyDialog = true
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Privacy Policy")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfoDialog = false }) { Text("Close") }
            }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy Policy", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "All artwork, HTML/Web previews, resumes, card designs, photo edits, PDF conversions, invoices, games, and scores are processed and saved locally on your device. " +
                        "HTML previews run inside an offline sandbox with file access disabled. Microphone permission is only requested inside audio tools. Google AdMob displays ads responsibly to keep all tools free.",
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String, actionText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            fontSize = 16.5.sp,
            fontWeight = FontWeight.ExtraBold,
            fontFamily = PlusJakartaSansFamily
        )
        Text(
            text = actionText,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun StudioHeroBanner(
    toolCount: Int,
    streakCount: Int,
    onQuickLaunch: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        shape = RoundedCornerShape(26.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF0F172A), Color(0xFF4338CA), Color(0xFFBE185D))
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color(0xFFFEF3C7).copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, GoldAccent.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = "Daily Streak",
                                tint = GoldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = "DAY $streakCount STREAK",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }
                    Surface(color = GoldAccent, shape = RoundedCornerShape(99.dp)) {
                        Text(
                            text = "$toolCount TOOLS",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            color = Color(0xFF1E1B4B),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = "Art, Web, Mind Games & Pro Studios",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = PlayfairDisplayFamily,
                    lineHeight = 29.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Sketch neon mandalas, code live HTML websites, play brain games, or craft resumes & GST bills — all offline.",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 12.5.sp,
                    lineHeight = 18.sp
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { HeroQuickChip("Art Studio", Icons.Default.Palette) { onQuickLaunch("pro_sketch_studio") } }
                    item { HeroQuickChip("HTML Web", Icons.Default.Web) { onQuickLaunch("html_web_studio") } }
                    item { HeroQuickChip("2048 Game", Icons.Default.SportsEsports) { onQuickLaunch("sliding_puzzle_2048") } }
                    item { HeroQuickChip("Quiz Maker", Icons.Default.Quiz) { onQuickLaunch("quiz_game_creator") } }
                    item { HeroQuickChip("Resume", Icons.Default.ContactPage) { onQuickLaunch("resume_maker") } }
                    item { HeroQuickChip("Wedding Card", Icons.Default.Favorite) { onQuickLaunch("wedding_card") } }
                    item { HeroQuickChip("GST Invoice", Icons.Default.Receipt) { onQuickLaunch("invoice_maker") } }
                }
            }
        }
    }
}

@Composable
private fun HeroQuickChip(label: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun PortalCard(
    label: String,
    sub: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.14f)),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Text(label, fontWeight = FontWeight.ExtraBold, fontSize = 12.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(sub, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun DailySpotlightCard(
    tag: String,
    tool: ToolItem,
    gradient: List<Color>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.linearGradient(gradient))
                .padding(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = tag,
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.7.sp
                )
                Icon(tool.icon, contentDescription = tool.title, tint = Color.White, modifier = Modifier.size(24.dp))
                Text(
                    text = tool.title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Open Now", color = Color.White.copy(alpha = 0.9f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
        }
    }
}

@Composable
private fun RecentToolPill(tool: ToolItem, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, tool.accentColor.copy(alpha = 0.35f)),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(tool.icon, contentDescription = null, tint = tool.accentColor, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(7.dp))
            Text(tool.title, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        }
    }
}

@Composable
fun FeaturedToolCard(tool: ToolItem, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(214.dp)
            .clickable(onClick = onClick)
            .testTag("featured_tool_${tool.id}"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, tool.accentColor.copy(alpha = 0.35f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .background(Brush.horizontalGradient(listOf(tool.accentColor, tool.accentColor.copy(alpha = 0.45f))))
            )
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tool.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(tool.icon, contentDescription = tool.title, tint = tool.accentColor, modifier = Modifier.size(22.dp))
                    }
                    if (tool.isPopular) {
                        Surface(color = RoseAccent, shape = RoundedCornerShape(6.dp)) {
                            Text(
                                text = "PRO",
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                color = Color.White,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(tool.title, fontWeight = FontWeight.Bold, fontSize = 14.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    tool.description,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        tool.category.title,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = tool.accentColor,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = tool.accentColor,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ToolCard(
    tool: ToolItem,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("tool_card_${tool.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(tool.accentColor.copy(alpha = 0.72f))
            )
            Column(modifier = Modifier.padding(start = 12.dp, end = 4.dp, top = 6.dp, bottom = 12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tool.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(tool.icon, contentDescription = tool.title, tint = tool.accentColor, modifier = Modifier.size(21.dp))
                    }
                    IconButton(onClick = onToggleFavorite) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = if (isFavorite) "Remove from saved" else "Save tool",
                            tint = if (isFavorite) GoldAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    tool.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    tool.description,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 14.sp,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = tool.accentColor.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = if (tool.isPopular) "TOP" else tool.category.title.substringBefore(" "),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            color = tool.accentColor,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

private fun openPlayStoreRating(context: Context) {
    val packageName = context.packageName
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$packageName")))
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$packageName")))
        } catch (_: Exception) {
        }
    }
}

private fun shareApp(context: Context) {
    val packageName = context.packageName
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "OmniTools Studio - ${ToolRegistry.allTools.size}+ Studios, Web & Mind Games")
        putExtra(
            Intent.EXTRA_TEXT,
            "Check out OmniTools Studio! ${ToolRegistry.allTools.size}+ offline tools for Art Design, HTML Web Builder, Mind Games, Resumes, Wedding Cards & GST Bills:\nhttps://play.google.com/store/apps/details?id=$packageName"
        )
    }
    try {
        context.startActivity(Intent.createChooser(shareIntent, "Share OmniTools via"))
    } catch (_: Exception) {
    }
}
