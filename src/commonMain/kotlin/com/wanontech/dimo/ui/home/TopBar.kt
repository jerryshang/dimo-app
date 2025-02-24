package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.Screen
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing

@Composable
fun TopBar(modifier: Modifier = Modifier) {
  Row(
    modifier = LocalBorder.current then modifier.background(Colors.background),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val prefs = LocalPrefs.current
    val updateUi = LocalUpdateUiState.current

    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      MainMenu(modifier = Modifier.width(200.dp))
    } else {
      ClockBar(modifier = Modifier.padding(horizontal = Spacing.spacing04.dp)) // 12 for 40 height
    }

    // 768-200-160-120 = 288
    BoardIndicator(
      modifier = Modifier.weight(1.0f),
    )

    Row(
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      UpdaterInvoker(modifier = Modifier)

      DeviceIndicator(modifier = Modifier)

      CloudIndicator(modifier = Modifier.padding(horizontal = Spacing.spacing03.dp))

      if (prefs.ui.layout == UserPreferences.Layout.Default) {
        Box(
          modifier =
            Modifier
              .fillMaxHeight()
              .padding(vertical = Spacing.spacing02.dp)
              .width(1.dp)
              .background(Colors.borderSubtle00),
        )
        ClockBar(modifier = Modifier)
      }

      Box(
        modifier =
          Modifier
            .fillMaxHeight()
            .padding(vertical = Spacing.spacing02.dp)
            .width(1.dp)
            .background(Colors.borderSubtle00),
      )

      if (prefs.ui.layout == UserPreferences.Layout.Next) {
        MonoIconButton(
          onClick = { updateUi(Screen.History(currentOnly = false, popup = true)) },
          icon = "data--base--alt",
          iconSize = IconSize.Expressive,
          gap = GapSize.Compact,
        )
        MonoIconButton(
          onClick = { updateUi(Modal.Prefs) },
          icon = "overflow-menu--horizontal",
          iconSize = IconSize.Expressive,
          gap = GapSize.Compact,
        )
      }
    }
  }
}
