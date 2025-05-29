package com.wanontech.dimo.ui.home.widget

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.alpha.toggleRf
import com.wanontech.dimo.board.beta.toggleRf
import com.wanontech.dimo.board.gamma.GammaMessageProcessor
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.gamma.AdvancedConfigModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import kotlinx.coroutines.launch
import org.koin.compose.koinInject
import org.koin.core.qualifier.named

@Composable
fun BoardActions(
  gammaMessageProcessor: GammaMessageProcessor = koinInject(named("gammaProcessor")),
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val board = LocalBoard.current
  val enqueue = LocalEnqueue.current
  val updateUi = LocalUpdateUiState.current
  val coroutineScope = rememberCoroutineScope()
  val relayEnabled = board is BoardGamma && prefs.gammaPrefs.relayEnabled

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
          is BoardGamma ->
            coroutineScope.launch {
              if (board.rfStatus == RfStatus.On) {
                gammaMessageProcessor.stopRf()
              } else {
                gammaMessageProcessor.startRf()
              }
            }

          else -> {}
        }
      },
      size = ControlSize.Medium,
      iconSize = IconSize.Expressive,
      enabled = board.active && !relayEnabled,
      state = board.rfStatus != RfStatus.Off && board.rfStatus != RfStatus.Unknown,
      on = Pair(true, "flash--off"),
      off = Pair(false, "flash"),
      gap = GapSize.Compact,
    )

    SyncSwitcher(enabled = board.active && !relayEnabled)

    MonoIconButton(
      onClick = {
        updateUi(Modal.BoardConfig)
      },
      icon = "settings--adjust",
      iconSize = IconSize.Expressive,
      size = ControlSize.Medium,
      enabled = board.active && !relayEnabled,
      gap = GapSize.Compact,
    )

    if (board is BoardGamma && prefs.engineering.engineeringEnabled) {
      MonoIconButton(
        onClick = {
          updateUi(Modal.GammaPrefs)
        },
        icon = "settings",
        iconSize = IconSize.Expressive,
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )
    }
  }

  AnimatedVisibility(visible = LocalUiState.current.modal == Modal.GammaPrefs) {
    AdvancedConfigModal()
  }
}
