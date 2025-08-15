package com.wanontech.dimo.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.patternDatetime
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.export_headers
import com.wanontech.dimo.resources.prompt_no_data
import com.wanontech.dimo.resources.title_captures
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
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
import kotlin.time.ExperimentalTime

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
  val launcher = rememberFileSaverLauncher {}

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Top,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.height(ControlSize.Medium.dp).background(MehTheme.colors.layer02),
    ) {
      Spacer(Modifier.size(Spacing.spacing04))
      Text(
        text = stringResource(Res.string.title_captures),
        style = Typography.headingCompact01,
      )
      Spacer(Modifier.weight(1.0f))
      Text(
        text = "${summaries.size}/${summaries.sumOf { it.total }}",
        style = Typography.label01,
        color = MehTheme.colors.textSecondary,
      )

      Spacer(Modifier.weight(1.0f))

      MonoIconButton(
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
        icon = "document--export",
        iconSize = IconSize.Expressive,
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )
    }

    if (summaries.isNotEmpty()) {
      LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(Spacing.spacing02),
        modifier = Modifier.fillMaxSize().padding(vertical = Spacing.spacing03),
      ) {
        items(summaries) { summary ->
          MetricSummaryItem(
            summary = summary,
            saveAsSubject = saveAsSubject,
            selected = summary.ein == currentEin,
            onSelect = onMetricSelect,
            modifier =
              Modifier
                .fillMaxWidth()
                .heightIn(min = ControlSize.Medium.dp)
                .border(
                  1.dp,
                  color = if (summary.ein == currentEin) MehTheme.colors.borderInteractive else Color.Transparent,
                ),
          )
        }
      }
    } else {
      Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
          text = stringResource(Res.string.prompt_no_data),
          style = Typography.label02,
          color = MehTheme.colors.textSecondary,
        )
      }
    }
  }
}

@OptIn(ExperimentalTime::class)
fun Metric.recordLine(): String =
  listOf(
    "\t" +
      DateTimeFormatter
        .ofPattern(patternDatetime)
        .format(t.toLocalDateTime(TimeZone.currentSystemDefault()).toJavaLocalDateTime()),
    "\t" + ein,
    if (longitude.isNaN()) "" else longitude.toString(),
    if (latitude.isNaN()) "" else latitude.toString(),
    if (ssi > 0) ssi else "",
  ).joinToString(",")
