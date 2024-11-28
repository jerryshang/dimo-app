package com.wanontech.dimo

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import androidx.core.content.FileProvider
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.wanontech.dimo.Event.Level
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.DriverFactory
import com.wanontech.dimo.data.createDatabase
import com.wanontech.dimo.di.appModules
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.mock.mock
import com.wanontech.dimo.module.PackedMessageProcessor
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_sdk_registering
import com.wanontech.dimo.update.ReleaseProgress
import com.wanontech.dimo.update.UpdaterService
import com.wanontech.dimo.vehicle.DjiCallback
import com.wanontech.dimo.vehicle.MessageHandler
import dji.v5.manager.SDKManager
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.prepareGet
import io.ktor.http.encodeURLPath
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.io.readByteArray
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import java.io.File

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
  private val boardStream: MutableStateFlow<Board> = MutableStateFlow(Board.BoardDummy)
  private val boardConfigStream: MutableStateFlow<BoardConfig> =
    MutableStateFlow(BoardConfig.default)

  private val locationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
  private val missionStream: MutableStateFlow<Mission> = MutableStateFlow(Mission.None)

  private lateinit var messageProcessor: PackedMessageProcessor
  lateinit var viewModel: AppViewModel

  override fun attachBaseContext(base: Context?) {
    super.attachBaseContext(base)
    com.cySdkyc.clx.Helper
      .install(this)
    xcrash.XCrash.init(this)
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
        _boardStream = boardStream,
        boardConfigStream = boardConfigStream,
        prefsStream = prefsStream,
        prefsRepo = prefsRepo,
        _locationStream = locationStream,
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
        boardStream = boardStream,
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
        boardStream,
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

    applicationScope.launch {
      viewModel.releaseStateStream.collectLatest { release ->
        if (release.progress == ReleaseProgress.Ready && release.file != null) {
          CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            UpdaterService.client
              .use { client ->
                try {
                  val fileName = release.file.name

                  val apkFile =
                    File(
                      applicationContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS),
                      fileName,
                    )

                  if (!apkFile.exists()) {
                    Napier.v("url: ${defaults.releaseServer}/$fileName")
                    client
                      .prepareGet("${defaults.releaseServer}/${fileName.encodeURLPath()}")
                      .execute { response ->
                        val channel: ByteReadChannel = response.body()
                        while (!channel.isClosedForRead) {
                          val packet = channel.readRemaining(DEFAULT_BUFFER_SIZE.toLong())
                          while (!packet.exhausted()) {
                            val bytes = packet.readByteArray()
                            apkFile.appendBytes(bytes)
                          }
                        }
                        Napier.v("apk downloaded")
                      }
                  } else {
                    Napier.v("apk already exists")
                  }
                  apkFile
                } catch (e: Exception) {
                  eventManager.post(
                    level = Level.Error,
                    message = "updater error, ${e.stackTraceToString()}",
                  )
                  e.printStackTrace()
                  null
                }
              }?.let { apk ->
                val intent = Intent(Intent.ACTION_VIEW)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK

                val apkUri: Uri =
                  FileProvider
                    .getUriForFile(
                      applicationContext,
                      applicationContext.packageName + ".provider",
                      apk,
                    ).also {
                      intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }

                intent.setDataAndType(apkUri, "application/vnd.android.package-archive")

                // Start APK installation
                applicationContext.startActivity(intent)
              }
          }
        }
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
