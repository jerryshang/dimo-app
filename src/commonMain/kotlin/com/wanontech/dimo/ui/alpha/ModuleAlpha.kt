package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvStartRf
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.theme.colorStateActive
import compose.icons.TablerIcons
import compose.icons.tablericons.AccessPoint
import compose.icons.tablericons.AccessPointOff

@Composable
fun ModuleAlpha(
  board: Board.BoardAlpha,
  updateModule: (Board) -> Unit,
  enqueue: (MessageContent) -> Unit,
  enqueueRaw: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    val rfOn by remember(board) { derivedStateOf { board.rfStatus == RfStatus.On } }

    // engineering
    if (prefs.engineering.engineeringEnabled) {
      DebugMessagesMenu(
        board = board,
        enqueue = enqueue,
        enqueueRaw = enqueueRaw,
        updateModule = updateModule,
      )
    }

    // current band/arfcn
    if (board.arfcnState.band != Band.Unspecified && board.arfcnState.band != Band.Unknown) {
      Text(
        text = "${board.arfcnState.band} ${board.arfcnState.current}",
        color =
          if (rfOn) {
            MaterialTheme.colorScheme.onPrimaryContainer
          } else {
            MaterialTheme.colorScheme.outline
          },
        style = MaterialTheme.typography.labelLarge,
      )
    }

    // duplex mode
    // arfcn/workmode
    ConfigDialog(
      board = board,
      enqueue = enqueue,
      modifier = Modifier.padding(horizontal = 8.dp),
    )

    // sync mode
//    if (module.active) {
    SyncModeSwitcher(
      board = board,
//        workModeConfig = module.workMode ?: MessageRecvWorkModeConfig(syncMode = SyncMode.Unknown),
      updateModule = updateModule,
      enqueue = enqueue,
      modifier = Modifier,
    )
//    }

    // rf
    IconToggleButton(
      enabled = board.active,
      checked = rfOn,
      onCheckedChange = {
        enqueue(MessageAlpha(RecvPktType.RecvStartRf, MessageRecvStartRf(rfEnable = it)))
      },
    ) {
      Icon(
        imageVector = if (rfOn) TablerIcons.AccessPoint else TablerIcons.AccessPointOff,
        tint = if (rfOn) colorStateActive else MaterialTheme.colorScheme.outline,
        contentDescription = null,
        modifier = Modifier.size(32.dp),
      )
    }
  }
}
