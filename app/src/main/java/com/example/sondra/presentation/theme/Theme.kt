package com.example.sondra.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = PrimaryBlack,
    onPrimary = OnPrimaryWhite,
    primaryContainer = Color(0xFFE0E0E0),
    onPrimaryContainer = PrimaryBlack,
    secondary = MutedText,
    onSecondary = OnPrimaryWhite,
    background = BackgroundLight,
    onBackground = PrimaryBlack,
    surface = SurfaceLight,
    onSurface = PrimaryBlack,
    surfaceVariant = Color(0xFFF0F0F0),
    onSurfaceVariant = MutedText,
    error = ErrorRed,
    onError = OnPrimaryWhite,
    outline = BorderColor,
    outlineVariant = Color(0xFFDDDDDD),
    surfaceContainer = Color(0xFFF0F0F0),
    surfaceContainerLow = Color(0xFFF7F7F7),
    surfaceContainerHigh = Color(0xFFEDEDED),
    surfaceContainerHighest = Color(0xFFE8E8E8),
    surfaceBright = SurfaceLight,
    surfaceDim = Color(0xFFE0E0E0),
)

private val DarkColorScheme = darkColorScheme(
    primary = OnPrimaryWhite,
    onPrimary = PrimaryBlack,
    primaryContainer = Color(0xFF2C2C2C),
    onPrimaryContainer = OnPrimaryWhite,
    secondary = MutedText,
    onSecondary = PrimaryBlack,
    background = BackgroundDark,
    onBackground = OnPrimaryWhite,
    surface = SurfaceDark,
    onSurface = OnPrimaryWhite,
    surfaceVariant = Color(0xFF2E2E2E),
    onSurfaceVariant = MutedText,
    error = ErrorRed,
    onError = OnPrimaryWhite,
    outline = Color(0x1AFFFFFF),
    outlineVariant = Color(0xFF2E2E2E),
    surfaceContainer = Color(0xFF2A2A2A),
    surfaceContainerLow = Color(0xFF222222),
    surfaceContainerHigh = Color(0xFF303030),
    surfaceContainerHighest = Color(0xFF383838),
    surfaceBright = Color(0xFF303030),
    surfaceDim = Color(0xFF1A1A1A),
)

@Composable
fun SondraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
            WindowCompat.setDecorFitsSystemWindows(window, false)
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
