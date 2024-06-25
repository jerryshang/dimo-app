package com.wanontech.dimo.ui.beta

import BandPowerInvoker
import CellConfigInvoker
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.beta.CellState
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.lmt.MessageSetAdminStateCfg
import com.wanontech.dimo.ui.theme.colorStateActive
import compose.icons.TablerIcons
import compose.icons.tablericons.AccessPoint
import compose.icons.tablericons.AccessPointOff

@Composable
fun ModuleBeta(
  module: Module.ModuleBeta,
  enqueue: (MessageContent) -> Unit = {},
  postEvent: (String) -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  pollingState: PollingState,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    var cellActivated by remember(
      module.active,
      module.cellState,
    ) { mutableStateOf(module.cellState == CellState.Activated) }

//    if (module.cellRtCfg.band != Band.Unspecified && module.cellRtCfg.band != Band.Unknown) {
//      Text(
//        text = "${module.cellRtCfg.band} ${module.cellRtCfg.dlEarfcn}",
//        color = MaterialTheme.colorScheme.onPrimary,
//        style = MaterialTheme.typography.labelMedium,
//      )
//    }

    DuplexModeDialog(module = module, enqueue = enqueue)

    SyncModeSwitcher(
      module = module,
      syncMode = module.syncMode,
      enqueue = enqueue,
    )

    CellConfigInvoker(
      module = module,
      enqueue = enqueue,
      prefs = prefs,
      updatePrefs = updatePrefs,
      pollingState = pollingState,
      updatePollingState = updatePollingState,
    )

    if (prefs.experimental.enableEngineering) {
      BandPowerInvoker(
        module = module,
        enqueue = enqueue,
        postEvent = postEvent,
      )

      DebugMenu(
        module = module,
        enqueue = enqueue,
      )
    }

    if (module.arfcnState.band.isActive()) {
      Text(
        text = "${module.arfcnState.band} ${module.arfcnState.current}",
        color = if (cellActivated && module.active) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.outline,
        style = MaterialTheme.typography.labelMedium,
      )
    }

    IconToggleButton(
      enabled = module.active,
      checked = cellActivated,
      onCheckedChange = {
        cellActivated = !cellActivated
        enqueue(
          MessageSetAdminStateCfg(
            workAdminState =
              if (it) {
                if (module.sysMode == SysMode.TDD) {
                  MessageSetAdminStateCfg.WorkAdminState.ActivationAndSync
                } else {
                  MessageSetAdminStateCfg.WorkAdminState.Activation
                }
              } else {
                MessageSetAdminStateCfg.WorkAdminState.Deactivation
              },
          ),
        )
      },
    ) {
      Icon(
        imageVector = if (cellActivated && module.active) TablerIcons.AccessPoint else TablerIcons.AccessPointOff,
        tint = if (cellActivated && module.active) colorStateActive else MaterialTheme.colorScheme.outline,
        contentDescription = null,
        modifier = Modifier.size(32.dp),
      )
    }
  }
}
