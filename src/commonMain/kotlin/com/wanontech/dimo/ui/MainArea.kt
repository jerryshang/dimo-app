package com.wanontech.dimo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric

@Composable
expect fun MainArea(
  metrics: List<Metric>,
  clearMetrics: () -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  movement: Pair<Location, Location>,
  terminalLocation: Location,
  modifier: Modifier = Modifier,
  savedState: Any? = null,
)
