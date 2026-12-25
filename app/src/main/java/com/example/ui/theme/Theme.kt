package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalAppThemeColor = staticCompositionLocalOf { AppThemeColor.SAGE }

@Composable
fun MyApplicationTheme(
    selectedTheme: AppThemeColor = AppThemeColor.SAGE,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val primary = selectedTheme.primaryColor
    val secondary = selectedTheme.gradientEndColor ?: primary
    val onPrimary = selectedTheme.onPrimaryColor

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.22f),
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = onPrimary,
            surface = Color(0xFF131613),
            onSurface = Color(0xFFF2F6F2),
            surfaceVariant = Color(0xFF202620),
            onSurfaceVariant = Color(0xFFBCC4BC),
            outlineVariant = Color(0xFF384038),
            background = Color(0xFF101210),
            onBackground = Color(0xFFF2F6F2)
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primary.copy(alpha = 0.18f),
            onPrimaryContainer = primary,
            secondary = secondary,
            onSecondary = onPrimary,
            surface = Color(0xFFFAFBFA),
            onSurface = Color(0xFF181C18),
            surfaceVariant = Color(0xFFE4EDE4),
            onSurfaceVariant = Color(0xFF424A42),
            outlineVariant = Color(0xFFCDD6CD),
            background = Color(0xFFFFFFFF),
            onBackground = Color(0xFF181C18)
        )
    }

    CompositionLocalProvider(LocalAppThemeColor provides selectedTheme) {
        MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
    }
}
