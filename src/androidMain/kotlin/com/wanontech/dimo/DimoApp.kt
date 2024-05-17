package com.wanontech.dimo

import android.app.Application
import android.content.Context
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.DriverFactory
import com.wanontech.dimo.data.createDatabase
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.PackedMessageProcessor
import com.wanontech.dimo.vehicle.DjiCallback
import com.wanontech.dimo.vehicle.DjiHandler
import com.wanontech.helper.log
import dji.v5.manager.SDKManager
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DimoApp : Application() {
  private val applicationScope = CoroutineScope(SupervisorJob())

  private lateinit var database: Database
  private lateinit var eventManager: EventManager
  private val prefsRepo = UserPreferencesRepository(createDataStore(this))
  private val prefsStream =
    prefsRepo
      .prefsStream
      .stateIn(
        scope = applicationScope,
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences.NotReady,
      )
  private val moduleSettingStates = mutableMapOf<ModuleSettingKey, ModuleSettingState>()

  private val inStream = MutableSharedFlow<PackedMessage>()
  private val outStream = MutableSharedFlow<MessageContent>()
  private val deviceStream: MutableStateFlow<Device> = MutableStateFlow(Device.None)
  private val moduleStream: MutableStateFlow<Module> = MutableStateFlow(Module.ModuleDummy)
  private val einStream: MutableStateFlow<Ein> = MutableStateFlow(Ein.None)
  private val locationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
  private val terminalLocationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
  private val missionStream: MutableStateFlow<Mission> = MutableStateFlow(Mission.None)

  private lateinit var messageProcessor: PackedMessageProcessor
  lateinit var viewModel: AppViewModel

  override fun attachBaseContext(base: Context) {
    super.attachBaseContext(base)
    com.secneo.sdk.Helper.install(this)
  }

  override fun onCreate() {
    super.onCreate()

    database = createDatabase(DriverFactory(applicationContext))
    eventManager = EventManager(Localizer(applicationContext))

    viewModel =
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
    messageProcessor =
      PackedMessageProcessor(
        db = database,
        em = eventManager,
        moduleSettingStates = moduleSettingStates,
        prefs = prefsStream,
        rawInStream = inStream,
        outStream = outStream,
        deviceStream = deviceStream,
        moduleStream = moduleStream,
        einStream = einStream,
        missionStream = missionStream,
        locationStream = locationStream,
        targetsStream = targetsStream,
      )
    applicationScope.launch {
      messageProcessor.start()
    }

    // Initialize MSDK
    eventManager.post("Initializing Dji SDK...")
    SDKManager.getInstance().init(this, DjiCallback(eventManager))

    val djiHandler = DjiHandler(inStream, outStream, deviceStream, moduleStream, applicationScope)
    applicationScope.launch {
      djiHandler.send()
    }

    PayloadIndexType.entries.forEach {
      PayloadCenter.getInstance().payloadManager[it]?.addPayloadDataListener(djiHandler)
      log("callback registered on ${it.name}")
    }
  }
}
