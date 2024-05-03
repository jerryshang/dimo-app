package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvStartRf
import compose.icons.TablerIcons
import compose.icons.tablericons.AccessPoint
import compose.icons.tablericons.AccessPointOff

@Composable
fun ModuleAlpha(
  module: Module.ModuleAlpha,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    ModuleName(module, updateModule)

    if (module.active) {
      AlphaConfigDialog(
        module = module,
        enqueue = enqueue,
      )
    }
    val rf by remember(module) { derivedStateOf { module.rfStatus == RfStatus.On } }

    IconToggleButton(
      enabled = module.active,
      checked = rf,
      onCheckedChange = {
        enqueue(MessageAlpha(RecvPktType.RecvStartRf, MessageRecvStartRf(rfEnable = it)))
      },
    ) {
      Icon(
        imageVector = if (rf) TablerIcons.AccessPoint else TablerIcons.AccessPointOff,
        tint = if (rf) Color.Green else Color.DarkGray,
        contentDescription = null,
      )
    }

    AlphaMessages(enqueue)
  }
}
