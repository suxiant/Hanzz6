package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val HanziLightColorScheme = lightColorScheme(
    primary = InkButton,
    onPrimary = PureWhite,
    primaryContainer = PastelMint,
    onPrimaryContainer = MintDeep,
    secondary = MintAccent,
    onSecondary = PureWhite,
    secondaryContainer = PastelMintSoft,
    onSecondaryContainer = MintDeep,
    tertiary = CoralAccent,
    onTertiary = PureWhite,
    tertiaryContainer = PastelCoral,
    onTertiaryContainer = CoralDeep,
    background = PureWhite,
    onBackground = InkCharcoal,
    surface = PureWhite,
    onSurface = InkCharcoal,
    surfaceVariant = SoftSurface,
    onSurfaceVariant = InkSecondary,
    outline = HairlineBorder,
    outlineVariant = SoftSurfaceMuted,
    error = CoralAccent,
    onError = PureWhite,
    errorContainer = PastelCoral,
    onErrorContainer = CoralDeep
)

private val HanziShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HanziFlashTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = HanziLightColorScheme,
        typography = HanziTypography,
        shapes = HanziShapes,
        content = content
    )
}
