package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.ui.metric.MetricsContainer

@Composable
actual fun MainArea(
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
  movement: Pair<Location, Location>,
  terminalLocation: Location,
  modifier: Modifier,
  savedState: Any?,
) {
  MetricsContainer(
    enqueue = enqueue,
    postEvent = postEvent,
    metrics = metrics,
    clearMetrics = clearMetrics,
    latestTrackingMetric = latestTrackingMetric,
    capturingSummaries = capturingSummaries,
    trackingSummaries = trackingSummaries,
    einAreaSummaries = einAreaSummaries,
    prefs = prefs,
    module = module,
    ein = ein,
    updateEin = updateEin,
    modalState = modalState,
    updateModalState = updateModalState,
    modifier =
      Modifier.fillMaxSize()
        .padding(8.dp),
  )
}
