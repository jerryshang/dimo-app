package com.wanontech.dimo.ui.beta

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
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.beta.CellState
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.module.beta.lmt.MessageSetAdminStateCfg
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.theme.colorStateActive
import compose.icons.TablerIcons
import compose.icons.tablericons.AccessPoint
import compose.icons.tablericons.AccessPointOff

@Composable
fun ModuleBeta(
  board: Board.BoardBeta,
  enqueue: (MessageContent) -> Unit = {},
  updatePrefs: (UserPreferences) -> Unit,
  pollingState: PollingState,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    var cellActivated by remember(
      board.active,
      board.cellState,
    ) { mutableStateOf(board.cellState == CellState.Activated) }

    // engineering
    if (prefs.engineering.engineeringEnabled) {
      DebugMenu(
        board = board,
        enqueue = enqueue,
      )
    }

    // current band/arfcn
    if (board.arfcnState.band.isActive()) {
      Text(
        text = "${board.arfcnState.band} ${board.arfcnState.current}",
        color = if (cellActivated && board.active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.outline,
        style = MaterialTheme.typography.labelMedium,
      )
    }

    // duplex mode
    DuplexModeDialog(board = board, enqueue = enqueue)

    // sync mode
    SyncModeSwitcher(
      board = board,
      syncMode = board.syncMode,
      enqueue = enqueue,
    )

    // arfcn/workmode
    CellConfigInvoker(
      board = board,
      enqueue = enqueue,
      prefs = prefs,
      updatePrefs = updatePrefs,
      pollingState = pollingState,
      updatePollingState = updatePollingState,
    )

    // rf
    IconToggleButton(
      enabled = board.active,
      checked = cellActivated,
      onCheckedChange = {
        cellActivated = !cellActivated
        enqueue(
          MessageSetAdminStateCfg(
            workAdminState =
              if (it) {
                if (board.sysMode == SysMode.TDD) {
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
        imageVector = if (cellActivated && board.active) TablerIcons.AccessPoint else TablerIcons.AccessPointOff,
        tint = if (cellActivated && board.active) colorStateActive else MaterialTheme.colorScheme.outline,
        contentDescription = null,
        modifier = Modifier.size(32.dp),
      )
    }
  }
}
