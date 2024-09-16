package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.benasher44.uuid.Uuid
import com.dokar.sonner.Toast
import com.dokar.sonner.Toaster
import com.dokar.sonner.listenMany
import com.dokar.sonner.rememberToasterState
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.data.SubjectRepository
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.ui.history.HistoryScreen
import com.wanontech.dimo.ui.history.HistoryViewModel
import com.wanontech.dimo.ui.home.HomeScreen
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import com.wanontech.dimo.ui.theme.AppTheme
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.map

@Composable
fun App(
  vm: AppViewModel,
  mapViewModel: MapViewModel,
  updateModuleType: (ModuleType) -> Unit,
) {
  val toaster =
    rememberToasterState {
      vm.em.read(Uuid.fromString(it.id.toString()))
    }
  LaunchedEffect(vm, toaster) {
    val toastsFlow =
      vm.em.eventsStream.map { it.map { Toast(id = it.id.toString(), message = it.message) } }
    toaster.listenMany(toastsFlow)
  }
  Toaster(state = toaster)

  val limitedEnabled by vm.limitedEnabledStream.collectAsState()
  val boardConfig by vm.boardConfigStream.collectAsState()

  val uiState by vm.uiStateStream.collectAsState()
  val prefs by vm.prefsStream.collectAsState()
  val events by vm.eventsStream.collectAsState()
  val device by vm.deviceStream.collectAsState()
  val cloudState by vm.cloudStateStream.collectAsState()

  val actions =
    Actions(
      newMission = vm::newMission,
      deleteMission = vm::deleteMission,
      fetchMissionMetrics = vm::missionMetrics,
      deactivateSubjects = vm::deactivateSubjects,
      deliverSubjects = vm::deliverSubjects,
      vacuumData = { vm.db.functionalQueries.vacuumDataExceptSubjects() },
      sendHex = vm::enqueueRawOutStream,
      saveMetric = {
        Napier.v("metric: $it.saveable()")
        vm.db.metricQueries.insert(it.saveable())
      },
    )

  CompositionLocalProvider(
    LocalEvents provides events,
    LocalEventsHolder provides vm.em,
    LocalToaster provides toaster,
    LocalPrefs provides prefs,
    LocalUpdatePrefs provides vm::updatePrefs,
    LocalEnqueue provides vm::enqueueOutStream,
    LocalActions provides actions,
    LocalLimitedEnabled provides limitedEnabled,
    LocalUnlimit provides { vm.limitedEnabledStream.value = false },
    LocalBoardConfig provides boardConfig,
    LocalUpdateBoardConfig provides { vm.boardConfigStream.value = it },
    LocalUiState provides uiState,
    LocalUpdateUiState provides vm::updateUiState,
    LocalDevice provides device,
    LocalCloudState provides cloudState,
    LocalUpdateCloudState provides vm::updateCloudState,
  ) {
    AppTheme(prefs.ui.theme) {
      Obstruction(vm = vm)
      when (uiState.screen) {
        Screen.Home -> {
          HomeScreen(
            vm = vm,
            mapViewModel = mapViewModel,
            prefs = prefs,
            updateModuleType = updateModuleType,
            actions = actions,
            modifier = Modifier.fillMaxSize(),
          )
        }

        is Screen.History -> {
          HistoryScreen(
            currentOnly = (uiState.screen as Screen.History).currentOnly,
            historyViewModel =
              viewModel {
                HistoryViewModel(
                  db = vm.db,
                  subjectRepo = SubjectRepository(vm.db),
                  missionStream = vm.missionStream,
                )
              },
            subjectViewModel =
              viewModel {
                SubjectViewModel(
                  subjectRepo = SubjectRepository(vm.db),
                  prefsStream = vm.prefsStream,
                )
              },
            onBack = { vm.updateUiState(Screen.Home) },
            actions = actions,
          )
        }

        Screen.Subjects -> TODO()

        Screen.Landing -> TODO()
        Screen.Prefs -> TODO()
      }
    }
  }
}
