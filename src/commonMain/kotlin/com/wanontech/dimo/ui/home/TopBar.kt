package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.ui.ModulePanel
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import kotlinx.coroutines.flow.StateFlow

@Composable
fun TopBar(
  boardStream: StateFlow<Board>,
  updateModule: (Board) -> Unit,
  enqueue: (MessageContent) -> Unit,
  enqueueRaw: (String) -> Unit,
  updatePrefs: (UserPreferences) -> Unit,
  pollingState: PollingState,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  updateModuleType: (MountableType) -> Unit,
  modifier: Modifier = Modifier,
) {
  val module by boardStream.collectAsState()

  Row(
    modifier = modifier.background(Colors.Dark.background, shape = RectangleShape),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    MainMenu(modifier = Modifier.width(200.dp))

    Spacer(Modifier.weight(1.0f))

    // 768-200-160-120 = 288
    ModulePanel(
      board = module,
      updateModule = updateModule,
      enqueue = enqueue,
      enqueueRaw = enqueueRaw,
      updatePrefs = updatePrefs,
      pollingState = pollingState,
      updatePollingState = updatePollingState,
      updateModuleType = updateModuleType,
      modifier = Modifier.padding(horizontal = 8.dp),
    )

    Spacer(Modifier.weight(1.0f))

    Row(
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(Sizes.barGutter),
    ) {
      DeviceIndicator(modifier = Modifier)

      CloudIndicator(modifier = Modifier)
    }

    VerticalDivider(thickness = 1.dp, color = Colors.divider, modifier = Modifier.height(28.dp))

    ClockBar(modifier = Modifier)
  }
}
