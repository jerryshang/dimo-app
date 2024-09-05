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
import com.wanontech.dimo.di.appModule
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.mock.AlphaDemonstrator
import com.wanontech.dimo.mock.AlphaGoldfinger
import com.wanontech.dimo.mock.BetaDemonstrator
import com.wanontech.dimo.mock.NilSimulator
import com.wanontech.dimo.mock.Simulator
import com.wanontech.dimo.module.MockMode
import com.wanontech.dimo.module.ModuleAdaptor
import com.wanontech.dimo.module.ModuleConfig
import com.wanontech.dimo.module.ModuleProvider
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.PackedMessageProcessor
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_sdk_registering
import com.wanontech.dimo.vehicle.DjiCallback
import com.wanontech.dimo.vehicle.DjiDataReceiver
import com.wanontech.dimo.vehicle.MessageHandler
import com.wanontech.dimo.vehicle.clearPayloadListeners
import com.wanontech.dimo.vehicle.listenOnPayload
import dji.v5.manager.SDKManager
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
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

  private val inStream = MutableSharedFlow<PackedMessage>()
  private val outStream = MutableSharedFlow<MessageContent>()
  private val rawOutStream = MutableSharedFlow<ByteArray>()
  private val deviceStream: MutableStateFlow<Device> = MutableStateFlow(Device.None)
  private val moduleStream: MutableStateFlow<Module> = MutableStateFlow(Module.ModuleDummy)
  private val moduleConfigStream: MutableStateFlow<ModuleConfig> =
    MutableStateFlow(ModuleConfig.default)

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
      modules(appModule())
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
        em = eventManager,
        _outStream = outStream,
        rawOutStream = rawOutStream,
        _deviceStream = deviceStream,
        _moduleStream = moduleStream,
        moduleConfigStream = moduleConfigStream,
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
    eventManager.post(res = Res.string.event_dji_sdk_registering)
    SDKManager.getInstance().init(this, DjiCallback(eventManager, prefsStream, moduleConfigStream))
    val receiver = DjiDataReceiver(inStream, applicationScope)

    val messageHandler =
      MessageHandler(
        outStream,
        rawOutStream,
        deviceStream,
        moduleStream,
        moduleConfigStream,
        eventManager,
      )
    applicationScope.launch {
      messageHandler.handle()
    }

    var simulator: Simulator? = NilSimulator

    applicationScope.launch {
      moduleConfigStream.map { it.mock }.distinctUntilChanged().collect {
        Napier.v("mock mode: $it")
        val cfg = moduleConfigStream.value
        when (it) {
          MockMode.Disabled -> {
            simulator?.stop()
            simulator = null

            if (cfg.adaptor is ModuleAdaptor.Dji) {
              listenOnPayload(cfg.adaptor.payloadPosition, eventManager, receiver)
            }
          }

          MockMode.Demonstration -> {
            simulator?.stop()
            simulator = null

            if (cfg.adaptor is ModuleAdaptor.Dji) {
              clearPayloadListeners(eventManager)
            }
            Napier.v("demonstrator, type: ${moduleConfigStream.value.type}")
            simulator =
              when (moduleConfigStream.value.type) {
                ModuleProvider.Fdd ->
                  AlphaDemonstrator(
                    ModuleProvider.Fdd,
                    legacyMock = viewModel.legacyMock,
                  )

                ModuleProvider.Tdd ->
                  AlphaDemonstrator(
                    ModuleProvider.Tdd,
                    legacyMock = viewModel.legacyMock,
                  )

                ModuleProvider.Beta -> BetaDemonstrator(legacyMock = viewModel.legacyMock)
                ModuleProvider.Alpha -> NilSimulator
                ModuleProvider.Unspecified -> NilSimulator
              }.apply { start() }
          }

          MockMode.Goldfinger -> {
            simulator?.stop()
            simulator = null

            simulator =
              when (moduleConfigStream.value.type) {
                ModuleProvider.Fdd -> AlphaGoldfinger(ModuleProvider.Fdd)
                ModuleProvider.Tdd -> AlphaGoldfinger(ModuleProvider.Tdd)
                ModuleProvider.Beta -> BetaDemonstrator(legacyMock = viewModel.legacyMock)
                ModuleProvider.Alpha -> NilSimulator
                ModuleProvider.Unspecified -> NilSimulator
              }.apply { start() }

            if (cfg.adaptor is ModuleAdaptor.Dji) {
              listenOnPayload(cfg.adaptor.payloadPosition, eventManager, receiver)
            }
          }
        }
      }
    }

    applicationScope.launch {
      moduleConfigStream.map { it.adaptor }.distinctUntilChanged().collect {
        Napier.v("adaptor: $it")
        when (it) {
          ModuleAdaptor.Mock -> {
            simulator?.stop()

            onMockChanged(moduleConfigStream.value) { simulator = it }
          }

          is ModuleAdaptor.Dji -> {
            listenOnPayload(it.payloadPosition, eventManager, receiver)
          }

          else -> {
            Napier.v("adaptor: $it, no action needed")
          }
        }
      }
    }

    applicationScope.launch {
      moduleConfigStream.map { it.type }.distinctUntilChanged().collect {
        Napier.v("module type: $it")
        if (moduleConfigStream.value.mock != MockMode.Disabled) {
          val cfg = moduleConfigStream.value
          simulator?.stop()
          onMockChanged(cfg) { simulator = it }
        }
      }
    }

    // obscuration, to remove someday
    applicationScope.launch {
      viewModel.omStream.collect {
        Napier.v("obscuration: $it")
      }
    }
  }

  private fun onMockChanged(
    cfg: ModuleConfig,
    updateSimulator: (Simulator?) -> Unit,
  ) {
    when (cfg.mock) {
      MockMode.Demonstration -> {
        clearPayloadListeners(eventManager)
        val sim =
          when (cfg.type) {
            ModuleProvider.Fdd ->
              AlphaDemonstrator(
                ModuleProvider.Fdd,
                legacyMock = viewModel.legacyMock,
              )

            ModuleProvider.Tdd ->
              AlphaDemonstrator(
                ModuleProvider.Tdd,
                legacyMock = viewModel.legacyMock,
              )

            ModuleProvider.Beta -> BetaDemonstrator(legacyMock = viewModel.legacyMock)
            ModuleProvider.Alpha -> NilSimulator
            ModuleProvider.Unspecified -> NilSimulator
          }.apply { start() }
        updateSimulator(sim)
      }

      MockMode.Goldfinger -> {
        val sim =
          when (cfg.type) {
            ModuleProvider.Fdd -> AlphaGoldfinger(ModuleProvider.Fdd)
            ModuleProvider.Tdd -> AlphaGoldfinger(ModuleProvider.Tdd)
            ModuleProvider.Beta -> BetaDemonstrator(legacyMock = viewModel.legacyMock)
            ModuleProvider.Alpha -> NilSimulator
            ModuleProvider.Unspecified -> NilSimulator
          }.apply { start() }
        updateSimulator(sim)
      }

      MockMode.Disabled -> {}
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
