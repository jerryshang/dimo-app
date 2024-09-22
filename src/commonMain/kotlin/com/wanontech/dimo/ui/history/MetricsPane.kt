package com.wanontech.dimo.ui.history

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.datetimePattern
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.export_headers
import com.wanontech.dimo.resources.prompt_no_data
import com.wanontech.dimo.resources.title_captures
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.Download
import io.github.vinceglb.filekit.compose.rememberFileSaverLauncher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.getString
import org.jetbrains.compose.resources.stringResource
import java.time.format.DateTimeFormatter

@Composable
fun MetricsPane(
  vm: HistoryViewModel,
  currentOnly: Boolean,
  saveAsSubject: (String) -> Unit,
  onMetricSelect: (String) -> Unit,
  currentEin: String,
  modifier: Modifier = Modifier,
) {
  val summaries by vm.einSummaries.collectAsState(listOf())
  val listState = rememberLazyListState()

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Top,
  ) {
    Row(
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
      modifier =
        Modifier
          .requiredHeight(36.dp)
          .fillMaxWidth()
          .padding(horizontal = Sizes.blockPadding),
    ) {
      Text(
        text = stringResource(Res.string.title_captures),
        style = Types.bold,
        color = Colors.active,
      )

      Text(
        text = "${summaries.size}/${summaries.sumOf { it.total }}",
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurface,
      )

      val launcher = rememberFileSaverLauncher {}

      SlimIconButton(
        onClick = {
          CoroutineScope(Dispatchers.IO + SupervisorJob()).launch {
            val header = getString(Res.string.export_headers)
            launcher.launch(
              baseName = "export",
              extension = "csv",
              bytes =
                (
                  listOf(header) +
                    vm.metricsStreamByCriteria.first().map { metric ->
                      metric.recordLine()
                    }
                ).joinToString("\n").encodeToByteArray(),
            )
          }
        },
        icon = TablerIcons.Download,
      )
    }

    HorizontalDivider(
      thickness = 1.dp,
      color = Colors.divider,
    )

    if (summaries.isNotEmpty()) {
      LazyColumn(
        state = listState,
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1.0f)
            .padding(8.dp),
      ) {
        items(summaries) { summary ->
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

fun Metric.recordLine(): String =
  listOf(
    "\t" +
      DateTimeFormatter
        .ofPattern(datetimePattern)
        .format(t.toLocalDateTime(TimeZone.currentSystemDefault()).toJavaLocalDateTime()),
    "\t" + ein,
    if (longitude.isNaN()) "" else longitude.toString(),
    if (latitude.isNaN()) "" else latitude.toString(),
    if (ssi > 0) ssi else "",
  ).joinToString(",")
