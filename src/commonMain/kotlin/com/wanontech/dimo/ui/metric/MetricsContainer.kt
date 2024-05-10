package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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

@Composable
fun MetricsContainer(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  metrics: List<Metric>,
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
  var capturing by remember { mutableStateOf(true) }
  var tracking by remember(ein, module) {
    mutableStateOf(
      ein != Ein.None ||
        module.functionMode == FunctionMode.Tracking,
    )
  }

  Column(modifier = modifier) {
//    AnimatedVisibility(capturing) {
    CapturingSummariesSection(
      summaries = capturingSummaries,
      updateModalState = updateModalState,
      modifier = Modifier.fillMaxWidth().weight(1.0f),
    )
//    }

    AnimatedVisibility(tracking) {
      HorizontalDivider(color = Color.Blue)
      TrackingMetricRow(
        latestTrackingMetric,
        {},
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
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
      capturing = capturing,
      toggleCapturing = { capturing = it },
      modifier = Modifier.fillMaxWidth().requiredHeight(48.dp),
    )
  }
}
