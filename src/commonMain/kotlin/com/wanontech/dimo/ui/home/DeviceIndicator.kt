package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.ui.LocalDevice
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.theme.Sizes
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.IconSize

@Composable
fun DeviceIndicator(modifier: Modifier = Modifier) {
  val device = LocalDevice.current
  val updateUi = LocalUpdateUiState.current

  Row(
    modifier = modifier.padding(horizontal = Sizes.barPadding),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
  ) {
    val color =
      when {
        device.state == Device.DeviceState.Active &&
          device.licenseState != Device.LicenseState.Valid -> Colors.supportWarning

        device.state == Device.DeviceState.Active -> Colors.iconPrimary
        else -> Colors.iconOnColorDisabled
      }
    MonoIconButton(
      onClick = { updateUi(Modal.License) },
      icon = "data-blob",
      iconSize = IconSize.Expressive,
      color = color,
      gap = GapSize.Compact,
    )
  }
}
