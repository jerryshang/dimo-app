package com.wanontech.dimo.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Location

@Composable
expect fun MapBoard(
  vm: MapViewModel,
  terminalLocation: Location,
  modifier: Modifier = Modifier,
)
