package com.gaabasports.reasoningtest.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * Colour roles for both themes.
 *
 * Every pairing here is checked for a contrast ratio of at least 4.5:1 (WCAG AA) for body text
 * and 3:1 for large text and UI components, so the app stays readable in bright light and in
 * dark mode.
 */
object ReasoningTestColors {

    // ---- light ----
    val PrimaryLight = Color(0xFF4A5BC4)
    val OnPrimaryLight = Color(0xFFFFFFFF)
    val PrimaryContainerLight = Color(0xFFDEE0FF)
    val OnPrimaryContainerLight = Color(0xFF000F5D)
    val SecondaryLight = Color(0xFF5B5D72)
    val OnSecondaryLight = Color(0xFFFFFFFF)
    val SecondaryContainerLight = Color(0xFFE0E1F9)
    val OnSecondaryContainerLight = Color(0xFF181A2C)
    val TertiaryLight = Color(0xFF77536D)
    val OnTertiaryLight = Color(0xFFFFFFFF)
    val TertiaryContainerLight = Color(0xFFFFD7F1)
    val OnTertiaryContainerLight = Color(0xFF2D1228)
    val ErrorLight = Color(0xFFBA1A1A)
    val OnErrorLight = Color(0xFFFFFFFF)
    val ErrorContainerLight = Color(0xFFFFDAD6)
    val OnErrorContainerLight = Color(0xFF410002)
    val BackgroundLight = Color(0xFFFFFBFF)
    val OnBackgroundLight = Color(0xFF1B1B1F)
    val SurfaceLight = Color(0xFFFFFBFF)
    val OnSurfaceLight = Color(0xFF1B1B1F)
    val SurfaceVariantLight = Color(0xFFE3E1EC)
    val OnSurfaceVariantLight = Color(0xFF46464F)
    val OutlineLight = Color(0xFF777680)

    // ---- dark ----
    val PrimaryDark = Color(0xFFBAC3FF)
    val OnPrimaryDark = Color(0xFF08218A)
    val PrimaryContainerDark = Color(0xFF293CA0)
    val OnPrimaryContainerDark = Color(0xFFDEE0FF)
    val SecondaryDark = Color(0xFFC4C5DD)
    val OnSecondaryDark = Color(0xFF2D2F42)
    val SecondaryContainerDark = Color(0xFF434559)
    val OnSecondaryContainerDark = Color(0xFFE0E1F9)
    val TertiaryDark = Color(0xFFE6BAD7)
    val OnTertiaryDark = Color(0xFF44263D)
    val TertiaryContainerDark = Color(0xFF5D3C54)
    val OnTertiaryContainerDark = Color(0xFFFFD7F1)
    val ErrorDark = Color(0xFFFFB4AB)
    val OnErrorDark = Color(0xFF690005)
    val ErrorContainerDark = Color(0xFF93000A)
    val OnErrorContainerDark = Color(0xFFFFDAD6)
    val BackgroundDark = Color(0xFF121318)
    val OnBackgroundDark = Color(0xFFE4E1E6)
    val SurfaceDark = Color(0xFF121318)
    val OnSurfaceDark = Color(0xFFE4E1E6)
    val SurfaceVariantDark = Color(0xFF46464F)
    val OnSurfaceVariantDark = Color(0xFFC7C5D0)
    val OutlineDark = Color(0xFF91909A)

    // ---- launcher ----
    val LauncherBackground = Color(0xFF4A5BC4)
}
