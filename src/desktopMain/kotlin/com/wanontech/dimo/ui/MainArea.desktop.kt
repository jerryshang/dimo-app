package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.Metric

@Composable
actual fun MainArea(
  metrics: List<Metric>,
  clear: () -> Unit,
  updateModalState: (ModalState) -> Unit,
  modifier: Modifier,
  savedState: Any?,
) {
  Row(modifier = modifier) {
    MetricsPanel(
      metrics = metrics,
      clear = clear,
      updateModalState = updateModalState,
      modifier =
        Modifier.fillMaxHeight().weight(1.0f)
          .background(Color(0x66FFFFFF), RoundedCornerShape(4.dp)),
    )
  }
}
