package com.wanontech.dimo

import android.app.Application
import android.content.Context
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.DriverFactory
import com.wanontech.dimo.data.createDatabase
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.di.appModules
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.mock.mock
import com.wanontech.dimo.module.BoardConfig
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.PackedMessageProcessor
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_sdk_registering
import com.wanontech.dimo.vehicle.DjiCallback
import com.wanontech.dimo.vehicle.MessageHandler
import dji.v5.manager.SDKManager
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin

class DimoApp :
  Application(),
  DefaultLifecycleObserver {
  private val applicationScope = CoroutineScope(SupervisorJob())

  private lateinit var database: Database
  private lateinit var eventManager: EventManager
  private lateinit var prefsRepo: UserPreferencesRepository
  private lateinit var prefsStream: StateFlow<UserPreferences>

  private val moduleSettingStates = mutableMapOf<ModuleSettingKey, ModuleSettingState>()

  private val outStream = MutableSharedFlow<MessageContent>()
  private val rawOutStream = MutableSharedFlow<ByteArray>()
  private val deviceStream: MutableStateFlow<Device> = MutableStateFlow(Device.None)
  private val moduleStream: MutableStateFlow<Module> = MutableStateFlow(Module.ModuleDummy)
  private val boardConfigStream: MutableStateFlow<BoardConfig> =
    MutableStateFlow(BoardConfig.default)

  private val locationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
  private val terminalLocationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
  private val missionStream: MutableStateFlow<Mission> = MutableStateFlow(Mission.None)

  private lateinit var messageProcessor: PackedMessageProcessor
  lateinit var viewModel: AppViewModel

  override fun attachBaseContext(base: Context?) {
    super.attachBaseContext(base)
    com.cySdkyc.clx.Helper
      .install(this)
  }

  override fun onCreate() {
    super<Application>.onCreate()

    // init logger
    Napier.base(DebugAntilog())
    Napier.d("DimoApp.onCreate")

    // init di
    startKoin {
      androidLogger()
      androidContext(this@DimoApp)
      modules(appModules())
    }

    CoreService.start(applicationContext)

    ProcessLifecycleOwner.get().lifecycle.addObserver(this)

    // init view model
    database = createDatabase(DriverFactory(applicationContext))
    defaults.initialSubjects.forEach {
      database.subjectQueries.safeInsert(
        Subject.template().copy(ein = it, note = it.takeLast(4)).saveable(),
      )
    }

    eventManager = EventManager()

    prefsRepo = UserPreferencesRepository(createDataStore(applicationContext))
    prefsStream =
      prefsRepo
        .prefsStream
        .stateIn(
          scope = applicationScope,
          started = SharingStarted.Eagerly,
          initialValue = UserPreferences.None,
        )

    viewModel =
      AppViewModel(
        db = database,
        _outStream = outStream,
        rawOutStream = rawOutStream,
        _deviceStream = deviceStream,
        _moduleStream = moduleStream,
        boardConfigStream = boardConfigStream,
        prefsStream = prefsStream,
        prefsRepo = prefsRepo,
        _locationStream = locationStream,
        _terminalLocationStream = terminalLocationStream,
        moduleSettingStates = moduleSettingStates,
        missionStream = missionStream,
      )

    // init message processor
    val subjectsStream: StateFlow<List<Subject>> =
      viewModel.subjectsStream.stateIn(
        scope = applicationScope,
        started = SharingStarted.Eagerly,
        initialValue = listOf(),
      )

    val inStream: MutableSharedFlow<PackedMessage> = GlobalContext.get().get()

    val combinedInStream =
      inStream
        .recombine(applicationScope)
        .shareIn(applicationScope, started = SharingStarted.Lazily, replay = 0)

    messageProcessor =
      PackedMessageProcessor(
        db = database,
        em = eventManager,
        moduleSettingStates = moduleSettingStates,
        prefs = prefsStream,
        inStream = combinedInStream,
        outStream = outStream,
        deviceStream = deviceStream,
        moduleStream = moduleStream,
        missionStream = missionStream,
        locationStream = locationStream,
        subjectsStream = subjectsStream,
        pollingStateStream = viewModel.pollingStateStream,
        updatePollingState = viewModel::updatePollingState,
        omStream = viewModel.omStream,
      )
    applicationScope.launch {
      messageProcessor.start()
    }

    // init data channel
    // init dji msdk
    eventManager.post(message = Res.string.event_dji_sdk_registering)
    CoroutineScope(Dispatchers.Main).launch {
      delay(3000)
      SDKManager
        .getInstance()
        .init(this@DimoApp, DjiCallback(eventManager, prefsStream, boardConfigStream))
    }

    val messageHandler =
      MessageHandler(
        outStream,
        rawOutStream,
        deviceStream,
        moduleStream,
        boardConfigStream,
        eventManager,
      )
    applicationScope.launch {
      messageHandler.handle()
    }

    // simulation
    applicationScope.launch {
      mock(viewModel)
    }

    // obscuration, to remove someday
    applicationScope.launch {
      viewModel.omStream.collect {
        Napier.v("obscuration: $it")
      }
    }
  }

  override fun onStop(owner: LifecycleOwner) {
    super.onStop(owner)

    when (prefsStream.value.security.vacuumMode) {
      UserPreferences.VacuumMode.KeepSubjects -> database.functionalQueries.vacuumData()
      UserPreferences.VacuumMode.All -> database.functionalQueries.vacuumDataExceptSubjects()
      UserPreferences.VacuumMode.None -> {}
    }
  }
}
