package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.alpha.BoardAlpha
import com.wanontech.dimo.ui.beta.BoardBeta

@Composable
fun BoardIndicator(
  enqueueRaw: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val board = LocalBoard.current

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (board) {
      is Board.BoardAlpha -> BoardAlpha(board = board, enqueueRaw = enqueueRaw)
      is Board.BoardBeta -> BoardBeta(board = board)
      else -> BoardStandby()
    }
  }
}
