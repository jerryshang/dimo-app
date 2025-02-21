package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wanontech.dimo.device.DeviceLicenseUpdate
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_device_id
import com.wanontech.dimo.resources.label_license
import com.wanontech.dimo.resources.label_update_license
import com.wanontech.dimo.resources.prompt_device
import com.wanontech.dimo.resources.title_device
import com.wanontech.dimo.ui.LocalDevice
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.FormLabel
import dev.tireless.meh.Input
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.PassiveModal
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography.bodyCompact01
import dev.tireless.meh.theme.sizeModalFit
import fmtHex
import org.jetbrains.compose.resources.stringResource

@Composable
fun LicenseModal(modifier: Modifier = Modifier) {
  val modal = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current
  val device = LocalDevice.current
  val enqueue = LocalEnqueue.current

  PassiveModal(
    visible = modal == Modal.License,
    title = stringResource(Res.string.title_device),
    onDismiss = { updateUi(Modal.None) },
    modifier = modifier.width(sizeModalFit),
    label = stringResource(Res.string.prompt_device),
  ) {
    Column(
      modifier = LocalBorder.current then modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(Spacing.spacing03.dp),
    ) {
      FormLabel(text = stringResource(Res.string.label_device_id))
      Text(
        text = device.id.encodeToByteArray().fmtHex(chunkSize = 2, separator = ":"),
        size = ControlSize.Medium,
        style = bodyCompact01,
      )
    }

    Column(
      modifier = LocalBorder.current then modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(Spacing.spacing03.dp),
    ) {
      FormLabel(text = stringResource(Res.string.label_license))
      Text(
        text =
          stringResource(device.licenseState.stringRes()) +
            if (device.licenseState == Device.LicenseState.Unknown) "" else " " + device.expiredAt,
        size = ControlSize.Medium,
        style = bodyCompact01,
      )
    }

    Column(
      modifier = LocalBorder.current then modifier.fillMaxWidth(),
      verticalArrangement = Arrangement.spacedBy(Spacing.spacing03.dp),
    ) {
      var code by remember { mutableStateOf("") }
      FormLabel(text = stringResource(Res.string.label_update_license))
      Row {
        Input(
          value = code,
          onValueChange = { code = it },
          modifier = Modifier.weight(1.0f),
        )
        MonoIconButton(
          onClick = {
            enqueue(DeviceLicenseUpdate(code))
          },
          size = ControlSize.Medium,
          iconSize = IconSize.Expressive,
          icon = "chevron--right",
        )
      }
    }
  }
}
