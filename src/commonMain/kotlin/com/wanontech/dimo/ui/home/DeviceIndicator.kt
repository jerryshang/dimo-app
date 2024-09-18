package com.wanontech.dimo.ui.home

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.ui.LocalDevice
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.AlertCircle
import compose.icons.tablericons.InfoCircle
import compose.icons.tablericons.Mask
import compose.icons.tablericons.MaskOff

@Composable
fun DeviceIndicator(modifier: Modifier = Modifier) {
  val device = LocalDevice.current
  val updateUi = LocalUpdateUiState.current

  Row(
    modifier = modifier.padding(horizontal = Sizes.barPadding),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
  ) {
    if (device.state == Device.DeviceState.Active) {
      Crossfade(
        targetState = device.licenseState,
        modifier = Modifier.clickable { updateUi(Modal.License) },
      ) { state ->
        if (state != Device.LicenseState.Valid) {
          Icon(
            imageVector = TablerIcons.AlertCircle,
            contentDescription = null,
            tint = Colors.warning,
            modifier = Modifier.size(Sizes.icon),
          )
        } else {
          Icon(
            imageVector = TablerIcons.InfoCircle,
            contentDescription = null,
            tint = Colors.Dark.idle,
            modifier = Modifier.size(Sizes.icon),
          )
        }
      }
    }

    Crossfade(targetState = device.state) { state ->
      if (state == Device.DeviceState.Active) {
        Icon(
          imageVector = TablerIcons.Mask,
          contentDescription = null,
          tint = Colors.Dark.emphasized,
          modifier = Modifier.size(Sizes.icon),
        )
      } else {
        Icon(
          imageVector = TablerIcons.MaskOff,
          contentDescription = null,
          tint = Colors.Dark.idle,
          modifier = Modifier.size(Sizes.icon),
        )
      }
    }
  }
}
