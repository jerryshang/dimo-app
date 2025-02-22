package com.wanontech.dimo.ui.home.widget

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ui.LocalFocusedEin
import com.wanontech.dimo.ui.LocalGridMode
import com.wanontech.dimo.ui.LocalUpdateGridMode
import com.wanontech.dimo.ui.map.GridMode
import com.wanontech.helper.dummyEin
import dev.tireless.meh.GapSize
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize

@Composable
actual fun MapActions(modifier: Modifier) {
  val focusedEin = LocalFocusedEin.current
  val gridMode = LocalGridMode.current
  val updateGridMode = LocalUpdateGridMode.current

  ToggleIconButton(
    onClick = {
      updateGridMode(if (gridMode == GridMode.Strength) GridMode.Unspecified else GridMode.Strength)
    },
    size = ControlSize.Medium,
    iconSize = IconSize.Medium,
    enabled = focusedEin != dummyEin,
    state = gridMode == GridMode.Strength,
    on = Pair(false, "assembly--reference"),
    off = Pair(true, "hexagon--vertical--outline"),
    gap = GapSize.Compact,
    offColor = Colors.supportAccent,
  )
}
