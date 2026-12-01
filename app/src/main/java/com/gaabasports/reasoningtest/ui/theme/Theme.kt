package com.gaabasports.reasoningtest.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = ReasoningTestColors.PrimaryLight,
    onPrimary = ReasoningTestColors.OnPrimaryLight,
    primaryContainer = ReasoningTestColors.PrimaryContainerLight,
    onPrimaryContainer = ReasoningTestColors.OnPrimaryContainerLight,
    secondary = ReasoningTestColors.SecondaryLight,
    onSecondary = ReasoningTestColors.OnSecondaryLight,
    secondaryContainer = ReasoningTestColors.SecondaryContainerLight,
    onSecondaryContainer = ReasoningTestColors.OnSecondaryContainerLight,
    tertiary = ReasoningTestColors.TertiaryLight,
    onTertiary = ReasoningTestColors.OnTertiaryLight,
    tertiaryContainer = ReasoningTestColors.TertiaryContainerLight,
    onTertiaryContainer = ReasoningTestColors.OnTertiaryContainerLight,
    error = ReasoningTestColors.ErrorLight,
    onError = ReasoningTestColors.OnErrorLight,
    errorContainer = ReasoningTestColors.ErrorContainerLight,
    onErrorContainer = ReasoningTestColors.OnErrorContainerLight,
    background = ReasoningTestColors.BackgroundLight,
    onBackground = ReasoningTestColors.OnBackgroundLight,
    surface = ReasoningTestColors.SurfaceLight,
    onSurface = ReasoningTestColors.OnSurfaceLight,
    surfaceVariant = ReasoningTestColors.SurfaceVariantLight,
    onSurfaceVariant = ReasoningTestColors.OnSurfaceVariantLight,
    outline = ReasoningTestColors.OutlineLight,
)

private val DarkColors = darkColorScheme(
    primary = ReasoningTestColors.PrimaryDark,
    onPrimary = ReasoningTestColors.OnPrimaryDark,
    primaryContainer = ReasoningTestColors.PrimaryContainerDark,
    onPrimaryContainer = ReasoningTestColors.OnPrimaryContainerDark,
    secondary = ReasoningTestColors.SecondaryDark,
    onSecondary = ReasoningTestColors.OnSecondaryDark,
    secondaryContainer = ReasoningTestColors.SecondaryContainerDark,
    onSecondaryContainer = ReasoningTestColors.OnSecondaryContainerDark,
    tertiary = ReasoningTestColors.TertiaryDark,
    onTertiary = ReasoningTestColors.OnTertiaryDark,
    tertiaryContainer = ReasoningTestColors.TertiaryContainerDark,
    onTertiaryContainer = ReasoningTestColors.OnTertiaryContainerDark,
    error = ReasoningTestColors.ErrorDark,
    onError = ReasoningTestColors.OnErrorDark,
    errorContainer = ReasoningTestColors.ErrorContainerDark,
    onErrorContainer = ReasoningTestColors.OnErrorContainerDark,
    background = ReasoningTestColors.BackgroundDark,
    onBackground = ReasoningTestColors.OnBackgroundDark,
    surface = ReasoningTestColors.SurfaceDark,
    onSurface = ReasoningTestColors.OnSurfaceDark,
    surfaceVariant = ReasoningTestColors.SurfaceVariantDark,
    onSurfaceVariant = ReasoningTestColors.OnSurfaceVariantDark,
    outline = ReasoningTestColors.OutlineDark,
)

/**
 * App theme. Follows the system light/dark setting; Material 3 default typography and shapes are
 * used as-is, so the app scales with the user's font size preference automatically.
 */
@Composable
fun ReasoningTestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content,
    )
}
