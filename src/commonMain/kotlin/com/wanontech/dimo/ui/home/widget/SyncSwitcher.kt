package com.wanontech.dimo.ui.home.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.SyncSource
import com.wanontech.dimo.board.alpha.ap.MessageRecvWorkModeConfig
import com.wanontech.dimo.board.alpha.setSyncSource
import com.wanontech.dimo.board.beta.setSyncMode
import com.wanontech.dimo.board.syncSource
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalUpdateBoard
import com.wanontech.dimo.ui.board.iconName
import compose.icons.FontAwesomeIcons
import compose.icons.TablerIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.BroadcastTower
import compose.icons.tablericons.QuestionMark
import compose.icons.tablericons.Run
import compose.icons.tablericons.Satellite
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import kotlin.time.ExperimentalTime
import com.wanontech.dimo.board.alpha.SyncMode as AlphaSyncMode
import com.wanontech.dimo.board.beta.SyncMode as BetaSyncMode

@OptIn(ExperimentalTime::class)
@Composable
fun SyncSwitcher(enabled: Boolean = true) {
  val board = LocalBoard.current
  val updateBoard = LocalUpdateBoard.current
  val enqueue = LocalEnqueue.current

  val syncMode =
    when (board) {
      is Board.BoardAlpha -> board.syncSource
      is Board.BoardBeta -> board.syncSource
      is BoardGamma -> board.syncSource
      else -> SyncSource.Unspecified
    }

  val setSyncMode: (mode: SyncSource) -> Unit = { mode ->
    when (board) {
      is Board.BoardAlpha -> {
        val workMode = board.workMode ?: MessageRecvWorkModeConfig()
        updateBoard(board.copy(workMode = workMode.copy(syncMode = mode.alpha())))
        board.setSyncSource(mode, enqueue)
      }

      is Board.BoardBeta -> {
        updateBoard(board.copy(syncMode = mode.beta()))
        board.setSyncMode(mode, enqueue)
      }

      is BoardGamma -> {
        updateBoard(board.copy(airSync = mode.gamma()))
      }

      else -> {}
    }
  }

  val availableModes =
    when (board) {
      is Board.BoardAlpha -> listOf(SyncSource.Gps, SyncSource.Free, SyncSource.Air)
      is Board.BoardBeta -> listOf(SyncSource.Gps, SyncSource.Air)
      is BoardGamma -> listOf(SyncSource.Gps, SyncSource.Air) - syncMode
      else -> listOf()
    }

  var expanded by remember { mutableStateOf(false) }
  Box(modifier = Modifier) {
    MonoIconButton(
      onClick = {
        expanded = !expanded
      },
      icon = if (board is BoardGamma) syncMode.iconName else "trigger",
      iconSize = IconSize.Expressive,
      size = ControlSize.Medium,
      enabled = enabled,
      gap = GapSize.Compact,
    )

    AnimatedVisibility(expanded && board.active) {
      availableModes.forEachIndexed { idx, mode ->
        MonoIconButton(
          onClick = {
            expanded = false
            if (mode != board.syncSource) {
              setSyncMode(mode)
            }
          },
          icon = mode.iconName,
          iconSize = IconSize.Expressive,
          size = ControlSize.Medium,
          enabled = board.active,
          gap = GapSize.Compact,
          color = MehTheme.colors.iconPrimary,
          modifier =
            Modifier
              .offset(-((IconSize.Expressive.dp + Spacing.spacing03 * 2) * (idx + 1)))
              .background(MehTheme.colors.layer02),
        )
      }
    }
  }
}

fun SyncSource.icon() =
  when (this) {
    SyncSource.Free -> TablerIcons.Run
    SyncSource.Gps -> TablerIcons.Satellite
    SyncSource.Air -> FontAwesomeIcons.Solid.BroadcastTower
    else -> TablerIcons.QuestionMark
  }

fun SyncSource.alpha() =
  when (this) {
    SyncSource.Free -> AlphaSyncMode.Free
    SyncSource.Gps -> AlphaSyncMode.Gps
    SyncSource.Air -> AlphaSyncMode.Sniffer
    else -> AlphaSyncMode.Gps
  }

fun SyncSource.beta() =
  when (this) {
    SyncSource.Gps -> BetaSyncMode.Gps
    SyncSource.Air -> BetaSyncMode.Air
    else -> BetaSyncMode.Gps
  }

fun SyncSource.gamma(): Int =
  when (this) {
    SyncSource.Air -> 1
    else -> 0
  }
