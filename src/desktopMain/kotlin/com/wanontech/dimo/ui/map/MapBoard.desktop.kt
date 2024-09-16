package com.wanontech.dimo.ui.map

import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Location

@Composable
actual fun MapBoard(
  vm: MapViewModel,
  terminalLocation: Location,
  modifier: Modifier,
) {
  Box(modifier = modifier) {
    Text(text = "MapBoard", modifier = Modifier.align(Alignment.Center))
  }
}
