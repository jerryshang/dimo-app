package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.FunctionMode
import compose.icons.TablerIcons
import compose.icons.tablericons.CaretLeft
import compose.icons.tablericons.CaretUp

@Composable
fun MetricsContainer(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  clearMetrics: () -> Unit,
  latestTrackingMetric: Metric,
  capturingSummaries: List<EinSummary>,
  trackingSummaries: List<EinSummary>,
  einAreaSummaries: List<AreaSummary>,
  prefs: UserPreferences,
  module: Module,
  ein: Ein,
  updateEin: (String) -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  modifier: Modifier = Modifier,
) {
  var showCapturing by remember { mutableStateOf(false) }
  var tracking by remember(ein, module) {
    mutableStateOf(
      ein != Ein.None ||
        module.functionMode == FunctionMode.Tracking,
    )
  }

  Column(
    verticalArrangement = Arrangement.Bottom,
    modifier = modifier.padding(8.dp),
  ) {
    AnimatedVisibility(showCapturing) {
      CapturingSummariesSection(
        summaries = capturingSummaries,
        updateModalState = updateModalState,
        modifier = Modifier.fillMaxWidth().heightIn(0.dp, 180.dp),
      )
    }

    Row(
      horizontalArrangement = Arrangement.Start,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.requiredHeight(32.dp),
    ) {
      Text(
        text = capturingSummaries.size.toString(),
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.SansSerif,
      )
      Text(" / ")
      Text(
        text = capturingSummaries.fold(0) { acc, s -> acc + s.total }.toString(),
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.SansSerif,
      )
      Spacer(modifier = Modifier.weight(1.0f))
      IconButton(onClick = { showCapturing = !showCapturing }) {
        Icon(
          imageVector = if (showCapturing) TablerIcons.CaretUp else TablerIcons.CaretLeft,
          contentDescription = null,
        )
      }
    }
    HorizontalDivider(color = Color.Blue)

    AnimatedVisibility(tracking) {
      TrackingMetricRow(
        latestTrackingMetric,
        {},
        Modifier.fillMaxWidth(),
      )
    }
    HorizontalDivider(color = Color.Blue)

    MetricsActionsSection(
      module = module,
      ein = ein,
      updateEin = updateEin,
      enqueue = enqueue,
      modalState = modalState,
      updateModalState = updateModalState,
      postEvent = postEvent,
      prefs = prefs,
      clearMetrics = clearMetrics,
      tracking = tracking,
      toggleTracking = { tracking = it },
      capturing = showCapturing,
      toggleCapturing = { showCapturing = it },
      modifier = Modifier.fillMaxWidth().requiredHeight(48.dp),
    )
  }
}
