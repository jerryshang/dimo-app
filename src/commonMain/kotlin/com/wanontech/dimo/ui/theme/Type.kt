package com.wanontech.dimo.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import dev.tireless.meh.theme.PlexSansSCFontFamily

// Default Material 3 typography values
val baseline = Typography()

@Composable
fun PlexTypography() =
  Typography(
    displayLarge = baseline.displayLarge.copy(fontFamily = PlexSansSCFontFamily()),
    displayMedium = baseline.displayMedium.copy(fontFamily = PlexSansSCFontFamily()),
    displaySmall = baseline.displaySmall.copy(fontFamily = PlexSansSCFontFamily()),
    headlineLarge = baseline.headlineLarge.copy(fontFamily = PlexSansSCFontFamily()),
    headlineMedium = baseline.headlineMedium.copy(fontFamily = PlexSansSCFontFamily()),
    headlineSmall = baseline.headlineSmall.copy(fontFamily = PlexSansSCFontFamily()),
    titleLarge = baseline.titleLarge.copy(fontFamily = PlexSansSCFontFamily()),
    titleMedium = baseline.titleMedium.copy(fontFamily = PlexSansSCFontFamily()),
    titleSmall = baseline.titleSmall.copy(fontFamily = PlexSansSCFontFamily()),
    bodyLarge = baseline.bodyLarge.copy(fontFamily = PlexSansSCFontFamily()),
    bodyMedium = baseline.bodyMedium.copy(fontFamily = PlexSansSCFontFamily()),
    bodySmall = baseline.bodySmall.copy(fontFamily = PlexSansSCFontFamily()),
    labelLarge = baseline.labelLarge.copy(fontFamily = PlexSansSCFontFamily()),
    labelMedium = baseline.labelMedium.copy(fontFamily = PlexSansSCFontFamily()),
    labelSmall = baseline.labelSmall.copy(fontFamily = PlexSansSCFontFamily()),
  )
