package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ads.AdManager
import com.example.ads.TopBannerAd
import com.example.ads.findActivity
import com.example.model.ExportQuality
import com.example.model.ExportResolution
import com.example.model.ExportState
import com.example.model.formatShortDuration
import com.example.ui.theme.ChromaTeal
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.StudioBg
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioCard
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioSurface
import com.example.ui.theme.StudioTextPrimary
import com.example.ui.theme.StudioTextSecondary
import com.example.viewmodel.StudioUiState
import com.example.viewmodel.VideoEditorViewModel
import java.util.Locale

@Composable
fun ExportScreen(
    state: StudioUiState,
    viewModel: VideoEditorViewModel
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val project = state.activeProject ?: return
    val settings = state.exportSettings
    var isAdLoading by remember { mutableStateOf(false) }

    BackHandler {
        viewModel.backFromExportToEditor()
    }

    val (outW, outH) = project.aspectRatio.exportDimensions(settings.resolution)
    val estMb = remember(project.totalDurationMs, settings) {
        val bps = settings.resolution.bitrateMbps * 1_000_000f * settings.quality.multiplier
        val bytes = (bps / 8f) * (project.totalDurationMs / 1000f)
        (bytes / (1024f * 1024f)).coerceAtLeast(0.4f)
    }

    Scaffold(
        containerColor = StudioBg,
        bottomBar = {
            Surface(color = StudioSurface) {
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
                    .widthIn(max = 620.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.backFromExportToEditor() }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Spacer(Modifier.width(4.dp))
                    Column {
                        Text("Export Video", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        Text("${project.title} • ${project.aspectRatio.label} (${outW}×${outH})", style = MaterialTheme.typography.labelMedium, color = ChromaTeal)
                    }
                }

                // Preview Thumbnail Box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(210.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFF06080C))
                        .border(1.dp, StudioBorder, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    if (state.previewBitmap != null) {
                        Image(
                            bitmap = state.previewBitmap.asImageBitmap(),
                            contentDescription = "Export preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .padding(8.dp)
                                .aspectRatio(project.aspectRatio.ratio)
                        )
                    } else {
                        Text("Ready to Render", color = StudioTextSecondary)
                    }

                    Surface(
                        color = if (state.watermarkUnlocked) StudioEmerald.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.65f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (state.watermarkUnlocked) "NO WATERMARK" else "WATERMARK ON",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp),
                            color = if (state.watermarkUnlocked) Color(0xFF6EE7B7) else Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                when (val exportState = state.exportState) {
                    is ExportState.Exporting -> {
                        ExportingCard(
                            progress = exportState.progress,
                            stage = exportState.stage,
                            etaSeconds = exportState.etaSeconds,
                            elapsedSeconds = exportState.elapsedSeconds,
                            onCancel = viewModel::cancelExport
                        )
                    }
                    is ExportState.Success -> {
                        ExportSuccessCard(
                            fileName = exportState.fileName,
                            sizeBytes = exportState.sizeBytes,
                            durationMs = exportState.durationMs,
                            watermarkRemoved = exportState.watermarkRemoved,
                            onPlay = {
                                val intent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(Uri.parse(exportState.outputUriString), "video/mp4")
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                runCatching { context.startActivity(intent) }
                                    .onFailure {
                                        Toast.makeText(context, "No video player found", Toast.LENGTH_SHORT).show()
                                    }
                            },
                            onShare = {
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/mp4"
                                    putExtra(Intent.EXTRA_STREAM, Uri.parse(exportState.outputUriString))
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(share, "Share Video"))
                            },
                            onDone = viewModel::backFromExportToEditor
                        )
                    }
                    else -> {
                        if (exportState is ExportState.Error) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CinemaCrimson.copy(alpha = 0.16f))
                                    .border(1.dp, CinemaCrimson, RoundedCornerShape(12.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, contentDescription = null, tint = CinemaCrimson)
                                Spacer(Modifier.width(8.dp))
                                Text(exportState.message, style = MaterialTheme.typography.bodySmall, color = Color.White)
                            }
                        }

                        // Resolution Selector
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(StudioPanel)
                                .border(1.dp, StudioBorder, RoundedCornerShape(16.dp))
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Resolution", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                ExportResolution.entries.forEach { res ->
                                    val selected = settings.resolution == res
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) CinemaCrimson.copy(alpha = 0.22f) else StudioCard)
                                            .border(if (selected) 2.dp else 1.dp, if (selected) CinemaCrimson else StudioBorder, RoundedCornerShape(12.dp))
                                            .clickable { viewModel.updateExportSettings { it.copy(resolution = res) } }
                                            .padding(vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(res.label, color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(res.badge, style = MaterialTheme.typography.labelSmall, color = StudioTextSecondary)
                                    }
                                }
                            }

                            Text("Frame Rate", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                listOf(30, 60).forEach { fps ->
                                    val selected = settings.fps == fps
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) ChromaTeal.copy(alpha = 0.2f) else StudioCard)
                                            .border(if (selected) 2.dp else 1.dp, if (selected) ChromaTeal else StudioBorder, RoundedCornerShape(12.dp))
                                            .clickable { viewModel.updateExportSettings { it.copy(fps = fps) } }
                                            .padding(vertical = 8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text("$fps fps", color = Color.White, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (fps == 30) "Fast • Recommended" else "Smooth Motion",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            color = if (fps == 30) ChromaTeal else StudioTextSecondary
                                        )
                                    }
                                }
                            }

                            Text("Quality", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                ExportQuality.entries.forEach { q ->
                                    val selected = settings.quality == q
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selected) StudioCard else StudioBg)
                                            .border(if (selected) 2.dp else 1.dp, if (selected) Color.White else StudioBorder, RoundedCornerShape(12.dp))
                                            .clickable { viewModel.updateExportSettings { it.copy(quality = q) } }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(q.label, color = Color.White, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Estimated size", style = MaterialTheme.typography.bodySmall, color = StudioTextSecondary)
                                Text(String.format(Locale.US, "~%.1f MB • MP4", estMb), style = MaterialTheme.typography.labelMedium, color = StudioTextPrimary)
                            }
                        }

                        // Rewarded Ad Watermark Removal Card
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (state.watermarkUnlocked) {
                                        Brush.linearGradient(listOf(Color(0xFF064E3B), Color(0xFF0E3330)))
                                    } else {
                                        Brush.linearGradient(listOf(Color(0xFF2D1B09), Color(0xFF1F2636)))
                                    }
                                )
                                .border(
                                    1.dp,
                                    if (state.watermarkUnlocked) StudioEmerald else Color(0xFFF59E0B).copy(alpha = 0.65f),
                                    RoundedCornerShape(16.dp)
                                )
                                .padding(14.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = if (state.watermarkUnlocked) Icons.Rounded.Verified else Icons.Rounded.SmartDisplay,
                                        contentDescription = null,
                                        tint = if (state.watermarkUnlocked) Color(0xFF4ADE80) else Color(0xFFFBBF24),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = if (state.watermarkUnlocked) "Watermark Removed!" else "Remove Watermark",
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = Color.White
                                        )
                                        Text(
                                            text = if (state.watermarkUnlocked) {
                                                "Your video will export clean with no watermark."
                                            } else {
                                                "Watch a short rewarded ad to remove the OmniTools Studio watermark for this export."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = StudioTextSecondary
                                        )
                                    }
                                }

                                if (!state.watermarkUnlocked) {
                                    Button(
                                        onClick = {
                                            if (activity != null && !isAdLoading) {
                                                AdManager.showRewardedAd(
                                                    activity = activity,
                                                    onLoadingChanged = { loading -> isAdLoading = loading },
                                                    onRewardEarned = { viewModel.onWatermarkRewardEarned() },
                                                    onAdUnavailable = { isAdLoading = false }
                                                )
                                            }
                                        },
                                        enabled = !isAdLoading,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF59E0B)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("remove_watermark_rewarded_button")
                                    ) {
                                        if (isAdLoading) {
                                            CircularProgressIndicator(
                                                color = Color.Black,
                                                strokeWidth = 2.dp,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text("Loading Ad…", color = Color.Black, fontWeight = FontWeight.Bold)
                                        } else {
                                            Icon(Icons.Rounded.SmartDisplay, contentDescription = null, tint = Color.Black, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text("Watch Ad to Remove Watermark", color = Color.Black, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Primary Export CTA
                        Button(
                            onClick = { viewModel.startExport() },
                            colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("start_export_mp4_button")
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (state.watermarkUnlocked) "Export Clean MP4" else "Export MP4 (With Watermark)",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ExportingCard(
    progress: Float,
    stage: String,
    etaSeconds: Int,
    elapsedSeconds: Int,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(StudioPanel)
            .border(1.dp, ChromaTeal.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "${(progress * 100).toInt()}%",
            style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.ExtraBold),
            color = ChromaTeal
        )
        LinearProgressIndicator(
            progress = { progress.coerceIn(0f, 1f) },
            color = CinemaCrimson,
            trackColor = StudioCard,
            modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp))
        )
        Text(stage, style = MaterialTheme.typography.bodyMedium, color = StudioTextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(
                text = "Elapsed: ${elapsedSeconds}s",
                style = MaterialTheme.typography.labelMedium,
                color = StudioTextSecondary
            )
            Text(
                text = if (etaSeconds > 0) "Remaining: ~${etaSeconds}s" else "Calculating ETA…",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ChromaTeal
            )
        }
        OutlinedButton(onClick = onCancel, modifier = Modifier.height(48.dp)) {
            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Cancel Export")
        }
    }
}

@Composable
private fun ExportSuccessCard(
    fileName: String,
    sizeBytes: Long,
    durationMs: Long,
    watermarkRemoved: Boolean,
    onPlay: () -> Unit,
    onShare: () -> Unit,
    onDone: () -> Unit
) {
    val sizeMb = sizeBytes / (1024f * 1024f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(StudioPanel)
            .border(1.dp, StudioEmerald, RoundedCornerShape(18.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier.size(56.dp).clip(CircleShape).background(StudioEmerald.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = StudioEmerald, modifier = Modifier.size(34.dp))
        }
        Text("Video Saved to Gallery!", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color.White)
        Text(
            text = "$fileName\n${formatShortDuration(durationMs)} • ${String.format(Locale.US, "%.1f MB", sizeMb)} • ${if (watermarkRemoved) "No Watermark" else "Watermarked"}",
            style = MaterialTheme.typography.bodySmall,
            color = StudioTextSecondary,
            textAlign = TextAlign.Center
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
                onClick = onPlay,
                colors = ButtonDefaults.buttonColors(containerColor = ChromaTeal),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.PlayArrow, contentDescription = null, tint = Color.Black)
                Spacer(Modifier.width(4.dp))
                Text("Play", color = Color.Black, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = onShare,
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.weight(1f).height(48.dp)
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Share", fontWeight = FontWeight.Bold)
            }
        }
        OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Back to Editor", color = Color.White)
        }
    }
}
