package com.vartis.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val VartisColors = darkColorScheme(
    primary = VartisEmerald,
    onPrimary = VartisOnEmerald,
    primaryContainer = VartisEmeraldTint,
    onPrimaryContainer = VartisEmerald,
    secondary = VartisEmeraldDeep,
    onSecondary = VartisOnEmerald,
    tertiary = VartisAmber,

    background = VartisBackground,
    onBackground = VartisTextPrimary,

    surface = VartisCard,
    onSurface = VartisTextPrimary,
    surfaceVariant = VartisElevated,
    onSurfaceVariant = VartisTextSecondary,
    surfaceContainerLowest = VartisBackground,
    surfaceContainerLow = VartisCard,
    surfaceContainer = VartisCard,
    surfaceContainerHigh = VartisElevated,
    surfaceContainerHighest = VartisElevated,
    surfaceTint = Color.Transparent,
    inverseSurface = VartisTextPrimary,
    inverseOnSurface = VartisBackground,

    outline = VartisBorder,
    outlineVariant = VartisBorder,
    error = VartisDanger,
    onError = VartisOnEmerald,
    scrim = Color.Black,
)

/** Vartis ships a single dark design; it intentionally ignores the system theme. */
@Composable
fun VartisTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VartisColors,
        typography = VartisTypography,
        content = content,
    )
}
