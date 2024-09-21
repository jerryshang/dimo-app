@file:Suppress("ktlint:standard:filename")

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wanontech.dimo.APP_TITLE
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.UserPreferencesRepository
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.createDataStore
import com.wanontech.dimo.data.DriverFactory
import com.wanontech.dimo.data.createDatabase
import com.wanontech.dimo.di.appModules
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.mock.mock
import com.wanontech.dimo.module.Connector
import com.wanontech.dimo.module.DirectMessageProcessor
import com.wanontech.dimo.module.alpha.AlphaConnector
import com.wanontech.dimo.module.beta.BetaConnector
import com.wanontech.dimo.ui.App
import com.wanontech.dimo.ui.map.MapViewModel
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

fun main() =
  application {
    Napier.base(DebugAntilog())

    startKoin {
      modules(appModules())
    }

    val applicationScope = CoroutineScope(SupervisorJob())

    val database = createDatabase(DriverFactory())
    val eventManager: EventManager = GlobalContext.get().get()
    val prefsRepo = UserPreferencesRepository(createDataStore())
    val prefsStream =
      prefsRepo
        .prefsStream
        .stateIn(
          scope = applicationScope,
          started = SharingStarted.Eagerly,
          initialValue = UserPreferences.None,
        )
    val moduleSettingStates = mutableMapOf<ModuleSettingKey, ModuleSettingState>()

    val inStream = MutableSharedFlow<MessageContent>()
    val outStream = MutableSharedFlow<MessageContent>()
    val rawOutStream = MutableSharedFlow<ByteArray>()
    val deviceStream: MutableStateFlow<Device> = MutableStateFlow(Device.None)
    val boardStream: MutableStateFlow<Board> = MutableStateFlow(Board.BoardDummy)
    val boardConfigStream: MutableStateFlow<BoardConfig> = MutableStateFlow(BoardConfig.default)
    val locationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
    val terminalLocationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
    val missionStream: MutableStateFlow<Mission> = MutableStateFlow(Mission.None)

    val moduleConnectorStream: MutableStateFlow<MountableType> = MutableStateFlow(MountableType.Dummy)

    val viewModel =
      AppViewModel(
        db = database,
        _outStream = outStream,
        rawOutStream = rawOutStream,
        _deviceStream = deviceStream,
        _boardStream = boardStream,
        boardConfigStream = boardConfigStream,
        prefsStream = prefsStream,
        prefsRepo = prefsRepo,
        _locationStream = locationStream,
        moduleSettingStates = moduleSettingStates,
        missionStream = missionStream,
      )

    val subjectsStream: StateFlow<List<Subject>> =
      viewModel.subjectsStream.stateIn(
        scope = applicationScope,
        started = SharingStarted.Eagerly,
        initialValue = listOf(),
      )

    val messageProcessor =
      DirectMessageProcessor(
        inStream = inStream,
        db = database,
        em = eventManager,
        outStream = outStream,
        prefs = prefsStream,
        moduleSettingStates = moduleSettingStates,
        deviceStream = deviceStream,
        boardStream = boardStream,
        missionStream = missionStream,
        subjectsStream = subjectsStream,
        pollingStateStream = viewModel.pollingStateStream,
        updatePollingState = viewModel::updatePollingState,
      )
    CoroutineScope(Dispatchers.IO).launch {
      messageProcessor.start()
    }

    applicationScope.launch {
      moduleConnectorStream.collect { type ->
        when (type) {
          MountableType.Alpha, MountableType.Tdd, MountableType.Fdd -> {
            AlphaConnector(
              inStream = inStream,
              outStream = outStream,
              deviceStream = deviceStream,
              boardStream = boardStream,
              rawOutStream = rawOutStream,
            )
          }

          MountableType.Beta ->
            BetaConnector(
              inStream = inStream,
              outStream = outStream,
              deviceStream = deviceStream,
              boardStream = boardStream,
            )

          else ->
            object : Connector {
              override suspend fun start() {
                Napier.i("dummy connector")
              }
            }
        }.run {
          boardStream.emit(Board.template(type))
          start()
        }
      }
    }

    // simulation
    applicationScope.launch {
      mock(viewModel)
    }

    Window(
      onCloseRequest = {
        when (prefsStream.value.security.vacuumMode) {
          UserPreferences.VacuumMode.KeepSubjects -> database.functionalQueries.vacuumData()
          UserPreferences.VacuumMode.All -> database.functionalQueries.vacuumDataExceptSubjects()
          UserPreferences.VacuumMode.None -> {}
        }
        exitApplication()
      },
      state = rememberWindowState(width = 768.dp, height = 432.dp),
      title = APP_TITLE,
    ) {
      App(
        vm = viewModel,
        mapViewModel =
          viewModel {
            MapViewModel(
              db = database,
              prefsStream = viewModel.prefsStream,
              missionStream = viewModel.missionStream,
              focusedEinStream = viewModel.focusedEinStream,
              locationStream = viewModel.locationStream,
              terminalLocationStream = terminalLocationStream,
            )
          },
        setBoardType = {
          applicationScope.launch {
            moduleConnectorStream.emit(it)
            boardStream.emit(Board.template(it))
          }
        },
      )
    }
  }
