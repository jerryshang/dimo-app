package com.wanontech.dimo.ui.home.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.Screen
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.Colors.layer01OnMap
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize

@Composable
fun DataActions(modifier: Modifier = Modifier) {
  val updateUi = LocalUpdateUiState.current

  Column(
    modifier = modifier.background(color = layer01OnMap),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    MonoIconButton(
      onClick = {
        updateUi(Screen.History(currentOnly = false))
      },
      icon = "document--multiple-01",
      size = ControlSize.Medium,
      iconSize = IconSize.Expressive,
      gap = GapSize.Compact,
    )
    MonoIconButton(
      onClick = {
        updateUi(Screen.History(currentOnly = false))
      },
      icon = "identification",
      size = ControlSize.Medium,
      iconSize = IconSize.Expressive,
      gap = GapSize.Compact,
    )
    MonoIconButton(
      onClick = {
        updateUi(Modal.Events)
      },
      icon = "result",
      size = ControlSize.Medium,
      iconSize = IconSize.Expressive,
      gap = GapSize.Compact,
    )
  }
}
