package com.campus.findit.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val FindItLightColorScheme = lightColorScheme(
    primary = NavyPrimary,
    onPrimary = Color.White,
    primaryContainer = NavyContainer,
    onPrimaryContainer = OnNavyContainer,
    secondary = SkyAccent,
    onSecondary = Color.White,
    secondaryContainer = SkyContainer,
    onSecondaryContainer = NavyPrimary,
    tertiary = RecoveredGreen,
    onTertiary = Color.White,
    tertiaryContainer = RecoveredContainer,
    onTertiaryContainer = RecoveredGreen,
    background = OffWhiteBackground,
    onBackground = TextPrimary,
    surface = PureWhiteSurface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantSoft,
    onSurfaceVariant = TextSecondary,
    outline = OutlineSubtle,
    outlineVariant = OutlineSubtle,
    error = LostRed,
    onError = Color.White,
    errorContainer = LostContainer,
    onErrorContainer = LostRed
)

@Composable
fun FindItTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FindItLightColorScheme,
        typography = FindItTypography,
        content = content
    )
}
