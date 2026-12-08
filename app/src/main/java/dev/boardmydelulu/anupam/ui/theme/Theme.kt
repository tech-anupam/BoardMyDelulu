package dev.boardmydelulu.anupam.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val StudioLightColorScheme = lightColorScheme(
    primary = StudioPrimaryLight,
    onPrimary = StudioOnPrimaryLight,
    primaryContainer = StudioPrimaryContainerLight,
    onPrimaryContainer = StudioOnPrimaryContainerLight,
    secondary = StudioSecondaryLight,
    onSecondary = StudioOnSecondaryLight,
    secondaryContainer = StudioSecondaryContainerLight,
    onSecondaryContainer = StudioOnSecondaryContainerLight,
    tertiary = StudioTertiaryLight,
    onTertiary = StudioOnTertiaryLight,
    tertiaryContainer = StudioTertiaryContainerLight,
    onTertiaryContainer = StudioOnTertiaryContainerLight,
    error = StudioErrorLight,
    onError = Color.White,
    background = StudioWhiteBackground,
    onBackground = StudioWhiteInk,
    surface = StudioWhiteSurface,
    onSurface = StudioWhiteInk,
    surfaceVariant = StudioWhiteSurfaceSubtle,
    onSurfaceVariant = StudioWhiteInkMuted,
    outline = StudioWhiteOutline
)

private val StudioDarkColorScheme = darkColorScheme(
    primary = StudioPrimaryDark,
    onPrimary = StudioOnPrimaryDark,
    primaryContainer = StudioPrimaryContainerDark,
    onPrimaryContainer = StudioOnPrimaryContainerDark,
    secondary = StudioSecondaryDark,
    onSecondary = StudioOnSecondaryDark,
    secondaryContainer = StudioSecondaryContainerDark,
    onSecondaryContainer = StudioOnSecondaryContainerDark,
    tertiary = StudioTertiaryDark,
    onTertiary = StudioOnTertiaryDark,
    tertiaryContainer = StudioTertiaryContainerDark,
    onTertiaryContainer = StudioOnTertiaryContainerDark,
    error = StudioErrorDark,
    onError = Color(0xFF410002),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline
)

@Composable
fun BoardMyDeluluTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> StudioDarkColorScheme
        else -> StudioLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
