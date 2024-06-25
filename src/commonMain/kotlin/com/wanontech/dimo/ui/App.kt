package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.Event
import com.wanontech.dimo.LocalEvents
import com.wanontech.dimo.LocalEventsHolder
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.ui.history.HistoryScreen
import com.wanontech.dimo.ui.history.HistoryViewModel
import com.wanontech.dimo.ui.theme.AppTheme

@Composable
fun App(
  vm: AppViewModel,
  updateModuleType: (ModuleType) -> Unit,
  savedState: Any? = null,
) {
  var currentScreen by remember { mutableStateOf<ScreenState>(ScreenState.Home) }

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
  val pollingState by vm.pollingStateStream.collectAsState()

  val movement by vm.movementStream.collectAsState(Pair(Location.None, Location.None))
  val terminalLocation by vm.terminalLocationStream.collectAsState()

  val mission by vm.missionStream.collectAsState()
  val missionActions =
    MissionActions(
      newMission = vm::newMission,
      deleteMission = vm::deleteMission,
      metrics = vm::missionMetrics,
    )

  CompositionLocalProvider(
    LocalEvents provides events,
    LocalEventsHolder provides vm.em,
  ) {
    AppTheme(prefs.general.themeMode) {
      when (currentScreen) {
        ScreenState.Home -> {
          Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            TopBar(
              deviceStream = vm.deviceStream,
              moduleStream = vm.moduleStream,
              updateModule = vm::updateModule,
              enqueue = vm::enqueueOutStream,
              enqueueRaw = vm::enqueueRawOutStream,
              events = events,
              postString = vm::postString,
              prefs = prefs,
              updatePrefs = vm::updateUserPrefs,
              pollingState = pollingState,
              updatePollingState = vm::updatePollingState,
              updateModuleType = updateModuleType,
              navigate = { currentScreen = it },
              modifier =
                Modifier
                  .requiredHeight(topBarHeight)
                  .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.9f),
                    shape = RectangleShape,
                  ),
            )

            MainArea(
              enqueue = vm::enqueueOutStream,
              postEvent = { vm.postString(Event.Type.Info, it) },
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
              mission = mission,
              missionActions = missionActions,
              modifier = Modifier.weight(1f).fillMaxWidth(),
              savedState = savedState,
            )
          }
        }

        ScreenState.History -> {
          HistoryScreen(
            vm = viewModel { HistoryViewModel() },
            back = { currentScreen = ScreenState.Home },
          )
        }

        ScreenState.Landing -> TODO()
      }
    }
  }
}
