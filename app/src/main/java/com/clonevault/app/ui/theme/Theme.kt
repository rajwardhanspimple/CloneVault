package com.clonevault.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VaultDarkColorScheme = darkColorScheme(
    primary = ExpressivePeriwinkle,
    onPrimary = ExpressiveOnPeriwinkle,
    primaryContainer = ExpressivePeriwinkleContainer,
    onPrimaryContainer = ExpressiveOnPeriwinkleContainer,
    secondary = VaultCyan,
    onSecondary = VaultCyanDark,
    secondaryContainer = VaultCyanContainer,
    onSecondaryContainer = VaultOnCyanContainer,
    tertiary = IdentityAmber,
    onTertiary = IdentityAmberDark,
    tertiaryContainer = IdentityAmberContainer,
    onTertiaryContainer = IdentityOnAmberContainer,
    error = VaultRose,
    onError = Color(0xFF4C0519),
    errorContainer = VaultRoseContainer,
    onErrorContainer = VaultOnRoseContainer,
    background = ObsidianBg,
    onBackground = TextPrimaryDark,
    surface = ObsidianSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = ObsidianSurfaceContainer,
    onSurfaceVariant = TextSecondaryDark,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceContainer,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2D3345),
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
)

private val VaultLightColorScheme = lightColorScheme(
    primary = LightCyanPrimary,
    onPrimary = Color.White,
    primaryContainer = LightCyanContainer,
    onPrimaryContainer = LightOnCyanContainer,
    secondary = LightAmberSecondary,
    onSecondary = Color.White,
    secondaryContainer = LightAmberContainer,
    onSecondaryContainer = LightOnAmberContainer,
    tertiary = LightSkyTertiary,
    onTertiary = Color.White,
    tertiaryContainer = LightSkyContainer,
    onTertiaryContainer = LightOnSkyContainer,
    error = Color(0xFFBE123C),
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF4C0519),
    background = LightBg,
    onBackground = TextPrimaryLight,
    surface = LightSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = LightSurfaceContainer,
    onSurfaceVariant = TextSecondaryLight,
    outline = LightOutline,
    outlineVariant = Color(0xFFE2E8F0),
)

val VaultShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

@Composable
fun CloneVaultTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) VaultDarkColorScheme else VaultLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = VaultShapes,
        content = content,
    )
}
