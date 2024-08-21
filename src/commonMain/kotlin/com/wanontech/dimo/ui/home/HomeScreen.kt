package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.Event
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.ui.Actions
import com.wanontech.dimo.ui.LocalFocusOnEin
import com.wanontech.dimo.ui.LocalFocusedEin
import com.wanontech.dimo.ui.LocalModule
import com.wanontech.dimo.ui.MainArea
import com.wanontech.dimo.ui.ScreenState
import com.wanontech.dimo.ui.TopBar
import com.wanontech.dimo.ui.topBarHeight

@Composable
fun HomeScreen(
  vm: AppViewModel,
  mapViewModel: MapViewModel,
  prefs: UserPreferences,
  actions: Actions,
  updateModuleType: (ModuleType) -> Unit,
  savedState: Any? = null,
  navigateTo: (ScreenState) -> Unit,
  modifier: Modifier = Modifier,
) {
  val modalState by vm.modalStateStream.collectAsState()
  val module by vm.moduleStream.collectAsState()
  val subjects by vm.subjectsStream.collectAsState(listOf())

  val capturingSummaries by vm.capturesStream.collectAsState(listOf())
  val activeDetections by vm.activeDetectionsStream.collectAsState(listOf())
  val activeSummaries by vm.activeSummariesStream.collectAsState(mapOf())
  val pollingState by vm.pollingStateStream.collectAsState()

  val terminalLocation by vm.terminalLocationStream.collectAsState()

  val mission by vm.missionStream.collectAsState()

  val focusedEin by vm.focusedEinStream.collectAsState()
  CompositionLocalProvider(
    LocalFocusedEin provides focusedEin,
    LocalFocusOnEin provides vm::updateFocusedEin,
    LocalModule provides module,
  ) {
    Column(
      modifier = modifier,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      TopBar(
        deviceStream = vm.deviceStream,
        moduleStream = vm.moduleStream,
        updateModule = vm::updateModule,
        enqueue = vm::enqueueOutStream,
        enqueueRaw = vm::enqueueRawOutStream,
        postString = vm::postString,
        prefs = prefs,
        updatePrefs = vm::updateUserPrefs,
        pollingState = pollingState,
        updatePollingState = vm::updatePollingState,
        updateModuleType = updateModuleType,
        navigate = navigateTo,
        modifier =
          Modifier
            .requiredHeight(topBarHeight)
            .background(
              MaterialTheme.colorScheme.primaryContainer,
              shape = RectangleShape,
            ),
      )

      MainArea(
        enqueue = vm::enqueueOutStream,
        postEvent = { vm.postString(Event.Type.Info, it) },
        capturingSummaries = capturingSummaries,
        detections = activeDetections,
        activeSummaries = activeSummaries,
        prefs = prefs,
        module = module,
        subjects = subjects,
        saveSubject = vm::saveSubject,
        deleteSubject = vm::deleteSubject,
        deactivateSubject = vm::deactivateSubjects,
        modalState = modalState,
        updateModalState = vm::updateModalState,
        terminalLocation = terminalLocation,
        mission = mission,
        actions = actions,
        modifier = Modifier.weight(1f).fillMaxWidth(),
        savedState = savedState,
        mapViewModel = mapViewModel,
      )
    }
  }
}
