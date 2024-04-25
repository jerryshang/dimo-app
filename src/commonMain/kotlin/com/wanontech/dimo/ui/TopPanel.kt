package com.wanontech.dimo.ui

import ServingCellCfgInfoButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.beta.CellState
import com.wanontech.dimo.ui.beta.DuplexMode
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.AngleDoubleDown
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TopBar(
  deviceStream: StateFlow<Device>,
  moduleStream: StateFlow<Module>,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val device by deviceStream.collectAsState()
  val module by moduleStream.collectAsState()
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    DevicePanel(device, modifier = Modifier.weight(1.0f))
    ModulePanel(module, enqueue, modifier = Modifier.weight(1.0f))
  }
}

@Composable
fun DevicePanel(
  device: Device,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.Start,
    verticalArrangement = Arrangement.Center,
  ) {
    when (device) {
      Device.Dummy -> {
        Text("Waiting for device")
      }

      else -> {
        Text(text = device.type.name)
        if (device.state != Device.DeviceState.Unknown) {
          Text(text = device.state.name)
        }
      }
    }
  }
}

@Composable
fun ModulePanel(
  module: Module,
  enqueue: (MessageContent) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (module) {
      is Module.ModuleBeta -> {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.Center,
        ) {
          DuplexMode(module.sysMode, enqueue = enqueue)
          Text(text = module.cellState.toString())
        }
        if (module.cellState != CellState.Unknown) {
          ServingCellCfgInfoButton {
            enqueue(it)
          }
        }
      }

      Module.ModuleDummy -> {
        Text("Waiting for module")
      }

      is Module.ModuleAlpha -> {
        Row(
          horizontalArrangement = Arrangement.Center,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(text = module.type.toString())
          Switch(checked = module.enabled, onCheckedChange = {})
          IconButton({
            enqueue(
              MessageAlpha(
                type = RecvPktType.RecvNowPara,
                body = MessageRecvNowPara(nowType = RecvPktType.RecvRfPara),
              ),
            )
          }) {
            Icon(
              imageVector = FontAwesomeIcons.Solid.AngleDoubleDown,
              "fetch settings",
              modifier = Modifier.size(24.dp),
            )
          }
        }
      }

      is Module.ModuleUnknown -> TODO()
    }
  }
}
