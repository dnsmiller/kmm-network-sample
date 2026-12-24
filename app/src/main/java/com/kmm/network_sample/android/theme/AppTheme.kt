package com.kmm.network_sample.android.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

internal val Ink = Color(0xFF192034)

private val Light = lightColorScheme(
    primary = Color(0xFF5142B8),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E4FF),
    onPrimaryContainer = Color(0xFF4633A3),
    secondaryContainer = Color(0xFFC7F3E7),
    onSecondaryContainer = Color(0xFF005A4D),
    tertiaryContainer = Color(0xFFFFE4C4),
    onTertiaryContainer = Color(0xFF813C12),
    background = Color(0xFFF5F5FA),
    onBackground = Ink,
    surface = Color(0xFFF5F5FA),
    surfaceContainerLowest = Color.White,
    onSurface = Ink,
    onSurfaceVariant = Color(0xFF555C70)
)

private val Dark = darkColorScheme(
    primary = Color(0xFFC8BDFF),
    onPrimary = Color(0xFF2E2365),
    primaryContainer = Color(0xFF41376B),
    onPrimaryContainer = Color(0xFFE9E4FF),
    secondaryContainer = Color(0xFF174B45),
    onSecondaryContainer = Color(0xFFAEF7E6),
    tertiaryContainer = Color(0xFF633A28),
    onTertiaryContainer = Color(0xFFFFDFC5),
    background = Color(0xFF11131D),
    onBackground = Color(0xFFF0F0FB),
    surface = Color(0xFF11131D),
    surfaceContainerLowest = Color(0xFF202433),
    onSurface = Color(0xFFF0F0FB),
    onSurfaceVariant = Color(0xFFBEC2D5)
)

@Composable
fun AppTheme(
    dark: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (dark) {
            Dark
        } else {
            Light
        },
        content = content
    )
}
