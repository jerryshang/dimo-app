package com.wanontech.dimo

import android.app.Application
import android.content.Context
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.DriverFactory
import com.wanontech.dimo.data.createDatabase
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.module.PackedMessageProcessor
import com.wanontech.dimo.vehicle.DjiCallback
import com.wanontech.dimo.vehicle.DjiHandler
import com.wanontech.helper.Location
import com.wanontech.helper.VehicleState
import com.wanontech.helper.id
import com.wanontech.helper.log
import com.wanontech.helper.nextVehicleState
import com.wanontech.helper.tickerGenFlow
import dji.v5.manager.SDKManager
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.random.Random
import kotlin.time.Duration

class DimoApp : Application() {
  private val applicationScope = CoroutineScope(SupervisorJob())

  private lateinit var database: Database
  private val userPrefsRepo by lazy { UserPreferencesRepository(createDataStore(this)) }
  private lateinit var eventManager: EventManager

  private val inStream = MutableSharedFlow<PackedMessage>()
  private val outStream = MutableSharedFlow<MessageContent>()
  private val deviceStream: MutableStateFlow<Device> = MutableStateFlow(Device.Dummy)
  private val moduleStream: MutableStateFlow<Module> = MutableStateFlow(Module.ModuleDummy)
  private val einStream: MutableStateFlow<Ein> = MutableStateFlow(Ein.Nil)

  private lateinit var messageProcessor: PackedMessageProcessor
  lateinit var viewModel: AppViewModel

  @Suppress("ktlint:standard:property-naming")
  private val TAG = this::class.simpleName

  override fun attachBaseContext(base: Context) {
    super.attachBaseContext(base)
    com.secneo.sdk.Helper.install(this)
  }

  override fun onCreate() {
    super.onCreate()

    database = createDatabase(DriverFactory(applicationContext))
    eventManager = EventManager(Localizer(applicationContext))

    messageProcessor =
      PackedMessageProcessor(
        db = database,
        em = eventManager,
        rawInStream = inStream,
        outStream = outStream,
        deviceStream = deviceStream,
        moduleStream = moduleStream,
        einStream = einStream,
      )
    applicationScope.launch {
      messageProcessor.start()
    }

    // Initialize MSDK
    SDKManager.getInstance().init(this, DjiCallback(eventManager))

    val djiHandler = DjiHandler(inStream, outStream, deviceStream, moduleStream, applicationScope)
    applicationScope.launch {
      djiHandler.send()
    }

    PayloadIndexType.entries.forEach {
      PayloadCenter.getInstance().payloadManager[it]?.addPayloadDataListener(djiHandler)
      log("callback registered on ${it.name}")
    }

    viewModel =
      AppViewModel(
        db = database,
        em = eventManager,
        _outStream = outStream,
        _deviceStream = deviceStream,
        _moduleStream = moduleStream,
        _einStream = einStream,
        prefsRepo = userPrefsRepo,
      )

    if (false) {
      // only for test propose
      database.metricQueries.deleteAll()
      var vehicleState =
        VehicleState(
          location =
            Location(
              latitude = HOME_LATITUDE,
              longitude = HOME_LONGITUDE,
              altitude = 100.0f,
            ),
        )
      applicationScope.launch {
        tickerGenFlow(vehicleState, ::nextVehicleState, Duration.parseIsoString("PT3S"))
          .onEach {
            vehicleState = it
            database.metricQueries.insert(
              Metric(
                id = id(),
                t = Clock.System.now(),
                ein = "wanon",
                signalLevel = Random.nextInt(0x7f),
                latitude = it.location?.latitude?.toFloat(),
                longitude = it.location?.longitude?.toFloat(),
                altitude = it.location?.altitude?.toFloat(),
              ).saveable(),
            )
          }.take(20).collect()
      }
    }
  }
}
