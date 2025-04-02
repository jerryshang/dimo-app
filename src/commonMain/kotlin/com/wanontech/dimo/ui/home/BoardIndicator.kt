package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.ui.LocalBoard
import com.wanontech.dimo.ui.alpha.BoardAlpha
import com.wanontech.dimo.ui.beta.BoardBeta
import com.wanontech.dimo.ui.gamma.BoardGamma

@Composable
fun BoardIndicator(modifier: Modifier = Modifier) {
  val board = LocalBoard.current

  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (board) {
      is Board.BoardAlpha -> BoardAlpha(board = board)
      is Board.BoardBeta -> BoardBeta(board = board)
      is BoardGamma -> BoardGamma(board = board)
      else -> BoardStandby()
    }
  }
}
