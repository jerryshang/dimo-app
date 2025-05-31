package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.defaults
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.ui.LocalDevice
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.Screen
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing

@Composable
fun TopBar(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val device = LocalDevice.current

  Row(
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier.background(MehTheme.colors.background),
  ) {
    val updateUi = LocalUpdateUiState.current

    ClockBar(modifier = Modifier.padding(horizontal = Spacing.spacing04))

    // 768-200-160-120 = 288
    BoardIndicator(
      modifier = Modifier.weight(1.0f),
    )

    Row(
      modifier = Modifier,
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (prefs.cloudData.enabled) {
        CloudIndicator(modifier = Modifier)
      }

      if (defaults.updater.featEnabled) {
        UpdaterInvoker(modifier = Modifier)
      }

      if (device.state == Device.DeviceState.Active) {
        DeviceIndicator(modifier = Modifier)
      }

      Spacer(
        Modifier
          .padding(vertical = Spacing.spacing02)
          .width(1.dp)
          .background(MehTheme.colors.borderSubtle00),
      )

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
