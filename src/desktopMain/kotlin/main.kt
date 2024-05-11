@file:Suppress("ktlint:standard:filename")

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.wanontech.dimo.APP_TITLE
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.Localizer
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
import com.wanontech.dimo.module.DirectMessageProcessor
import com.wanontech.dimo.module.alpha.AlphaConnector
import com.wanontech.dimo.module.beta.BetaConnector
import com.wanontech.dimo.ui.App
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

fun main() =
  application {
    val database = createDatabase(DriverFactory())
    val prefsRepo = UserPreferencesRepository(createDataStore())
    val eventManager = EventManager(Localizer())

    val inStream = MutableSharedFlow<MessageContent>()
    val outStream = MutableSharedFlow<MessageContent>()
    val deviceStream: MutableStateFlow<Device> = MutableStateFlow(Device.None)
    val moduleStream: MutableStateFlow<Module> = MutableStateFlow(Module.ModuleDummy)
    val einStream: MutableStateFlow<Ein> = MutableStateFlow(Ein.None)
    val locationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
    val terminalLocationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
    val missionStream: MutableStateFlow<Mission> = MutableStateFlow(Mission.None)
    val messageProcessor =
      DirectMessageProcessor(
        inStream = inStream,
        db = database,
        em = eventManager,
        outStream = outStream,
        moduleStream = moduleStream,
        einStream = einStream,
        missionStream = missionStream,
      )
    CoroutineScope(Dispatchers.IO).launch {
      messageProcessor.start()
    }

    val connector =
      if (true) {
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
        )
      }
    CoroutineScope(Dispatchers.Default).launch {
      connector.start()
    }

    val viewModel =
      AppViewModel(
        db = database,
        em = eventManager,
        _outStream = outStream,
        _deviceStream = deviceStream,
        _moduleStream = moduleStream,
        _einStream = einStream,
        _prefsRepo = prefsRepo,
        _locationStream = locationStream,
        _terminalLocationStream = terminalLocationStream,
      )

    Window(onCloseRequest = ::exitApplication, title = APP_TITLE) { App(viewModel) }
  }
