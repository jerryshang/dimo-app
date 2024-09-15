package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidthIn
import androidx.compose.foundation.layout.width
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.ui.EventsLayoutMode
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.ModulePanel
import com.wanontech.dimo.ui.events.EventsBar
import com.wanontech.dimo.ui.theme.Colors
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TopBar(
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
  modifier: Modifier = Modifier,
) {
  val module by moduleStream.collectAsState()

  val layout = LocalUiState.current

  Row(
    modifier = modifier.background(Colors.topBar, shape = RectangleShape),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    MainMenu(modifier = Modifier.width(200.dp))

    if (layout.events == EventsLayoutMode.Fixed) {
      EventsBar(Modifier.weight(1f))
    } else {
      Spacer(Modifier.weight(1f))
    }

    // 768-200-160-120 = 288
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

    DeviceBar(modifier = Modifier.fillMaxHeight().requiredWidthIn(max = 160.dp))

    VerticalDivider(thickness = 1.dp, color = Colors.divider, modifier = Modifier.height(28.dp))

    ClockBar(modifier = Modifier.fillMaxHeight().requiredWidthIn(max = 120.dp))
  }
}
