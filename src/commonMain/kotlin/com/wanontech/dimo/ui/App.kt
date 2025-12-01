package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.data.SubjectRepository
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.defaults
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.ui.history.HistoryScreen
import com.wanontech.dimo.ui.history.HistoryViewModel
import com.wanontech.dimo.ui.home.HomeScreen
import com.wanontech.dimo.ui.map.MapViewModel
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import dev.tireless.meh.theme.ControlSize
import io.github.aakira.napier.Napier
import kotlin.uuid.Uuid

// screen dp
// dji pm430 (pro enterprise): 768 * 432
// dji rm700 768 * 480
val topBarHeight = ControlSize.Medium.dp

@Composable
fun App(
  vm: AppViewModel,
  mapViewModel: MapViewModel,
  setBoardType: (MountableType) -> Unit = {},
) {
  val boardConfig by vm.boardConfigStream.collectAsState()

  val uiState by vm.uiStateStream.collectAsState()
  val prefs by vm.prefsStream.collectAsState()
  val mission by vm.missionStream.collectAsState()
  val metrics by vm.missionMetricsStream.collectAsState(listOf())
  val events by vm.eventsStream.collectAsState()
  val device by vm.deviceStream.collectAsState()
  val cloudState by vm.cloudStateStream.collectAsState()
  val release by vm.releaseStateStream.collectAsState()
  val gridMode by vm.gridModeStream.collectAsState()

  val subjects by vm.subjectsStream.collectAsState(listOf())
  val activeSubjects by vm.activeSubjects.collectAsState(listOf())

  val actions =
    Actions(
      newMission = vm::newMission,
      deleteMission = vm::deleteMission,
      fetchMissionMetrics = vm::missionMetrics,
      deactivateSubjects = vm::deactivateSubjects,
      vacuumData = { vm.db.functionalQueries.vacuumDataExceptSubjects() },
      sendHex = vm::enqueueRawOutStream,
      saveMetric = {
        Napier.v("metric: $it.saveable()")
        vm.db.metricQueries.insert(it.saveable())
      },
    )

  CompositionLocalProvider(
    LocalEvents provides events,
    LocalEventsHolder provides vm.eventManager,
    LocalPrefs provides prefs,
    LocalUpdatePrefs provides vm::updatePrefs,
    LocalEnqueue provides vm::enqueueOutStream,
    LocalEnqueueRaw provides vm::enqueueRawOutStream,
    LocalActions provides actions,
    LocalMission provides mission,
    LocalMetrics provides metrics,
    LocalSubjects provides subjects,
    LocalActiveSubjects provides activeSubjects,
    LocalActivateSubject provides vm::activateSubject,
    LocalDeactivateSubject provides vm::deactivateSubject,
    LocalBoardConfig provides boardConfig,
    LocalUpdateBoardConfig provides { vm.boardConfigStream.value = it },
    LocalUiState provides uiState,
    LocalUpdateUiState provides vm::updateUiState,
    LocalDevice provides device,
    LocalCloudState provides cloudState,
    LocalReleaseState provides release,
    LocalUpdateReleaseState provides vm::updateReleaseState,
    LocalCheckForUpdates provides vm::checkForUpdates,
    LocalUpdateCloudState provides vm::updateCloudState,
    LocalSetBoardType provides setBoardType,
    LocalGridMode provides gridMode,
    LocalUpdateGridMode provides vm::updateGridMode,
  ) {
    val showOutline =
      defaults.featEngineering && prefs.engineering.engineeringEnabled && prefs.ui.showOutline
    AppTheme(theme = prefs.ui.theme, outline = showOutline) {
      EventsToaster(
        onRemoveMessage = { vm.eventManager.markRead(Uuid.parse(it)) },
      )

      when (uiState.screen) {
        Screen.Home -> {
          HomeScreen(
            vm = vm,
            mapViewModel = mapViewModel,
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
                  missionStream = vm.missionStream,
                )
              },
            subjectViewModel =
              viewModel {
                SubjectViewModel(
                  subjectRepo = SubjectRepository(vm.db),
                  prefsStream = vm.prefsStream,
                  eventsHolder = vm.eventManager,
                )
              },
            onBack = { vm.updateUiState(Screen.Home) },
          )
        }

        Screen.Subjects -> TODO()
        Screen.Landing -> TODO()
        Screen.Prefs -> TODO()
      }
    }
  }
}
