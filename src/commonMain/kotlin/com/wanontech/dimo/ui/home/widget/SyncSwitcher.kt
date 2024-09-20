package com.wanontech.dimo.ui.home.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.alpha.setSyncMode
import com.wanontech.dimo.board.beta.setSyncMode
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.SyncMode
import com.wanontech.dimo.module.alpha.ap.MessageRecvWorkModeConfig
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalUpdateBoard
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.FontAwesomeIcons
import compose.icons.TablerIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower
import compose.icons.tablericons.ArrowsUpDown
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Run
import compose.icons.tablericons.Satellite
import com.wanontech.dimo.module.alpha.SyncMode as AlphaSyncMode
import com.wanontech.dimo.module.beta.SyncMode as BetaSyncMode

@Composable
fun SyncSwitcher() {
  val board = LocalBoard.current
  val updateBoard = LocalUpdateBoard.current
  val enqueue = LocalEnqueue.current

  val setSyncMode: (mode: SyncMode) -> Unit = { mode ->
    when (board) {
      is Board.BoardAlpha -> {
        val workMode = board.workMode ?: MessageRecvWorkModeConfig()
        updateBoard(board.copy(workMode = workMode.copy(syncMode = mode.alpha())))
        board.setSyncMode(mode, enqueue)
      }

      is Board.BoardBeta -> {
        updateBoard(board.copy(syncMode = mode.beta()))
        board.setSyncMode(mode, enqueue)
      }

      else -> {}
    }
  }

  val syncMode: SyncMode =
    when (board) {
      is Board.BoardAlpha ->
        when (board.workMode?.syncMode) {
          AlphaSyncMode.Free -> SyncMode.Free
          AlphaSyncMode.Gps -> SyncMode.Gps
          AlphaSyncMode.Sniffer -> SyncMode.Air
          else -> SyncMode.Unspecified
        }

      is Board.BoardBeta ->
        when (board.syncMode) {
          BetaSyncMode.Air -> SyncMode.Air
          BetaSyncMode.Gps -> SyncMode.Gps
          BetaSyncMode.Unknown -> SyncMode.Unspecified
        }

      else -> SyncMode.Unspecified
    }

  val availableModes =
    when (board) {
      is Board.BoardAlpha -> listOf(SyncMode.Gps, SyncMode.Free, SyncMode.Air)
      is Board.BoardBeta -> listOf(SyncMode.Gps, SyncMode.Air)
      else -> listOf()
    }

  var expanded by remember { mutableStateOf(false) }
  Box(modifier = Modifier.size(Sizes.buttonBigger)) {
    IconButton(
      onClick = { expanded = !expanded },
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
        imageVector = TablerIcons.ArrowsUpDown,
        contentDescription = null,
        tint = if (board.active) Colors.active else Colors.idle,
        modifier = Modifier.size(Sizes.iconBigger),
      )
    }
    AnimatedVisibility(expanded && board.active) {
      availableModes.forEachIndexed { idx, mode ->
        IconButton(
          onClick = {
            expanded = false
            if (mode != syncMode) {
              setSyncMode(mode)
            }
          },
          modifier =
            Modifier
              .size(Sizes.buttonBigger)
              .offset(-(Sizes.buttonBigger * (idx + 1)))
              .background(
                color = if (mode == syncMode) Colors.background else Colors.container,
                shape = MaterialTheme.shapes.extraSmall,
              ),
        ) {
          Icon(
            imageVector = mode.icon(),
            contentDescription = null,
            tint = if (mode == syncMode) Colors.active else Colors.idle,
            modifier = Modifier.size(Sizes.iconBigger),
          )
        }
      }
    }
  }
}

fun SyncMode.icon() =
  when (this) {
    SyncMode.Free -> TablerIcons.Run
    SyncMode.Gps -> TablerIcons.Satellite
    SyncMode.Air -> FontAwesomeIcons.Solid.BroadcastTower
    else -> TablerIcons.QuestionMark
  }

fun SyncMode.alpha() =
  when (this) {
    SyncMode.Free -> AlphaSyncMode.Free
    SyncMode.Gps -> AlphaSyncMode.Gps
    SyncMode.Air -> AlphaSyncMode.Sniffer
    else -> AlphaSyncMode.Gps
  }

fun SyncMode.beta() =
  when (this) {
    SyncMode.Gps -> BetaSyncMode.Gps
    SyncMode.Air -> BetaSyncMode.Air
    else -> BetaSyncMode.Gps
  }
