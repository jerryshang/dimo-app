package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Metric

@Composable
actual fun MainArea(
  metrics: List<Metric>,
  modifier: Modifier,
  savedState: Any?,
) {
  Row(modifier = modifier) {
    MetricsPanel(
      metrics,
      modifier = Modifier.fillMaxHeight().weight(1.0f),
      compact = false,
    )
  }
}
