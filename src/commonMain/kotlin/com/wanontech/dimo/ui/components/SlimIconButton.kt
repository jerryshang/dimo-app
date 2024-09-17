package com.wanontech.dimo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Spacings

@Composable
fun SlimIconButton(
  icon: ImageVector,
  tint: Color = Colors.active,
  tooltip: String? = null,
  onClick: () -> Unit,
) {
  var offsetX by remember { mutableStateOf(0) }
  var offsetY by remember { mutableStateOf(0) }
  var iconHeight by remember { mutableStateOf(0) }
  val interactionSource = remember { MutableInteractionSource() }
  val showTooltip by interactionSource.collectIsHoveredAsState()

  CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Sizes.interactive) {
    IconButton(
      onClick = onClick,
      modifier =
        Modifier
          .size(Sizes.interactive)
          .onGloballyPositioned { coordinates ->
            val position = coordinates.positionInParent()
            offsetX = position.x.toInt()
            offsetY = position.y.toInt()
            iconHeight = coordinates.size.height
          }.hoverable(interactionSource),
    ) {
      Icon(
        modifier = Modifier.size(Sizes.icon),
        imageVector = icon,
        contentDescription = tooltip,
        tint = tint,
      )
      if (tooltip != null && showTooltip) {
        Popup(
          offset = IntOffset(offsetX, offsetY + iconHeight + 12),
          properties = PopupProperties(focusable = false),
        ) {
          Box(modifier = Modifier.background(Colors.widget).padding(Spacings.spacing02)) {
            Text(
              text = tooltip,
              color = Colors.Dark.idle,
            )
          }
        }
      }
    }
  }
}
