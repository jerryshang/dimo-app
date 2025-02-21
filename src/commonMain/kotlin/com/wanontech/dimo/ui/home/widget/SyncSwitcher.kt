package com.wanontech.dimo.ui.home.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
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
import com.wanontech.dimo.ui.theme.Colors.active
import compose.icons.FontAwesomeIcons
import compose.icons.TablerIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Run
import compose.icons.tablericons.Satellite
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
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
  Box(modifier = Modifier) {
    MonoIconButton(
      onClick = {
        expanded = !expanded
      },
      icon = "trigger",
      iconSize = IconSize.Expressive,
      size = ControlSize.Medium,
      enabled = board.active,
      gap = GapSize.Compact,
    )

    AnimatedVisibility(expanded && board.active) {
      availableModes.forEachIndexed { idx, mode ->
        MonoIconButton(
          onClick = {
            println("mode: $mode")
            expanded = false
            if (mode != syncMode) {
              setSyncMode(mode)
            }
          },
          icon = mode.iconName,
          iconSize = IconSize.Expressive,
          size = ControlSize.Medium,
          enabled = board.active,
          gap = GapSize.Compact,
          color = Colors.iconPrimary,
          modifier =
            Modifier
              .offset(-((IconSize.Expressive.dp + GapSize.Compact.dp * 2) * (idx + 1)))
              .background(Colors.layer02),
        )
      }
    }
  }
}

val SyncMode.iconName
  get() =
    when (this) {
      SyncMode.Free -> "update-now"
      SyncMode.Gps -> "satellite"
      SyncMode.Air -> "transmission-lte"
      else -> "warning--alt-inverted"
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
