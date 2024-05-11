package com.wanontech.dimo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module

@Composable
expect fun MainArea(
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
  debugMode: Boolean,
  modifier: Modifier = Modifier,
  savedState: Any? = null,
)
