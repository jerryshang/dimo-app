package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.ModuleType

@Composable
fun App(
  vm: AppViewModel,
  updateModuleType: (ModuleType) -> Unit,
  savedState: Any? = null,
) {
  var debug by remember { mutableStateOf(false) }
  val prefs by vm.prefsStream.collectAsState()
  val events by vm.eventsStream.collectAsState()
  val modalState by vm.modalStateStream.collectAsState()
  val module by vm.moduleStream.collectAsState()
  val targets by vm.targetsStream.collectAsState(listOf())

  val metrics by vm.metricsStream.collectAsState(listOf())
  val capturingSummaries by vm.capturesStream.collectAsState(listOf())
  val detections by vm.detectionsStream.collectAsState(listOf())
  val activeSummaries by vm.activeSummariesStream.collectAsState(mapOf())
  val focusedEin by vm.focusedEinStream.collectAsState()

  val movement by vm.movementStream.collectAsState(Pair(Location.None, Location.None))
  val terminalLocation by vm.terminalLocationStream.collectAsState()

  val mission by vm.missionStream.collectAsState()
  val missionActions =
    MissionActions(
      newMission = vm::newMission,
      deleteMission = vm::deleteMission,
      metrics = vm::missionMetrics,
    )

  val barBackgroundColor = Color(0xEEFFFFFF)

  AppTheme {
    Column(
      Modifier.fillMaxSize(),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TopBar(
        deviceStream = vm.deviceStream,
        moduleStream = vm.moduleStream,
        updateModule = vm::updateModule,
        enqueue = vm::enqueueOutStream,
        events = events,
        postEvent = vm::postString,
        debug = debug,
        toggleDebug = { debug = it },
        prefs = prefs,
        updatePrefs = vm::updateUserPrefs,
        updateModuleType = updateModuleType,
        modifier =
          Modifier.requiredHeight(topBarDp)
            .background(barBackgroundColor, shape = RectangleShape)
            .padding(horizontal = 8.dp),
      )

      MainArea(
        enqueue = vm::enqueueOutStream,
        postEvent = vm::postString,
        metrics = metrics,
        capturingSummaries = capturingSummaries,
        detections = detections,
        activeSummaries = activeSummaries,
        prefs = prefs,
        module = module,
        targets = targets,
        saveTarget = vm::saveTarget,
        deleteTarget = vm::deleteTarget,
        deactivateTargets = vm::deactivateTargets,
        modalState = modalState,
        updateModalState = vm::updateModalState,
        focusedEin = focusedEin,
        updateFocusedEin = vm::updateFocusedEin,
        movement = movement,
        terminalLocation = terminalLocation,
        debugMode = debug,
        mission = mission,
        missionActions = missionActions,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        savedState = savedState,
      )
    }
  }
}
