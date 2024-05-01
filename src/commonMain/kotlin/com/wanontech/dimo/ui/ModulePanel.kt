package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvStartRf
import com.wanontech.dimo.ui.alpha.ModuleAlpha
import com.wanontech.dimo.ui.beta.ModuleBeta
import compose.icons.TablerIcons
import compose.icons.tablericons.AccessPoint
import compose.icons.tablericons.AccessPointOff

@Composable
fun ModulePanel(
  module: Module,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var rf by remember { mutableStateOf(module.rfStatus == RfStatus.On) }
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (module) {
      Module.ModuleDummy -> {
        Text(text = "No Module", color = Color.LightGray, modifier = Modifier.width(120.dp))
      }

      is Module.ModuleBeta -> ModuleBeta(module, enqueue)
      is Module.ModuleAlpha -> ModuleAlpha(module, updateModule, enqueue, postEvent)
      is Module.ModuleUnknown -> TODO()
    }

//    ModuleAlpha(Module.ModuleAlpha(ModuleType.TDD, ""), updateModule, enqueue, postEvent)

    IconToggleButton(
      enabled = module != Module.ModuleDummy,
      checked = rf,
      onCheckedChange = {
        rf = it
        enqueue(MessageAlpha(RecvPktType.RecvStartRf, MessageRecvStartRf(rfEnable = it)))
      },
    ) {
      Icon(
        imageVector = if (rf) TablerIcons.AccessPoint else TablerIcons.AccessPointOff,
        tint = if (rf) Color.Green else Color.DarkGray,
        contentDescription = null,
      )
    }
//    ModuleAlpha(Module.ModuleAlpha.None, updateModule, enqueue, postEvent)
  }
}
