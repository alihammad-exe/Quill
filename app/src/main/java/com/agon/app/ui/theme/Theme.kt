package com.agon.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.agon.app.data.ThemeMode

private val QuillLightColorScheme = lightColorScheme(
    primary = QuillAccent,
    onPrimary = QuillIvory,
    primaryContainer = QuillAccentContainer,
    onPrimaryContainer = QuillAccent,
    secondary = QuillCharcoalSecondary,
    onSecondary = QuillIvory,
    secondaryContainer = QuillIvorySurface,
    onSecondaryContainer = QuillCharcoal,
    tertiary = QuillAccentLight,
    onTertiary = QuillIvory,
    tertiaryContainer = QuillAccentContainer,
    onTertiaryContainer = QuillAccent,
    error = QuillError,
    onError = QuillIvory,
    errorContainer = Color(0xFFFDECEA),
    onErrorContainer = QuillError,
    background = QuillIvory,
    onBackground = QuillCharcoal,
    surface = QuillIvory,
    onSurface = QuillCharcoal,
    surfaceVariant = QuillIvorySurface,
    onSurfaceVariant = QuillCharcoalSecondary,
    outline = QuillDivider,
    outlineVariant = QuillDivider,
    inverseSurface = QuillCharcoal,
    inverseOnSurface = QuillIvory,
    surfaceContainerLowest = QuillIvoryCard,
    surfaceContainerLow = QuillIvorySurface,
    surfaceContainer = QuillIvoryCard,
    surfaceContainerHigh = QuillIvorySurface,
    surfaceContainerHighest = QuillDivider,
)

private val QuillDarkColorScheme = darkColorScheme(
    primary = QuillDarkAccent,
    onPrimary = QuillDarkBg,
    primaryContainer = QuillDarkAccentContainer,
    onPrimaryContainer = QuillDarkAccent,
    secondary = QuillDarkTextSecondary,
    onSecondary = QuillDarkBg,
    secondaryContainer = QuillDarkSurface,
    onSecondaryContainer = QuillDarkText,
    tertiary = QuillDarkAccent,
    onTertiary = QuillDarkBg,
    tertiaryContainer = QuillDarkAccentContainer,
    onTertiaryContainer = QuillDarkAccent,
    error = QuillDarkError,
    onError = QuillDarkBg,
    errorContainer = Color(0xFF3D1515),
    onErrorContainer = QuillDarkError,
    background = QuillDarkBg,
    onBackground = QuillDarkText,
    surface = QuillDarkBg,
    onSurface = QuillDarkText,
    surfaceVariant = QuillDarkSurface,
    onSurfaceVariant = QuillDarkTextSecondary,
    outline = QuillDarkDivider,
    outlineVariant = QuillDarkDivider,
    inverseSurface = QuillDarkText,
    inverseOnSurface = QuillDarkBg,
    surfaceContainerLowest = QuillDarkBg,
    surfaceContainerLow = QuillDarkSurface,
    surfaceContainer = QuillDarkCard,
    surfaceContainerHigh = QuillDarkElevated,
    surfaceContainerHighest = Color(0xFF424242),
)

@Composable
fun QuillTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) QuillDarkColorScheme else QuillLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = QuillTypography,
        content = content,
    )
}
