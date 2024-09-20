package com.wanontech.dimo.ui.home.widget

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.board.alpha.toggleRf
import com.wanontech.dimo.board.beta.toggleRf
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.AdjustmentsHorizontal
import compose.icons.tablericons.Bolt
import compose.icons.tablericons.BoltOff

@Composable
fun BoardActions(modifier: Modifier = Modifier) {
  val board = LocalBoard.current
  val enqueue = LocalEnqueue.current
  val updateUi = LocalUpdateUiState.current

  Column(
    modifier =
      modifier
        .background(
          color = Colors.container,
          shape = MaterialTheme.shapes.extraSmall,
        ).border(
          width = 1.dp,
          color = Colors.background,
          shape = MaterialTheme.shapes.extraSmall,
        ),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceBetween,
  ) {
    IconButton(
      onClick = {
        when (board) {
          is Board.BoardAlpha -> board.toggleRf(enqueue)
          is Board.BoardBeta -> board.toggleRf(enqueue)
          else -> {}
        }
      },
      enabled = board.active,
      modifier =
        Modifier
          .size(Sizes.buttonBigger)
          .background(
            color = if (board.active) Colors.background else Colors.container,
            shape = MaterialTheme.shapes.extraSmall,
          ),
    ) {
      Crossfade(targetState = board.rfStatus) { rf ->
        if (rf == RfStatus.Off || rf == RfStatus.Unknown) {
          Icon(
            imageVector = TablerIcons.BoltOff,
            contentDescription = null,
            tint = Colors.idle,
            modifier = Modifier.size(Sizes.iconBigger),
          )
        } else {
          Icon(
            imageVector = TablerIcons.Bolt,
            contentDescription = null,
            tint = Colors.active,
            modifier = Modifier.size(Sizes.iconBigger),
          )
        }
      }
    }

    SyncSwitcher()

    IconButton(
      onClick = {
        updateUi(Modal.BoardConfig)
      },
      enabled = board.active,
      modifier =
        Modifier
          .size(Sizes.buttonBigger)
          .background(
            color = if (board.active) Colors.background else Colors.container,
            shape = MaterialTheme.shapes.extraSmall,
          ),
    ) {
      Icon(
        imageVector = TablerIcons.AdjustmentsHorizontal,
        contentDescription = null,
        tint = if (board.active) Colors.active else Colors.idle,
        modifier = Modifier.size(Sizes.iconBigger),
      )
    }
  }
}
