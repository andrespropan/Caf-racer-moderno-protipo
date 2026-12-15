package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GrauProColorScheme = darkColorScheme(
    primary = RacingOrange,
    onPrimary = AsphaltBlack,
    primaryContainer = Color(0xFF4A1900),
    onPrimaryContainer = RacingOrangeLight,
    secondary = NeonCyan,
    onSecondary = AsphaltBlack,
    secondaryContainer = Color(0xFF00363F),
    onSecondaryContainer = NeonCyan,
    tertiary = RacingAmber,
    onTertiary = AsphaltBlack,
    background = AsphaltBlack,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    outline = CarbonBorder,
    error = RedlineCrimson,
    onError = TextPrimary
)

private val GrauProShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun GrauProTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GrauProColorScheme,
        typography = AppTypography,
        shapes = GrauProShapes,
        content = content
    )
}
