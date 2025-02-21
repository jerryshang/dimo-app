package com.wanontech.dimo.ui.home.widget

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import com.wanontech.dimo.board.alpha.toggleRf
import com.wanontech.dimo.board.beta.toggleRf
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
// import com.wanontech.dimo.ui.theme.Colors
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize

@Composable
fun BoardActions(modifier: Modifier = Modifier) {
  val board = LocalBoard.current
  val enqueue = LocalEnqueue.current
  val updateUi = LocalUpdateUiState.current

  Column(
    modifier =
      modifier.background(
        color = Colors.layer01.copy(alpha = 0.8f),
        shape = RectangleShape,
      ),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    ToggleIconButton(
      onClick = {
        when (board) {
          is Board.BoardAlpha -> board.toggleRf(enqueue)
          is Board.BoardBeta -> board.toggleRf(enqueue)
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
