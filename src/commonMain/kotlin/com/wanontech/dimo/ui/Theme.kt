package com.wanontech.dimo.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.UserPreferences
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.gray90Colors
import dev.tireless.meh.theme.whiteColors

// map elements
val colorMapLine = Color.LightGray
val colorMapText = Color.White
val colorMapTextBackground = Color.Transparent
val colorMapTileBorder = Color.White.copy(alpha = 0.2f)
val colorMapTileBackground = Color(0x00F04A00)
val colorMapIconBackground = Color.LightGray.copy(alpha = 0.6f)

@Composable
fun AppTheme(
  theme: UserPreferences.Theme = UserPreferences.Theme.System,
  outline: Boolean = false,
  content: @Composable () -> Unit,
) {
  MehTheme(
    colors =
      when (theme) {
        UserPreferences.Theme.System -> if (isSystemInDarkTheme()) gray90Colors else whiteColors
        UserPreferences.Theme.Light -> whiteColors
        UserPreferences.Theme.Dark -> gray90Colors
      },
    outline = outline,
    content = content,
  )
}
