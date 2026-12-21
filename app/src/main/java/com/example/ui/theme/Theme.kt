package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkColorScheme = darkColorScheme(
    primary = EmeraldDarkPrimary,
    onPrimary = OnEmeraldDarkPrimary,
    primaryContainer = EmeraldDarkContainer,
    onPrimaryContainer = OnEmeraldDarkContainer,
    secondary = HarvestDarkAmber,
    onSecondary = OnHarvestDarkAmber,
    secondaryContainer = HarvestDarkContainer,
    onSecondaryContainer = OnHarvestDarkContainer,
    tertiary = TealDarkTertiary,
    onTertiary = OnTealDarkTertiary,
    tertiaryContainer = TealDarkContainer,
    onTertiaryContainer = OnTealDarkContainer,
    error = CrimsonDarkError,
    onError = OnCrimsonDarkError,
    errorContainer = ErrorDarkContainer,
    onErrorContainer = OnErrorDarkContainer,
    background = ForestNightBackground,
    onBackground = OnForestNight,
    surface = ForestNightSurface,
    onSurface = OnForestNight,
    surfaceVariant = ForestNightSurfaceHigh,
    onSurfaceVariant = OnForestNightMuted,
    surfaceContainerLowest = ForestNightBackground,
    surfaceContainerLow = ForestNightSurface,
    surfaceContainer = ForestNightSurfaceHigh,
    surfaceContainerHigh = ForestNightSurfaceHighest,
    surfaceContainerHighest = ForestNightSurfaceHighest,
    outline = ForestOutline,
    outlineVariant = ForestOutlineSoft,
)

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldPrimary,
    primaryContainer = MintPrimaryContainer,
    onPrimaryContainer = OnMintPrimaryContainer,
    secondary = HarvestAmber,
    onSecondary = OnHarvestAmber,
    secondaryContainer = WheatSecondaryContainer,
    onSecondaryContainer = OnWheatSecondaryContainer,
    tertiary = SlateTeal,
    onTertiary = OnSlateTeal,
    tertiaryContainer = TealContainer,
    onTertiaryContainer = OnTealContainer,
    error = CrimsonError,
    onError = OnCrimsonError,
    errorContainer = ErrorSoftContainer,
    onErrorContainer = OnErrorSoftContainer,
    background = AlabasterBackground,
    onBackground = OnAlabasterBackground,
    surface = PureWhiteSurface,
    onSurface = OnSurfacePrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = OnSurfaceMuted,
    surfaceContainerLowest = PureWhiteSurface,
    surfaceContainerLow = AlabasterBackground,
    surfaceContainer = SurfaceSubtle,
    surfaceContainerHigh = SurfaceHighest,
    surfaceContainerHighest = SurfaceHighest,
    outline = HairlineOutline,
    outlineVariant = HairlineSoft,
)

val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun FortuneCropTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    languageCode: String = "EN",
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typographyFor(languageCode),
        shapes = AppShapes,
        content = content,
    )
}
