package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.EinSummary
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun CapturingSummariesSection(
  summaries: List<EinSummary>,
  updateModalState: (ModalState) -> Unit,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val autoScroll by remember { mutableStateOf(true) }

  LaunchedEffect(summaries) {
    if (summaries.isNotEmpty() && autoScroll) {
      listState.animateScrollToItem(summaries.size - 1)
    }
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    if (summaries.isNotEmpty()) {
      LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().weight(1.0f)) {
        items(summaries) { summary ->
          CapturingSummaryRow(
            summary,
            action = { updateModalState(ModalState.Targets(it.ein)) },
            modifier = Modifier.fillMaxWidth().padding(8.dp),
          )
        }
      }
    } else {
      Text(
        text = stringResource(MR.strings.prompt_no_data),
        color = Color.DarkGray,
      )
    }
  }
}
