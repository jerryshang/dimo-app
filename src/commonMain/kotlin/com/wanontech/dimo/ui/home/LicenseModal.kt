package com.wanontech.dimo.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.device.DeviceLicenseUpdate
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_device_id
import com.wanontech.dimo.resources.label_license
import com.wanontech.dimo.resources.label_update_license
import com.wanontech.dimo.resources.title_device
import com.wanontech.dimo.ui.LocalDevice
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.components.ScreenModal
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.device.stringRes
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Sizes.dialogBarHeight
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.Checks
import compose.icons.tablericons.License
import compose.icons.tablericons.X
import fmtHex
import org.jetbrains.compose.resources.stringResource

@Composable
fun LicenseModal() {
  val modal = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current
  val device = LocalDevice.current
  val enqueue = LocalEnqueue.current

  AnimatedVisibility(modal == Modal.License) {
    ScreenModal {
      Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(color = Colors.Dark.background)
              .requiredHeight(dialogBarHeight)
              .semantics {
                contentDescription = "license screen header"
              },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = TablerIcons.License,
            contentDescription = null,
            tint = Colors.Dark.active,
            modifier = Modifier.padding(Sizes.colGutter).size(Sizes.icon),
          )
          Text(
            text = stringResource(Res.string.title_device),
            style = Types.dialog,
            color = Colors.Dark.active,
            modifier = Modifier.padding(Sizes.colGutter),
          )

          Spacer(Modifier.weight(1.0f))

          SlimIconButton(
            onClick = { updateUi(Modal.None) },
            icon = TablerIcons.X,
            tint = Colors.Dark.idle,
          )
        }

        HorizontalDivider(
          thickness = 1.dp,
        )

        Column(modifier = Modifier.fillMaxSize().padding(Sizes.containerPadding)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(Res.string.label_device_id),
              modifier = Modifier.requiredWidth(120.dp),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(text = device.id.encodeToByteArray().fmtHex(chunkSize = 2, separator = ":"))
          }

          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(Res.string.label_license),
              modifier = Modifier.requiredWidth(120.dp),
              style = MaterialTheme.typography.titleMedium,
            )
            Text(text = stringResource(device.licenseState.stringRes()))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = device.expiredAt.toString())
          }

          Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            var code by remember { mutableStateOf("") }
            Text(
              text = stringResource(Res.string.label_update_license),
              modifier = Modifier.requiredWidth(120.dp),
              style = MaterialTheme.typography.titleMedium,
            )
            SlimTextField(
              value = code,
              onValueChange = { code = it },
              modifier = Modifier.weight(1.0f),
            )
            IconButton(
              onClick = {
                enqueue(DeviceLicenseUpdate(code))
              },
              modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
              enabled = code.isNotBlank(),
            ) {
              Icon(
                imageVector = TablerIcons.Checks,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }
    }
  }
}
