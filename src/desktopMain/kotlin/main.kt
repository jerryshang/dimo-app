@file:Suppress("ktlint:standard:filename")

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.wanontech.dimo.APP_TITLE
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.Localizer
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.UserPreferencesRepository
import com.wanontech.dimo.createDataStore
import com.wanontech.dimo.data.DriverFactory
import com.wanontech.dimo.data.createDatabase
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.DirectMessageProcessor
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.alpha.AlphaConnector
import com.wanontech.dimo.module.beta.BetaConnector
import com.wanontech.dimo.ui.App
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

fun main() =
  application {
    val applicationScope = CoroutineScope(SupervisorJob())

    val database = createDatabase(DriverFactory())
    val eventManager = EventManager(Localizer())
    val prefsRepo = UserPreferencesRepository(createDataStore())
    val prefsStream =
      prefsRepo
        .prefsStream
        .stateIn(
          scope = applicationScope,
          started = SharingStarted.Eagerly,
          initialValue = UserPreferences.NotReady,
        )
    val moduleSettingStates = mutableMapOf<ModuleSettingKey, ModuleSettingState>()

    val inStream = MutableSharedFlow<MessageContent>()
    val outStream = MutableSharedFlow<MessageContent>()
    val deviceStream: MutableStateFlow<Device> = MutableStateFlow(Device.None)
    val moduleStream: MutableStateFlow<Module> = MutableStateFlow(Module.ModuleDummy)
    val einStream: MutableStateFlow<Ein> = MutableStateFlow(Ein.None)
    val locationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
    val terminalLocationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
    val missionStream: MutableStateFlow<Mission> = MutableStateFlow(Mission.None)

    val viewModel =
      AppViewModel(
        db = database,
        em = eventManager,
        moduleSettingStates = moduleSettingStates,
        _outStream = outStream,
        _deviceStream = deviceStream,
        _moduleStream = moduleStream,
        _einStream = einStream,
        prefsStream = prefsStream,
        prefsRepo = prefsRepo,
        _locationStream = locationStream,
        _terminalLocationStream = terminalLocationStream,
      )

    val targetsStream: StateFlow<List<Target>> =
      viewModel.targetStream.stateIn(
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
        moduleStream = moduleStream,
        einStream = einStream,
        missionStream = missionStream,
        targetsStream = targetsStream,
      )
    CoroutineScope(Dispatchers.IO).launch {
      messageProcessor.start()
    }

    val connector =
      if (false) {
        AlphaConnector(
          inStream = inStream,
          outStream = outStream,
          deviceStream = deviceStream,
          moduleStream = moduleStream,
        )
      } else {
        BetaConnector(
          inStream = inStream,
          outStream = outStream,
          deviceStream = deviceStream,
          moduleStream = moduleStream,
        )
      }
    CoroutineScope(Dispatchers.Default).launch {
      connector.start()
    }

    Window(onCloseRequest = ::exitApplication, title = APP_TITLE) { App(viewModel) }
  }
