package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.ui.metric.MetricsContainer

@Composable
actual fun MainArea(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  metrics: List<Metric>,
  clearMetrics: () -> Unit,
  capturingSummaries: List<EinSummary>,
  detections: List<Metric>,
  activeSummaries: Map<String, List<AreaSummary>>,
  prefs: UserPreferences,
  module: Module,
  targets: List<Target>,
  saveTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  deactivateTargets: () -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  focusedEin: String,
  updateFocusedEin: (String) -> Unit,
  movement: Pair<Location, Location>,
  terminalLocation: Location,
  debugMode: Boolean,
  modifier: Modifier,
  savedState: Any?,
) {
  MetricsContainer(
    enqueue = enqueue,
    postEvent = postEvent,
    clearMetrics = clearMetrics,
    captures = capturingSummaries,
    detections = detections,
    prefs = prefs,
    module = module,
    targets = targets,
    saveTarget = saveTarget,
    deleteTarget = deleteTarget,
    deactivateTargets = deactivateTargets,
    modalState = modalState,
    updateModalState = updateModalState,
    focusedEin = focusedEin,
    updateFocusedEin = updateFocusedEin,
    modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 4.dp),
  )
}
