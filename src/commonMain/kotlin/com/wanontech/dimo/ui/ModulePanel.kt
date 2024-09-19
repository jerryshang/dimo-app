package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.ui.alpha.ModuleAlpha
import com.wanontech.dimo.ui.beta.ModuleBeta

@Composable
fun ModulePanel(
  board: Board,
  updateModule: (Board) -> Unit,
  enqueue: (MessageContent) -> Unit,
  enqueueRaw: (String) -> Unit,
  updatePrefs: (UserPreferences) -> Unit,
  pollingState: PollingState,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  updateModuleType: (MountableType) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (board) {
      Board.BoardDummy ->
        ModuleStandby(updateModuleType)

      is Board.BoardBeta ->
        ModuleBeta(
          board = board,
          enqueue = enqueue,
          updatePrefs = updatePrefs,
          pollingState = pollingState,
          updatePollingState = updatePollingState,
        )

      is Board.BoardAlpha ->
        ModuleAlpha(
          board = board,
          updateModule = updateModule,
          enqueue = enqueue,
          enqueueRaw = enqueueRaw,
        )

      is Board.BoardUnknown -> TODO()
    }
  }
}
