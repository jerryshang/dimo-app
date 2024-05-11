package com.wanontech.dimo.ui.metric

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.domain.Metric

@Composable
fun TrackingMetricsSection(
  metric: Metric,
  onItemClicked: (Metric) -> Unit,
  modifier: Modifier = Modifier,
) {
  if (metric == Metric.None) {
    Text(
      text = "not in positioning mode",
      color = Color.DarkGray,
      modifier = modifier,
    )
  } else {
    TrackingMetricRow(metric, onItemClicked, modifier)
  }
}
