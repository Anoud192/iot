package com.iot.waterleak.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = DeepOcean,
    onPrimary = SoftWhite,
    primaryContainer = LightAqua,
    onPrimaryContainer = MidnightBlue,
    secondary = AquaBlue,
    onSecondary = SoftWhite,
    tertiary = LightAqua,
    onTertiary = MidnightBlue,
    background = SoftWhite,
    onBackground = MidnightBlue,
    surface = SoftWhite,
    onSurface = MidnightBlue,
    error = LeakRed,
    onError = SoftWhite
)

private val DarkColors = darkColorScheme(
    primary = AquaBlue,
    onPrimary = MidnightBlue,
    primaryContainer = DeepOcean,
    onPrimaryContainer = SoftWhite,
    secondary = LightAqua,
    onSecondary = MidnightBlue,
    tertiary = LightAqua,
    onTertiary = MidnightBlue,
    background = SoftCharcoal,
    onBackground = SoftWhite,
    surface = MidnightBlue,
    onSurface = SoftWhite,
    error = LeakRed,
    onError = SoftWhite
)

@Composable
fun WaterLeakTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
