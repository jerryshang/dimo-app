package com.wanontech.dimo.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.ui.LocalDevice
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme

@Composable
fun DeviceIndicator(modifier: Modifier = Modifier) {
  val device = LocalDevice.current
  val updateUi = LocalUpdateUiState.current

  val color =
    when (device.licenseState) {
      Device.LicenseState.Valid -> Color.Unspecified
      Device.LicenseState.Expired -> MehTheme.colors.supportWarning
      else -> MehTheme.colors.iconOnColorDisabled
    }
  MonoIconButton(
    onClick = { updateUi(Modal.License) },
    icon = "certificate",
    iconSize = IconSize.Expressive,
    color = color,
    gap = GapSize.Compact,
    modifier = modifier,
  )
}
