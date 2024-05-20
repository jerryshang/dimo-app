package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.MR
import com.wanontech.dimo.domain.Metric
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun DetectionsPanel(
  detections: List<Metric>,
  onItemClicked: (Metric) -> Unit,
  modifier: Modifier = Modifier,
) {
  val currentDetections = remember(detections) { mutableListOf(detections) }

  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    if (detections.isEmpty()) {
      Text(
        text = stringResource(MR.strings.prompt_no_active_targets),
        color = Color.DarkGray,
        modifier = Modifier,
      )
    } else {
      detections.forEach { metric ->
        DetectionItem(metric, onClicked = { onItemClicked(it) }, modifier = Modifier)
      }
    }
  }
}
