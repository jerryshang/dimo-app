package com.wanontech.dimo.ui

import DevicePanel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TopBar(
  deviceStream: StateFlow<Device>,
  moduleStream: StateFlow<Module>,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  debug: Boolean,
  toggleDebug: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  val device by deviceStream.collectAsState()
  val module by moduleStream.collectAsState()
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    DevicePanel(device = device, debug = debug, enableDebug = { toggleDebug(true) })
    ModulePanel(
      module = module,
      updateModule = updateModule,
      enqueue = enqueue,
      postEvent = postEvent,
      debug = debug,
      disableDebug = { toggleDebug(false) },
      modifier = Modifier.weight(1.0f),
    )
  }
}
