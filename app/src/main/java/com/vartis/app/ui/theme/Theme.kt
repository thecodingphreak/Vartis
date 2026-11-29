package com.vartis.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = VartisAccent,
    onPrimary = VartisAccentOn,
    primaryContainer = VartisInk,
    onPrimaryContainer = VartisSurfaceLight,

    background = VartisBackgroundLight,
    onBackground = VartisInk,

    surface = VartisSurfaceLight,
    onSurface = VartisInk,
    surfaceVariant = VartisBackgroundLight,
    onSurfaceVariant = VartisInkVariant,

    outline = VartisOutlineLight,
    error = VartisErrorLight,
)

private val DarkColors = darkColorScheme(
    primary = VartisAccent,
    onPrimary = VartisAccentOn,
    primaryContainer = VartisSurfaceDark,
    onPrimaryContainer = VartisOnDark,

    background = VartisBackgroundDark,
    onBackground = VartisOnDark,

    surface = VartisSurfaceDark,
    onSurface = VartisOnDark,
    surfaceVariant = VartisSurfaceDark,
    onSurfaceVariant = VartisOnDarkVariant,

    outline = VartisOutlineDark,
    error = VartisErrorDark,
)

@Composable
fun VartisTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colors,
        typography = VartisTypography,
        content = content,
    )
}