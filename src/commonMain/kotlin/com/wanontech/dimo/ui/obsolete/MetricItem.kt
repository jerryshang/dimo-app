package com.wanontech.dimo.ui.obsolete

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.wanontech.dimo.domain.Metric

@Composable
expect fun MetricItemContent(
  metric: Metric,
  modifier: Modifier,
)

@Composable
fun MetricItem(
  metric: Metric,
  action: (Metric) -> Unit,
  modifier: Modifier = Modifier,
) {
  MetricItemContent(
    metric = metric,
    modifier =
      modifier
        .pointerInput(Unit) {
          detectTapGestures(
            onLongPress = { action(metric) },
          )
        },
  )
}
