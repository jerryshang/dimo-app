package com.wanontech.dimo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.Metric

@Composable
expect fun MainArea(
  metrics: List<Metric>,
  clear: () -> Unit,
  updateModalState: (ModalState) -> Unit,
  modifier: Modifier = Modifier,
  savedState: Any? = null,
)
