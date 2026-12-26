package com.example.util

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.aistudio.omnitools.xkrvp.R
import com.example.ui.theme.CinemaCrimson
import com.example.ui.theme.KineYellow
import com.example.ui.theme.StudioPanel
import com.example.ui.theme.StudioTextSecondary

object AppShareAndRate {

    fun shareApp(context: Context) {
        val appName = runCatching { context.getString(R.string.app_name) }
            .getOrDefault("YT Video Editor - Video Maker")
        val playUrl = "https://play.google.com/store/apps/details?id=${context.packageName}"
        val message = "Edit YouTube, Reels & Shorts fast with Chroma Key, Layers, Music & SEO Tools! Download $appName:\n$playUrl"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, appName)
            putExtra(Intent.EXTRA_TEXT, message)
        }
        val chooser = Intent.createChooser(sendIntent, "Share $appName").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(chooser)
        }.onFailure {
            Toast.makeText(context, "No app available to share", Toast.LENGTH_SHORT).show()
        }
    }

    fun openPlayStoreRating(context: Context) {
        val pkg = context.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            runCatching {
                context.startActivity(webIntent)
            }.onFailure {
                Toast.makeText(context, "Could not open Play Store", Toast.LENGTH_SHORT).show()
            }
        } catch (_: Throwable) {
            runCatching { context.startActivity(webIntent) }
                .onFailure { Toast.makeText(context, "Could not open Play Store", Toast.LENGTH_SHORT).show() }
        }
    }
}

@Composable
fun RateAppDialog(
    onDismiss: () -> Unit,
    onRateOnPlayStore: () -> Unit
) {
    var selectedStars by remember { mutableIntStateOf(5) }
    val moodText = when (selectedStars) {
        5 -> "Awesome! Thank you for loving our app!"
        4 -> "Glad you enjoy editing with us!"
        3 -> "Thanks! Tell us how we can make it even better."
        2 -> "We'd love your feedback to improve."
        else -> "Sorry for the trouble — share feedback on Play Store."
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = StudioPanel,
        title = {
            Text(
                text = "Rate YT Video Editor",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Enjoying our video editor & SEO tools? Please rate us on Google Play!",
                    style = MaterialTheme.typography.bodySmall,
                    color = StudioTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val filled = star <= selectedStars
                        Icon(
                            imageVector = if (filled) Icons.Rounded.Star else Icons.Rounded.StarOutline,
                            contentDescription = "Rate $star stars",
                            tint = if (filled) KineYellow else StudioTextSecondary,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .clickable { selectedStars = star }
                                .testTag("rate_star_$star")
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    text = moodText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = KineYellow,
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onDismiss()
                    onRateOnPlayStore()
                },
                colors = ButtonDefaults.buttonColors(containerColor = CinemaCrimson),
                modifier = Modifier.testTag("rate_playstore_confirm_button")
            ) {
                Text("Rate on Play Store", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Later", color = StudioTextSecondary)
            }
        }
    )
}
