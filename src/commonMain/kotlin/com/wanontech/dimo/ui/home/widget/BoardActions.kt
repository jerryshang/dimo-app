package com.wanontech.dimo.ui.home.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.alpha.toggleRf
import com.wanontech.dimo.board.beta.toggleRf
import com.wanontech.dimo.board.gamma.toggleRf
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.ui.LocalActiveSubjects
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalUpdateBoard
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme

@Composable
fun BoardActions(modifier: Modifier = Modifier) {
  val board = LocalBoard.current
  val updateBoard = LocalUpdateBoard.current
  val activeSubjects = LocalActiveSubjects.current
  val enqueue = LocalEnqueue.current
  val updateUi = LocalUpdateUiState.current

  Column(
    modifier = modifier.background(color = MehTheme.colors.layer01OnMap),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    ToggleIconButton(
      onClick = {
        when (board) {
          is Board.BoardAlpha -> board.toggleRf(enqueue)
          is Board.BoardBeta -> board.toggleRf(enqueue)
          is BoardGamma -> board.toggleRf(enqueue, board, updateBoard, activeSubjects)
          else -> {}
        }
      },
      size = ControlSize.Medium,
      iconSize = IconSize.Expressive,
      enabled = board.active,
      state = board.rfStatus != RfStatus.Off && board.rfStatus != RfStatus.Unknown,
      on = Pair(true, "flash--off"),
      off = Pair(false, "flash"),
      gap = GapSize.Compact,
    )

    SyncSwitcher()

    MonoIconButton(
      onClick = {
        updateUi(Modal.BoardConfig)
      },
      icon = "settings--adjust",
      iconSize = IconSize.Expressive,
      size = ControlSize.Medium,
      enabled = board.active,
      gap = GapSize.Compact,
    )
  }
}
