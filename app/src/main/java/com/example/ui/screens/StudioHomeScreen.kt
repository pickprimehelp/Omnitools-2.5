package com.example.ui.screens

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as lazyRowItems
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Crop169
import androidx.compose.material.icons.rounded.CropPortrait
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.VideoLibrary
import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.runtime.LaunchedEffect
import com.example.util.DailyNotificationManager
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aistudio.omnitools.xkrvp.R
import com.example.ads.TopBannerAd
import com.example.model.AspectRatioMode
import com.example.model.VideoProject
import com.example.model.formatShortDuration
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCoral
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.CinemaCrimsonDark
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.util.AppShareAndRate
import com.example.util.RateAppDialog
import java.io.File

private enum class HomeTab(val label: String, val icon: ImageVector) {
    CREATE("Create", Icons.Rounded.AddCircle),
    ALL_TOOLS("Tools", Icons.Rounded.GridView),
    SEO_TOOLS("SEO", Icons.Rounded.TrendingUp),
    PROJECTS("Projects", Icons.Rounded.Folder)
}

private data class StudioTemplate(
    val id: String,
    val title: String,
    val subtitle: String,
    val ratio: AspectRatioMode,
    val icon: ImageVector,
    val gradientStart: Color,
    val gradientEnd: Color
)

private val studioTemplates = listOf(
    StudioTemplate(
        id = "vlog_16_9",
        title = "Vlog 16:9",
        subtitle = "YouTube HD edit",
        ratio = AspectRatioMode.LANDSCAPE_16_9,
        icon = Icons.Rounded.Videocam,
        gradientStart = Color(0xFF0077B6),
        gradientEnd = Color(0xFF023E8A)
    ),
    StudioTemplate(
        id = "reels_9_16",
        title = "Reels 9:16",
        subtitle = "Shorts & vertical",
        ratio = AspectRatioMode.PORTRAIT_9_16,
        icon = Icons.Rounded.CropPortrait,
        gradientStart = Color(0xFFFF403A),
        gradientEnd = Color(0xFF7B1FA2)
    ),
    StudioTemplate(
        id = "chroma_studio",
        title = "Green Screen",
        subtitle = "Chroma key ready",
        ratio = AspectRatioMode.LANDSCAPE_16_9,
        icon = Icons.Rounded.AutoAwesome,
        gradientStart = Color(0xFF059669),
        gradientEnd = Color(0xFF064E3B)
    ),
    StudioTemplate(
        id = "music_promo",
        title = "Music Beat",
        subtitle = "Fast vertical cut",
        ratio = AspectRatioMode.PORTRAIT_9_16,
        icon = Icons.Rounded.MusicNote,
        gradientStart = Color(0xFFD97706),
        gradientEnd = Color(0xFF7C2D12)
    )
)

@Composable
fun StudioHomeScreen(
    projects: List<VideoProject>,
    onCreateProject: (String, AspectRatioMode) -> Unit,
    onOpenProject: (VideoProject) -> Unit,
    onRenameProject: (String, String) -> Unit,
    onDuplicateProject: (VideoProject) -> Unit,
    onDeleteProject: (String) -> Unit,
    onOpenSeoTools: () -> Unit = {},
    onOpenAllTools: () -> Unit = {}
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(HomeTab.CREATE) }
    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    val notifPermLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { _ -> }

    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !DailyNotificationManager.hasNotificationPermission(context) &&
            !DailyNotificationManager.hasAskedPermissionOnce(context)
        ) {
            DailyNotificationManager.markPermissionAsked(context)
            notifPermLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var draftRatio by remember { mutableStateOf(AspectRatioMode.PORTRAIT_9_16) }
    var draftTitle by remember { mutableStateOf("") }
    var renameTarget by remember { mutableStateOf<VideoProject?>(null) }
    var renameDraft by remember { mutableStateOf("") }

    val filteredProjects = remember(projects, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) projects
        else projects.filter { it.title.contains(q, ignoreCase = true) }
    }

    Scaffold(
        containerColor = StudioBg,
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth().background(StudioSurface)) {
                HorizontalDivider(color = StudioBorder, thickness = 1.dp)
                NavigationBar(
                    containerColor = StudioSurface,
                    tonalElevation = 0.dp,
                    windowInsets = WindowInsets(0, 0, 0, 0)
                ) {
                    HomeTab.entries.forEach { tab ->
                        val selected = activeTab == tab
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                when (tab) {
                                    HomeTab.SEO_TOOLS -> onOpenSeoTools()
                                    HomeTab.ALL_TOOLS -> onOpenAllTools()
                                    else -> activeTab = tab
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = tab.icon,
                                    contentDescription = tab.label,
                                    modifier = Modifier.size(22.dp)
                                )
                            },
                            label = {
                                Text(
                                    text = if (tab == HomeTab.PROJECTS && projects.isNotEmpty()) {
                                        "${tab.label} (${projects.size})"
                                    } else tab.label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    maxLines = 1
                                )
                            },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = KineYellow,
                                selectedTextColor = KineYellow,
                                unselectedIconColor = StudioTextSecondary,
                                unselectedTextColor = StudioTextSecondary,
                                indicatorColor = CinemaCrimson.copy(alpha = 0.22f)
                            ),
                            modifier = Modifier.testTag("home_tab_${tab.name.lowercase()}")
                        )
                    }
                }
                HorizontalDivider(color = StudioBorder, thickness = 1.dp)
                TopBannerAd()
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Brand Header
                item(span = { GridItemSpan(2) }) {
                    StudioHomeHeader(
                        onQuickCreate = {
                            draftRatio = AspectRatioMode.LANDSCAPE_16_9
                            draftTitle = "Project ${projects.size + 1}"
                            showCreateDialog = true
                        },
                        onShareApp = { AppShareAndRate.shareApp(context) },
                        onRateApp = { showRateDialog = true },
                        showCreateButton = activeTab == HomeTab.PROJECTS
                    )
                }

                if (activeTab == HomeTab.CREATE) {
                    // Iconic Glowing "Create New" Hero Card
                    item(span = { GridItemSpan(2) }) {
                        CreateNewHeroCard(
                            onClick = {
                                draftRatio = AspectRatioMode.LANDSCAPE_16_9
                                draftTitle = "Project ${projects.size + 1}"
                                showCreateDialog = true
                            }
                        )
                    }

                    // Quick Ratio Launchers (16:9 YouTube & 9:16 Reels)
                    item {
                        RatioPosterLauncher(
                            mode = AspectRatioMode.LANDSCAPE_16_9,
                            accent = ChromaTeal,
                            onClick = { onCreateProject("YouTube ${projects.size + 1}", AspectRatioMode.LANDSCAPE_16_9) },
                            modifier = Modifier.testTag("quick_create_16_9")
                        )
                    }
                    item {
                        RatioPosterLauncher(
                            mode = AspectRatioMode.PORTRAIT_9_16,
                            accent = KineYellow,
                            onClick = { onCreateProject("Reels ${projects.size + 1}", AspectRatioMode.PORTRAIT_9_16) },
                            modifier = Modifier.testTag("quick_create_9_16")
                        )
                    }

                    // Dedicated SEO Tools Launcher Button (YouTube • Instagram • Facebook)
                    item(span = { GridItemSpan(2) }) {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF991B1B),
                                            Color(0xFF701A75),
                                            Color(0xFF1E3A8A)
                                        )
                                    )
                                )
                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenSeoTools)
                                .testTag("home_seo_tools_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.TrendingUp,
                                            contentDescription = "SEO Tools",
                                            tint = KineYellow,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "SEO Tools Studio",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "YouTube • Instagram • Facebook Titles, Tags & Hashtags",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Open SEO Tools",
                                    tint = KineYellow,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Restored All Tools Hub Launcher Button (12 Everyday OmniTools Utilities)
                    item(span = { GridItemSpan(2) }) {
                        Surface(
                            color = Color.Transparent,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFF0F766E),
                                            Color(0xFF0F4C5C),
                                            Color(0xFF1E293B)
                                        )
                                    )
                                )
                                .border(1.dp, ChromaTeal.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                .clickable(onClick = onOpenAllTools)
                                .testTag("home_all_tools_button")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(42.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GridView,
                                            contentDescription = "All Tools",
                                            tint = ChromaTeal,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "All Tools Hub (129 Offline Tools)",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Wedding Card • Invoice • Resume • PDF • GST & More",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.85f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Open All Tools",
                                    tint = ChromaTeal,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Quick-Start Templates Strip
                    item(span = { GridItemSpan(2) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Quick Templates",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = StudioTextPrimary
                                )
                                Text(
                                    text = "1-tap start",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = KineYellow
                                )
                            }
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                contentPadding = PaddingValues(vertical = 2.dp)
                            ) {
                                lazyRowItems(studioTemplates, key = { it.id }) { template ->
                                    TemplateCard(
                                        template = template,
                                        onClick = {
                                            onCreateProject(
                                                "${template.title} ${projects.size + 1}",
                                                template.ratio
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Recent Projects Preview
                    item(span = { GridItemSpan(2) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Projects",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = StudioTextPrimary
                            )
                            if (projects.isNotEmpty()) {
                                TextButton(
                                    onClick = { activeTab = HomeTab.PROJECTS },
                                    modifier = Modifier.testTag("see_all_projects_button")
                                ) {
                                    Text(
                                        text = "See All (${projects.size})",
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = KineYellow
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = null,
                                        tint = KineYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = "0 saved",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = StudioTextSecondary
                                )
                            }
                        }
                    }

                    if (projects.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            EmptyProjectsCard(
                                title = stringResource(R.string.no_projects_title),
                                hint = stringResource(R.string.no_projects_hint)
                            )
                        }
                    } else {
                        items(projects.take(4), key = { it.id }) { project ->
                            ProjectPosterCard(
                                project = project,
                                onOpen = { onOpenProject(project) },
                                onRename = {
                                    renameTarget = project
                                    renameDraft = project.title
                                },
                                onDuplicate = { onDuplicateProject(project) },
                                onDelete = { onDeleteProject(project.id) }
                            )
                        }
                    }

                    // Share App & Rate Us Cards
                    item {
                        Surface(
                            color = StudioCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, ChromaTeal.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                .clickable { AppShareAndRate.shareApp(context) }
                                .testTag("home_share_app_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share App",
                                    tint = ChromaTeal,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Share App",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                    item {
                        Surface(
                            color = StudioCard,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, KineYellow.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                .clickable { showRateDialog = true }
                                .testTag("home_rate_app_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Rate App",
                                    tint = KineYellow,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Rate Us",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                } else {
                    // PROJECTS TAB — Search bar + full grid
                    item(span = { GridItemSpan(2) }) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search projects...", color = StudioTextSecondary) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = StudioTextSecondary)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { searchQuery = "" }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = StudioTextSecondary)
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = KineYellow,
                                unfocusedBorderColor = StudioBorder,
                                focusedContainerColor = StudioPanel,
                                unfocusedContainerColor = StudioPanel,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("projects_search_input")
                        )
                    }

                    if (filteredProjects.isEmpty()) {
                        item(span = { GridItemSpan(2) }) {
                            if (projects.isEmpty()) {
                                EmptyProjectsCard(
                                    title = stringResource(R.string.no_projects_title),
                                    hint = stringResource(R.string.no_projects_hint)
                                )
                            } else {
                                EmptyProjectsCard(
                                    title = "No matching projects",
                                    hint = "Try a different search term or create a new project."
                                )
                            }
                        }
                    } else {
                        items(filteredProjects, key = { it.id }) { project ->
                            ProjectPosterCard(
                                project = project,
                                onOpen = { onOpenProject(project) },
                                onRename = {
                                    renameTarget = project
                                    renameDraft = project.title
                                },
                                onDuplicate = { onDuplicateProject(project) },
                                onDelete = { onDeleteProject(project.id) }
                            )
                        }
                    }
                }

                item(span = { GridItemSpan(2) }) { Spacer(Modifier.height(10.dp)) }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            containerColor = StudioPanel,
            title = { Text("Create New Project", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = draftTitle,
                        onValueChange = { draftTitle = it },
                        label = { Text("Project Name") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CinemaCrimson,
                            unfocusedBorderColor = StudioBorder,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Aspect Ratio", style = MaterialTheme.typography.labelMedium, color = StudioTextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        AspectRatioMode.entries.forEach { mode ->
                            val selected = draftRatio == mode
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) CinemaCrimson.copy(alpha = 0.2f) else StudioCard)
                                    .border(if (selected) 2.dp else 1.dp, if (selected) KineYellow else StudioBorder, RoundedCornerShape(12.dp))
                                    .clickable { draftRatio = mode }
                                    .padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = if (mode == AspectRatioMode.PORTRAIT_9_16) Icons.Rounded.CropPortrait else Icons.Rounded.Crop169,
                                    contentDescription = mode.label,
                                    tint = if (selected) KineYellow else StudioTextSecondary
                                )
                                Spacer(Modifier.height(4.dp))
                                Text(mode.label, color = Color.White, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (mode == AspectRatioMode.PORTRAIT_9_16) "Reels/Shorts" else "YouTube",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioTextSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showCreateDialog = false
                        onCreateProject(draftTitle.ifBlank { "Studio Project" }, draftRatio)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson)
                ) {
                    Text("Create", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancel", color = StudioTextSecondary)
                }
            }
        )
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = StudioPanel,
            title = { Text("Rename Project", color = Color.White, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    label = { Text("Project Name") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = KineYellow,
                        unfocusedBorderColor = StudioBorder,
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("rename_project_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = renameDraft.trim()
                        if (trimmed.isNotEmpty()) {
                            onRenameProject(target.id, trimmed)
                        }
                        renameTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                    modifier = Modifier.testTag("rename_project_save_button")
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) {
                    Text("Cancel", color = StudioTextSecondary)
                }
            }
        )
    }

    if (showRateDialog) {
        RateAppDialog(
            onDismiss = { showRateDialog = false },
            onRateOnPlayStore = { AppShareAndRate.openPlayStoreRating(context) }
        )
    }
}

@Composable
private fun StudioHomeHeader(
    onQuickCreate: () -> Unit,
    onShareApp: () -> Unit,
    onRateApp: () -> Unit,
    showCreateButton: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.yt_editor_logo),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(46.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp), ambientColor = CinemaCrimson, spotColor = CinemaCrimson)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.5.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = StudioTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "YT Shorts • 16:9 • Chroma • SEO",
                    style = MaterialTheme.typography.labelSmall,
                    color = KineYellow,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (showCreateButton) {
            Button(
                onClick = onQuickCreate,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier.testTag("projects_new_button")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("New", fontWeight = FontWeight.Bold)
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onShareApp,
                    modifier = Modifier.testTag("header_share_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = "Share App",
                        tint = ChromaTeal,
                        modifier = Modifier.size(21.dp)
                    )
                }
                IconButton(
                    onClick = onRateApp,
                    modifier = Modifier.testTag("header_rate_app_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Rate App",
                        tint = KineYellow,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CreateNewHeroCard(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(22.dp), ambientColor = CinemaCrimson, spotColor = CinemaCrimson)
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(listOf(Color(0xFFFF403A), Color(0xFFC81D25), Color(0xFF2A1416)))
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(20.dp)
            .testTag("create_new_project_button")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Create New",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Media Wheel • Keyframes • Blending • Chroma Key • HD Export",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.88f)
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.22f))
                    .border(2.dp, Color.White.copy(alpha = 0.78f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Create new project", tint = Color.White, modifier = Modifier.size(34.dp))
            }
        }
    }
}

@Composable
private fun TemplateCard(
    template: StudioTemplate,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .width(142.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.linearGradient(listOf(template.gradientStart, template.gradientEnd))
            )
            .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("template_${template.id}")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(template.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
            }
            Surface(
                color = Color.Black.copy(alpha = 0.45f),
                shape = RoundedCornerShape(6.dp)
            ) {
                Text(
                    text = template.ratio.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = KineYellow,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = template.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = template.subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.82f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun EmptyProjectsCard(
    title: String,
    hint: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(StudioPanel)
            .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
            .padding(28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(Icons.Rounded.VideoLibrary, contentDescription = null, tint = StudioTextSecondary, modifier = Modifier.size(36.dp))
        Spacer(Modifier.height(10.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
        Spacer(Modifier.height(4.dp))
        Text(hint, style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
    }
}

@Composable
private fun RatioPosterLauncher(
    mode: AspectRatioMode,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioPanel)
            .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (mode == AspectRatioMode.PORTRAIT_9_16) Icons.Rounded.CropPortrait else Icons.Rounded.Crop169,
            contentDescription = mode.label,
            tint = accent,
            modifier = Modifier.size(26.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(mode.label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold), color = Color.White)
            Text(
                text = if (mode == AspectRatioMode.PORTRAIT_9_16) "Reels / Shorts" else "YouTube / HD",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = StudioTextSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ProjectPosterCard(
    project: VideoProject,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val thumbBitmap = remember(project.thumbnailPath) {
        val path = project.thumbnailPath
        if (!path.isNullOrBlank() && File(path).exists()) {
            runCatching { BitmapFactory.decodeFile(path) }.getOrNull()
        } else null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(StudioPanel)
            .border(1.dp, StudioBorder, RoundedCornerShape(14.dp))
            .clickable(onClick = onOpen)
            .testTag("project_card_${project.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1.45f)
                .background(StudioCard),
            contentAlignment = Alignment.Center
        ) {
            if (thumbBitmap != null) {
                Image(
                    bitmap = thumbBitmap.asImageBitmap(),
                    contentDescription = project.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Rounded.MovieCreation, contentDescription = null, tint = StudioTextSecondary, modifier = Modifier.size(28.dp))
            }

            Surface(
                color = Color.Black.copy(alpha = 0.72f),
                shape = RoundedCornerShape(5.dp),
                modifier = Modifier.align(Alignment.TopStart).padding(6.dp)
            ) {
                Text(
                    text = project.aspectRatio.label,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.Bold),
                    color = KineYellow,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }

            Surface(
                color = KineYellow,
                shape = RoundedCornerShape(5.dp),
                modifier = Modifier.align(Alignment.BottomEnd).padding(6.dp)
            ) {
                Text(
                    text = formatShortDuration(project.totalDurationMs),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, fontWeight = FontWeight.ExtraBold),
                    color = Color.Black,
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 2.dp, top = 2.dp, bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = project.title,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${project.mainClips.size} clip${if (project.mainClips.size == 1) "" else "s"}",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = StudioTextSecondary,
                    maxLines = 1
                )
            }
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.testTag("project_menu_${project.id}")
                ) {
                    Icon(
                        Icons.Rounded.MoreVert,
                        contentDescription = "Project options",
                        tint = StudioTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = StudioCard
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename", color = Color.White) },
                        leadingIcon = { Icon(Icons.Rounded.Edit, contentDescription = null, tint = KineYellow) },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplicate", color = Color.White) },
                        leadingIcon = { Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = ChromaTeal) },
                        onClick = {
                            menuExpanded = false
                            onDuplicate()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = CinemaCoral) },
                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = CinemaCoral) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}
