package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.Flask

@Composable
fun PrefLabel(
  text: String,
  modifier: Modifier = Modifier,
  experimental: Boolean = false,
) {
  val prefs = LocalPrefs.current
  Row(
    modifier = modifier.widthIn(min = Sizes.label),
    verticalAlignment = Alignment.Bottom,
  ) {
    Text(
      text = text,
      modifier = Modifier,
      style = MaterialTheme.typography.bodyLarge,
      color = if (prefs.ui.layout == UserPreferences.Layout.Next) Color.White else Color.Unspecified,
    )
    if (experimental) {
      Icon(
        imageVector = TablerIcons.Flask,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.outline,
        modifier = Modifier.requiredSize(16.dp),
      )
    }
  }
}
