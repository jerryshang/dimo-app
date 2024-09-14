package com.wanontech.dimo.ui

import DevicePanel
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.aria_history
import com.wanontech.dimo.ui.events.EventsBar
import com.wanontech.dimo.ui.prefs.PreferencesEditInvoker
import com.wanontech.dimo.ui.theme.colorGrey100
import compose.icons.TablerIcons
import compose.icons.tablericons.Stack
import kotlinx.coroutines.flow.StateFlow
import org.jetbrains.compose.resources.stringResource

@Composable
fun TopBar(
  deviceStream: StateFlow<Device>,
  moduleStream: StateFlow<Module>,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  enqueueRaw: (String) -> Unit,
  postString: (Event.Type, String) -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  pollingState: PollingState,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  updateModuleType: (ModuleType) -> Unit,
  navigate: (ScreenState) -> Unit,
  modifier: Modifier = Modifier,
) {
  val device by deviceStream.collectAsState()
  val module by moduleStream.collectAsState()

  val layout = LocalUiState.current

  Row(
    modifier =
      modifier
        .fillMaxWidth()
        .background(colorGrey100, shape = RectangleShape),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    PreferencesEditInvoker(modifier = Modifier)

    IconButton(
      onClick = { navigate(ScreenState.History(false)) },
    ) {
      Icon(
        imageVector = TablerIcons.Stack,
        contentDescription = stringResource(Res.string.aria_history),
        modifier = Modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
      )
    }

    DevicePanel(device = device, enqueue = enqueue, modifier = Modifier.requiredWidth(160.dp))

    if (layout.events == EventsLayoutMode.Fixed) {
      EventsBar(Modifier.weight(1f))
    } else {
      Spacer(Modifier.weight(1f))
    }

    ModulePanel(
      module = module,
      updateModule = updateModule,
      enqueue = enqueue,
      enqueueRaw = enqueueRaw,
      postEvent = { postString(Event.Type.Info, it) },
      prefs = prefs,
      updatePrefs = updatePrefs,
      pollingState = pollingState,
      updatePollingState = updatePollingState,
      updateModuleType = updateModuleType,
      modifier = Modifier.padding(horizontal = 8.dp),
    )
  }
}
