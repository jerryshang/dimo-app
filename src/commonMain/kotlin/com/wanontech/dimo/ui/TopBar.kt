package com.wanontech.dimo.ui

import DevicePanel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.MR
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TopBar(
  deviceStream: StateFlow<Device>,
  moduleStream: StateFlow<Module>,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  events: List<Event>,
  postEvent: (String) -> Unit,
  debug: Boolean,
  toggleDebug: (Boolean) -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  updateModuleType: (ModuleType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val device by deviceStream.collectAsState()
  val module by moduleStream.collectAsState()
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    PreferencesEdit(prefs = prefs, updatePrefs = updatePrefs)
    DevicePanel(device = device, debug = debug, enableDebug = { toggleDebug(true) })
    EventsPanel(events = events, modifier = Modifier.weight(0.8f).padding(4.dp))
    if (prefs.experimental.enableMock) {
      Text(
        text = stringResource(MR.strings.prompt_module_mock),
        modifier = Modifier.width(120.dp),
        color = MaterialTheme.colorScheme.onPrimary,
      )
    } else {
      ModulePanel(
        module = module,
        updateModule = updateModule,
        enqueue = enqueue,
        postEvent = postEvent,
        prefs = prefs,
        debug = debug,
        disableDebug = { toggleDebug(false) },
        updateModuleType = updateModuleType,
        modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
      )
    }
  }
}
