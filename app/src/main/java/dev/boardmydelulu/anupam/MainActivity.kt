package dev.boardmydelulu.anupam

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.boardmydelulu.anupam.navigation.BoardApp
import dev.boardmydelulu.anupam.ui.BoardViewModel
import dev.boardmydelulu.anupam.ui.screen.SplashScreen
import dev.boardmydelulu.anupam.ui.theme.BoardMyDeluluTheme
import dev.boardmydelulu.anupam.util.BatteryPowerUtil
import dev.boardmydelulu.anupam.util.LocalLowBatteryMode
import dev.boardmydelulu.anupam.util.RingtoneUtil
import dev.boardmydelulu.anupam.util.SoundPlayer

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = this
            val viewModel: BoardViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val prefs = uiState.appPreferences

            val permissionLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { _ -> }

            LaunchedEffect(uiState.isReady, prefs.hasAskedNotifPermission) {
                if (uiState.isReady && !prefs.hasAskedNotifPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    viewModel.markNotifPermissionAsked()
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                        permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = when (prefs.themeMode) {
                "DARK" -> true
                "LIGHT" -> false
                else -> systemDark
            }

            val systemLowPower = remember { BatteryPowerUtil.isSystemPowerSaveOrReducedMotion(context) }
            val lowBatteryMode = prefs.batterySaverMode || systemLowPower

            var splashFinished by remember { mutableStateOf(false) }

            CompositionLocalProvider(LocalLowBatteryMode provides lowBatteryMode) {
                BoardMyDeluluTheme(
                    darkTheme = isDark,
                    dynamicColor = prefs.dynamicColor
                ) {
                    if (!splashFinished || !uiState.isReady) {
                        SplashScreen(
                            isDataReady = uiState.isReady,
                            error = uiState.homeError,
                            onRetry = { viewModel.refreshHome() },
                            onAnimationFinished = { splashFinished = true }
                        )
                    } else {
                        BoardApp(viewModel = viewModel)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        RingtoneUtil.resumePendingIfPermitted(this)
    }

    override fun onStop() {
        super.onStop()
        if (!isChangingConfigurations && !SoundPlayer.backgroundPlaybackEnabled) {
            SoundPlayer.stop()
        }
    }
}
