package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_no_active_targets
import com.wanontech.dimo.ui.LocalFocusOnEin
import com.wanontech.dimo.ui.LocalFocusedEin
import com.wanontech.helper.dummyEin
import org.jetbrains.compose.resources.stringResource

@Composable
fun DetectionsPanel(
  detections: List<Target>,
  modifier: Modifier = Modifier,
) {
  val localFocusedEin = LocalFocusedEin.current
  val localFocusOnEin = LocalFocusOnEin.current

  Column(
    modifier = modifier.verticalScroll(rememberScrollState()),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.Center,
  ) {
    if (detections.isEmpty()) {
      Text(
        text = stringResource(Res.string.prompt_no_active_targets),
        color = MaterialTheme.colorScheme.outline,
        modifier = Modifier,
      )
    } else {
      detections.map { it.lastMetric ?: Metric.None.copy(ein = it.ein) }.forEach { metric ->
        DetectionMetricItem(
          metric = metric,
          onClick = {
            if (metric.ein == localFocusedEin) {
              localFocusOnEin(dummyEin)
            } else {
              localFocusOnEin(
                metric.ein,
              )
            }
          },
          modifier =
            if (metric.ein == localFocusedEin) {
              Modifier.border(
                1.dp,
                MaterialTheme.colorScheme.primary,
                shape = MaterialTheme.shapes.extraSmall,
              )
            } else {
              Modifier
            },
        )
      }
    }
  }
}
