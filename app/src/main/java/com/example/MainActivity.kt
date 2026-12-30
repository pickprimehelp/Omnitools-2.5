package com.example

import android.content.Intent
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ads.AdManager
import com.example.ui.screens.EditorScreen
import com.example.ui.screens.ExportScreen
import com.example.ui.screens.SeoToolsScreen
import com.example.ui.screens.StudioHomeScreen
import com.example.ui.screens.UtilityToolsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.util.DailyNotificationManager
import com.example.viewmodel.StudioDestination
import com.example.viewmodel.VideoEditorViewModel
import com.google.firebase.analytics.FirebaseAnalytics

class MainActivity : ComponentActivity() {
    private val viewModel: VideoEditorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialize AdMob (Banner + Rewarded ads with existing production unit IDs)
        AdManager.initialize(applicationContext)

        // Ensure Firebase Analytics initializes cleanly with existing google-services.json
        runCatching { FirebaseAnalytics.getInstance(applicationContext) }

        // Auto-schedule daily notifications (WorkManager, Play-policy compliant)
        DailyNotificationManager.initializeAutoDailySchedule(applicationContext)
        handleNotificationIntent(intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        )

        setContent {
            MyApplicationTheme(darkTheme = true) {
                val state by viewModel.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(state.statusMessage) {
                    val msg = state.statusMessage
                    if (!msg.isNullOrBlank()) {
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
                        viewModel.clearStatusMessage()
                    }
                }

                when (state.destination) {
                    StudioDestination.HOME -> StudioHomeScreen(
                        projects = state.projects,
                        onCreateProject = viewModel::createNewProject,
                        onOpenProject = viewModel::openProject,
                        onRenameProject = viewModel::renameProjectById,
                        onDuplicateProject = viewModel::duplicateProject,
                        onDeleteProject = viewModel::deleteProject,
                        onOpenSeoTools = viewModel::openSeoTools,
                        onOpenAllTools = viewModel::openAllTools
                    )
                    StudioDestination.EDITOR -> EditorScreen(
                        state = state,
                        viewModel = viewModel
                    )
                    StudioDestination.EXPORT -> ExportScreen(
                        state = state,
                        viewModel = viewModel
                    )
                    StudioDestination.SEO_TOOLS -> SeoToolsScreen(
                        onBack = viewModel::goHome
                    )
                    StudioDestination.ALL_TOOLS -> UtilityToolsScreen(
                        onBack = viewModel::goHome
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleNotificationIntent(intent)
    }

    private fun handleNotificationIntent(intent: Intent?) {
        val target = intent?.getStringExtra(DailyNotificationManager.EXTRA_OPEN_TARGET) ?: return
        intent.removeExtra(DailyNotificationManager.EXTRA_OPEN_TARGET)
        when (target) {
            DailyNotificationManager.TARGET_SEO -> viewModel.openSeoTools()
            DailyNotificationManager.TARGET_ALL_TOOLS -> viewModel.openAllTools()
            else -> viewModel.goHome()
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.stopPlayback()
        viewModel.stopMusicPreview()
    }
}
