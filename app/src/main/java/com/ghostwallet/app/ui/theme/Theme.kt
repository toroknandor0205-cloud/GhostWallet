package com.ghostwallet.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GhostColorScheme = darkColorScheme(
    primary = GhostPrimaryPurple,
    onPrimary = Color.White,
    primaryContainer = GhostAccentPurple,
    onPrimaryContainer = Color.White,
    secondary = GhostAccentPurple,
    onSecondary = Color.White,
    background = GhostBackground,
    onBackground = GhostPrimaryText,
    surface = GhostCardBackground,
    onSurface = GhostPrimaryText,
    surfaceVariant = GhostSecondaryBackground,
    onSurfaceVariant = GhostSecondaryText,
    outline = GhostDivider,
    error = GhostError,
    onError = Color.White
)

@Composable
fun GhostWalletTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = GhostColorScheme,
        typography = GhostTypography,
        content = content
    )
}
