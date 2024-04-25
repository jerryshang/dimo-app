package com.wanontech.dimo.ui.beta

import ServingCellCfgInfoButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.beta.CellState

@Composable
fun ModuleBeta(
  module: Module.ModuleBeta,
  enqueue: (MessageContent) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  Column(
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
    modifier = modifier,
  ) {
    DuplexMode(module.sysMode, enqueue = enqueue)
    Text(text = module.cellState.toString())
  }
  if (module.cellState != CellState.Unknown) {
    ServingCellCfgInfoButton {
      enqueue(it)
    }
  }
}
