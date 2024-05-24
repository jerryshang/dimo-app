package com.wanontech.dimo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target

@Composable
expect fun MainArea(
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  metrics: List<Metric>,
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
  mission: Mission,
  missionActions: MissionActions,
  modifier: Modifier = Modifier,
  savedState: Any? = null,
)
