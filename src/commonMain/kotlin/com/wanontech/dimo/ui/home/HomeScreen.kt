package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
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
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes

@Composable
fun HomeScreen(
  vm: AppViewModel,
  mapViewModel: com.wanontech.dimo.ui.map.MapViewModel,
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
  val subjectSummaries by vm.subjectSummariesStream.collectAsState(listOf())

  val capturingSummaries by vm.capturesStream.collectAsState(listOf())
  val pollingState by vm.pollingStateStream.collectAsState()

  val terminalLocation by vm.terminalLocationStream.collectAsState()

  val mission by vm.missionStream.collectAsState()

  val focusedEin by vm.focusedEinStream.collectAsState()
  CompositionLocalProvider(
    LocalFocusedEin provides focusedEin,
    LocalFocusOnEin provides vm::updateFocusedEin,
    LocalModule provides module,
  ) {
    Box(
      modifier = modifier,
    ) {
      MainArea(
        enqueue = vm::enqueueOutStream,
        postEvent = { vm.postString(Event.Type.Info, it) },
        capturingSummaries = capturingSummaries,
        subjectSummaries = subjectSummaries,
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
        modifier = Modifier.fillMaxSize(),
        savedState = savedState,
        mapViewModel = mapViewModel,
      )

      Column(modifier = Modifier.fillMaxWidth()) {
        TopBar(
          deviceStream = vm.deviceStream,
          moduleStream = vm.moduleStream,
          updateModule = vm::updateModule,
          enqueue = vm::enqueueOutStream,
          enqueueRaw = vm::enqueueRawOutStream,
          postString = vm::postString,
          prefs = prefs,
          updatePrefs = vm::updatePrefs,
          pollingState = pollingState,
          updatePollingState = vm::updatePollingState,
          updateModuleType = updateModuleType,
          navigate = navigateTo,
          modifier = Modifier.fillMaxWidth().requiredHeight(Sizes.topBarHeight),
        )
        HorizontalDivider(
          modifier = Modifier.fillMaxWidth(),
          thickness = 2.dp,
          color = Colors.divider,
        )
      }
    }
  }
}
