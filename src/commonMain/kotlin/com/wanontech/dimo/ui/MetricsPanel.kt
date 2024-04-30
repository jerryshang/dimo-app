package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Metric

@Composable
fun MetricsPanel(
  metrics: List<Metric>,
  clear: () -> Unit,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
) {
  val listState = rememberLazyListState()
  val autoScroll by remember { mutableStateOf(true) }

  LaunchedEffect(metrics) {
    if (metrics.isNotEmpty() && autoScroll) {
      listState.animateScrollToItem(metrics.size - 1)
    }
  }
  Column(modifier = modifier) {
    OutlinedButton(onClick = clear, modifier = Modifier.fillMaxWidth()) {
      Text(text = "Clear All")
    }
    LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().weight(1.0f)) {
      items(metrics) { metric ->
        MetricItem(metric, compact = compact)
      }
    }
  }
}
