package com.wanontech.dimo.ui.board

import androidx.compose.runtime.Composable
import com.wanontech.dimo.Event
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.alpha.ConfigModal as AlphaConfigModal
import com.wanontech.dimo.ui.beta.ConfigModal as BetaConfigModal
import com.wanontech.dimo.ui.gamma.ConfigModal as GammaConfigModal

@Composable
fun ConfigModal() {
  val modal = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current

  val eventHolder = LocalEventsHolder.current

  if (modal == Modal.BoardConfig) {
    when (val board = LocalBoard.current) {
      is Board.BoardAlpha -> AlphaConfigModal(board)
      is Board.BoardBeta -> BetaConfigModal(board)
      is BoardGamma -> GammaConfigModal(board)
      else -> {
        eventHolder.post(Event.Level.Info, "Not config modal for this.")
        updateUi(Modal.None)
      }
    }
  }
}
