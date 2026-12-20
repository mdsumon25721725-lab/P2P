package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SafeHaatLightColors = lightColorScheme(
    primary = Emerald800,
    onPrimary = PureWhite,
    primaryContainer = Emerald100,
    onPrimaryContainer = Emerald950,
    secondary = Amber600,
    onSecondary = PureWhite,
    secondaryContainer = Amber100,
    onSecondaryContainer = Amber700,
    tertiary = Teal700,
    onTertiary = PureWhite,
    tertiaryContainer = Teal100,
    onTertiaryContainer = Emerald950,
    background = SurfaceCanvas,
    onBackground = Slate950,
    surface = PureWhite,
    onSurface = Slate950,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    outline = Slate200,
    outlineVariant = Slate300,
    error = Rose700,
    onError = PureWhite,
    errorContainer = Rose100,
    onErrorContainer = Rose700
)

private val SafeHaatDarkColors = darkColorScheme(
    primary = MintOnDark,
    onPrimary = Emerald950,
    primaryContainer = Emerald800,
    onPrimaryContainer = Emerald50,
    secondary = Amber500,
    onSecondary = Slate950,
    secondaryContainer = ColorTokens.DarkAmberContainer,
    onSecondaryContainer = Amber100,
    background = DarkBackground,
    onBackground = Emerald50,
    surface = DarkSurface,
    onSurface = Emerald50,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = Slate300,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = Rose100,
    onError = Rose700,
    errorContainer = ColorTokens.DarkRoseContainer,
    onErrorContainer = Rose100
)

private object ColorTokens {
    val DarkAmberContainer = androidx.compose.ui.graphics.Color(0xFF452406)
    val DarkRoseContainer = androidx.compose.ui.graphics.Color(0xFF4C1120)
}

val SafeHaatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SafeHaatTheme(
    isBangla: Boolean = false,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) SafeHaatDarkColors else SafeHaatLightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = buildAppTypography(isBangla),
        shapes = SafeHaatShapes,
        content = content
    )
}
