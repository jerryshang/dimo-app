package com.wanontech.dimo.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes

@Composable
fun SlimIconButton(
  icon: ImageVector,
  tint: Color = Colors.Neutral.elementActive,
  contentDescription: String? = null,
  onClick: () -> Unit,
) {
  CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Sizes.interactive) {
    IconButton(onClick = onClick, modifier = Modifier.size(Sizes.interactive)) {
      Icon(
        modifier = Modifier.size(Sizes.icon),
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
      )
    }
  }
}
