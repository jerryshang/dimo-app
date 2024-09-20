package com.wanontech.dimo.ui.map

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun MapBoard(
  vm: MapViewModel,
  modifier: Modifier = Modifier,
)
