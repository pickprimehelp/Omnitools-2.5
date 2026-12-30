package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items as lazyItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ColorLens
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.TopBannerAd
import com.example.tools.ToolCategory
import com.example.tools.ToolDefinition
import com.example.tools.ToolsCatalog
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary

private fun iconForTool(tool: ToolDefinition): ImageVector = when {
    tool.id == "wedding_card" -> Icons.Rounded.Favorite
    tool.id == "invoice_maker" || tool.id == "quotation_maker" -> Icons.AutoMirrored.Rounded.ReceiptLong
    tool.id == "resume_maker" || tool.id == "biodata_maker" -> Icons.Rounded.Description
    tool.id == "business_card" || tool.id == "id_card_maker" -> Icons.Rounded.Badge
    tool.id == "greeting_card" || tool.id == "invitation_card" -> Icons.Rounded.CardGiftcard
    tool.id == "certificate_maker" -> Icons.Rounded.AutoAwesome
    tool.category == ToolCategory.PDF -> Icons.Rounded.PictureAsPdf
    tool.category == ToolCategory.FINANCE -> Icons.Rounded.AccountBalance
    tool.category == ToolCategory.EVERYDAY -> Icons.Rounded.Calculate
    tool.category == ToolCategory.HEALTH -> Icons.Rounded.FitnessCenter
    tool.category == ToolCategory.CONVERTERS -> Icons.Rounded.Straighten
    tool.category == ToolCategory.TEXT -> Icons.Rounded.TextFields
    tool.category == ToolCategory.DEVELOPER -> Icons.Rounded.Code
    tool.category == ToolCategory.IMAGE_COLOR -> if (tool.id.startsWith("photo_")) Icons.Rounded.Image else Icons.Rounded.ColorLens
    else -> Icons.Rounded.Timer
}

@Composable
fun UtilityToolsScreen(
    onBack: () -> Unit
) {
    var activeTool by remember { mutableStateOf<ToolDefinition?>(null) }
    var selectedCategory by remember { mutableStateOf<ToolCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    BackHandler {
        if (activeTool != null) activeTool = null else onBack()
    }

    val featuredTools = remember { ToolsCatalog.allTools.filter { it.featured } }
    val filteredTools = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim()
        ToolsCatalog.allTools.filter { tool ->
            val catOk = selectedCategory == null || tool.category == selectedCategory
            val qOk = q.isEmpty() ||
                tool.title.contains(q, ignoreCase = true) ||
                tool.subtitle.contains(q, ignoreCase = true) ||
                tool.category.label.contains(q, ignoreCase = true)
            catOk && qOk
        }
    }

    Scaffold(
        containerColor = StudioBg,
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
                .padding(innerPadding)
                .statusBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(StudioSurface)
                        .padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        IconButton(
                            onClick = { if (activeTool != null) activeTool = null else onBack() },
                            modifier = Modifier.testTag("all_tools_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = KineYellow
                            )
                        }
                        Column {
                            Text(
                                text = activeTool?.title ?: "All Tools Hub",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                color = StudioTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeTool?.subtitle ?: "OmniTools Suite • Wedding Card, Invoice, Resume & PDF",
                                style = MaterialTheme.typography.labelSmall,
                                color = StudioTextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Surface(
                        color = ChromaTeal.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .border(1.dp, ChromaTeal.copy(alpha = 0.45f), RoundedCornerShape(50))
                    ) {
                        Text(
                            text = if (activeTool == null) "${ToolsCatalog.allTools.size} Tools" else "Offline",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = ChromaTeal,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                HorizontalDivider(color = StudioBorder)

                val current = activeTool
                if (current == null) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Featured Makers Banner
                        item(span = { GridItemSpan(2) }) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Popular Makers & PDF Suite",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = KineYellow
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    lazyItems(featuredTools, key = { "feat_${it.id}" }) { feat ->
                                        val grad = when (feat.id) {
                                            "wedding_card" -> listOf(Color(0xFF9D174D), Color(0xFF4C0519))
                                            "invoice_maker" -> listOf(Color(0xFF1E3A8A), Color(0xFF0F172A))
                                            "resume_maker" -> listOf(Color(0xFF065F46), Color(0xFF022C22))
                                            "gst_discount" -> listOf(Color(0xFFC2410C), Color(0xFF431407))
                                            else -> listOf(Color(0xFF991B1B), Color(0xFF3F0D12))
                                        }
                                        Surface(
                                            color = Color.Transparent,
                                            shape = RoundedCornerShape(16.dp),
                                            modifier = Modifier
                                                .width(156.dp)
                                                .clip(RoundedCornerShape(16.dp))
                                                .background(Brush.linearGradient(grad))
                                                .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                                                .clickable { activeTool = feat }
                                                .testTag("featured_tool_${feat.id}")
                                        ) {
                                            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Icon(iconForTool(feat), contentDescription = feat.title, tint = KineYellow, modifier = Modifier.size(26.dp))
                                                Text(feat.title, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(feat.subtitle, color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Search Bar
                        item(span = { GridItemSpan(2) }) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text("Search 129 offline tools (wedding, pdf, bmi...)", color = StudioTextSecondary) },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = StudioTextSecondary) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { searchQuery = "" }) {
                                            Icon(Icons.Rounded.Close, contentDescription = "Clear", tint = StudioTextSecondary)
                                        }
                                    }
                                },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ChromaTeal,
                                    unfocusedBorderColor = StudioBorder,
                                    focusedTextColor = StudioTextPrimary,
                                    unfocusedTextColor = StudioTextPrimary
                                ),
                                modifier = Modifier.fillMaxWidth().testTag("all_tools_search")
                            )
                        }

                        // Category Filter Strip
                        item(span = { GridItemSpan(2) }) {
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null },
                                    label = { Text("All (${ToolsCatalog.allTools.size})") },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = KineYellow.copy(alpha = 0.22f),
                                        selectedLabelColor = KineYellow
                                    )
                                )
                                ToolCategory.entries.forEach { cat ->
                                    val count = ToolsCatalog.allTools.count { it.category == cat }
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                                        label = { Text("${cat.shortLabel} ($count)") },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = cat.accent.copy(alpha = 0.25f),
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }

                        // Grid Count Label
                        item(span = { GridItemSpan(2) }) {
                            Text(
                                text = "Showing ${filteredTools.size} offline tools",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = StudioTextSecondary
                            )
                        }

                        // Tool Cards
                        items(filteredTools, key = { it.id }) { tool ->
                            val accent = tool.category.accent
                            Surface(
                                color = StudioCard,
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, accent.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                                    .clickable { activeTool = tool }
                                    .testTag("tool_card_${tool.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(tool.category.badgeBg)
                                                .border(1.dp, accent.copy(alpha = 0.45f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = iconForTool(tool),
                                                contentDescription = tool.title,
                                                tint = accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Text(
                                            text = tool.category.shortLabel,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = accent
                                        )
                                    }
                                    Text(
                                        text = tool.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                        color = StudioTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = tool.subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                        color = StudioTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize().padding(14.dp)) {
                        ToolDetailRouter(current)
                    }
                }
            }
        }
    }
}

@Composable
private fun ToolDetailRouter(tool: ToolDefinition) {
    when {
        tool.id == "wedding_card" -> WeddingCardMakerView()
        tool.id == "invoice_maker" -> InvoiceMakerView(heading = "INVOICE")
        tool.id == "quotation_maker" -> InvoiceMakerView(heading = "QUOTATION")
        tool.id == "resume_maker" -> ResumeMakerView()
        tool.category == ToolCategory.DOC_MAKERS -> StyledCardMakerView(tool.id)
        tool.category == ToolCategory.PDF -> PdfToolRouterView(tool.id)
        tool.id == "gst_discount" -> GstDiscountToolView()
        tool.id == "emi_calc" -> EmiCalculatorToolView()
        tool.id == "bill_splitter" -> BillSplitterToolView()
        tool.category == ToolCategory.FINANCE -> FinanceToolView(tool.id)
        tool.id == "calculator" -> CalculatorToolView()
        tool.id == "age_calc" -> AgeCalculatorToolView()
        tool.category == ToolCategory.EVERYDAY -> EverydayAndDateToolView(tool.id)
        tool.id == "bmi_calc" -> BmiCalculatorToolView()
        tool.category == ToolCategory.HEALTH -> HealthToolView(tool.id)
        tool.category == ToolCategory.CONVERTERS -> ConverterToolRouterView(tool.id)
        tool.id == "word_counter" -> WordCounterToolView()
        tool.id == "quick_notes" -> QuickNotesToolView()
        tool.category == ToolCategory.TEXT -> TextUtilityRouterView(tool.id)
        tool.id == "password_gen" -> PasswordGenToolView()
        tool.category == ToolCategory.DEVELOPER -> DevSecurityRouterView(tool.id)
        tool.id.startsWith("photo_") -> PhotoToolView(tool.id)
        tool.id == "color_picker" -> ColorPickerToolView()
        tool.category == ToolCategory.IMAGE_COLOR -> AdvancedColorToolView(tool.id)
        tool.id == "stopwatch" || tool.id == "countdown_timer" -> StopwatchToolView()
        else -> FunUtilityRouterView(tool.id)
    }
}
