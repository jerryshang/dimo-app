package com.wanontech.dimo.ui.history

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MetricWithSubjectSummary
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_no_data
import com.wanontech.dimo.resources.title_captures
import com.wanontech.dimo.ui.metric.ExportInvoker
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import org.jetbrains.compose.resources.stringResource

@Composable
fun MetricsPane(
  currentOnly: Boolean,
  metrics: List<Metric>,
  metricSummaries: List<MetricWithSubjectSummary>,
  saveAsSubject: (String) -> Unit,
  onMetricSelect: (String) -> Unit,
  currentEin: String,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Top,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier =
        Modifier
          .requiredHeight(36.dp)
          .padding(horizontal = Sizes.blockPadding),
    ) {
      Text(
        text = stringResource(Res.string.title_captures),
        style = Types.bold,
        color = Colors.active,
      )

      Spacer(modifier = Modifier.weight(1.0f))

      Text(
        text = "${metricSummaries.size}/${metrics.size}",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      if (!currentOnly) {
        Spacer(Modifier.weight(1.0f))

        ExportInvoker({
          metrics
        })
      }
    }

    HorizontalDivider(
      thickness = 1.dp,
      color = Colors.divider,
    )

    if (metricSummaries.isNotEmpty()) {
      LazyColumn(
        state = listState,
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1.0f)
            .padding(8.dp),
      ) {
        items(metricSummaries) { summary ->
          MetricSummaryItem(
            summary = summary,
            saveAsSubject = saveAsSubject,
            onSelect = onMetricSelect,
            modifier =
              Modifier
                .fillMaxWidth()
                .border(
                  1.dp,
                  color = if (summary.ein == currentEin) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                  shape = MaterialTheme.shapes.extraSmall,
                ).padding(2.dp),
          )
        }
      }
    } else {
      Text(
        text = stringResource(Res.string.prompt_no_data),
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier =
          Modifier
            .fillMaxWidth()
            .padding(8.dp),
      )
    }
  }
}
