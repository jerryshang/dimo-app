package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import bottomSeparator
import com.wanontech.dimo.MR
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.Metric
import dev.icerock.moko.resources.desc.Resource
import dev.icerock.moko.resources.desc.StringDesc

@Composable
fun MetricsPanel(
  metrics: List<Metric>,
  clear: () -> Unit,
  updateModalState: (ModalState) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val autoScroll by remember { mutableStateOf(true) }

  LaunchedEffect(metrics) {
    if (metrics.isNotEmpty() && autoScroll) {
      listState.animateScrollToItem(metrics.size - 1)
    }
  }
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (metrics.isNotEmpty()) {
      TextButton(onClick = clear, modifier = Modifier.fillMaxWidth()) {
        Text(
          text = StringDesc.Resource(MR.strings.action_clear).localized(),
          color = Color.DarkGray,
        )
      }
      LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().weight(1.0f)) {
        items(metrics) { metric ->
          MetricItem(
            metric,
            action = {
              updateModalState(ModalState.Targets(it.ein))
            },
            modifier =
              Modifier.fillMaxWidth()
                .bottomSeparator()
                .padding(8.dp),
          )
        }
      }
    } else {
      Text(
        text = StringDesc.Resource(MR.strings.prompt_no_data).localized(),
        color = Color.DarkGray,
      )
    }
  }
}
