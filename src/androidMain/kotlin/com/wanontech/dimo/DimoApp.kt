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
import com.cySdkyc.clx.Helper
import com.wanontech.dimo.Event.Level
import com.wanontech.dimo.board.MessageProcessor
import com.wanontech.dimo.board.PackedMessageProcessor
import com.wanontech.dimo.board.gamma.GammaConnector
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.device.License
import com.wanontech.dimo.di.appModules
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.mock.mock
import com.wanontech.dimo.update.ReleaseProgress
import com.wanontech.dimo.update.UpdaterService
import com.wanontech.dimo.vehicle.DjiCallback
import com.wanontech.dimo.vehicle.MessageHandler
import com.wanontech.helper.log
import dji.v5.manager.SDKManager
import fmtHex
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import io.ktor.client.call.body
import io.ktor.client.request.prepareGet
import io.ktor.http.encodeURLPath
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.readRemaining
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.launch
import kotlinx.io.readByteArray
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import org.koin.dsl.module
import xcrash.XCrash
import java.io.File

class DimoApp :
  Application(),
  DefaultLifecycleObserver {
  private val applicationScope = CoroutineScope(SupervisorJob())

  private lateinit var messageProcessor: PackedMessageProcessor

  override fun attachBaseContext(base: Context?) {
    super.attachBaseContext(base)
    Helper
      .install(this)
    XCrash.init(this)
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  override fun onCreate() {
    super<Application>.onCreate()

    // init logger
    Napier.base(DebugAntilog())
    Napier.d("DimoApp.onCreate")

    // init di
    startKoin {
      androidLogger()
      androidContext(this@DimoApp)

      modules(
        appModules() +
          module {
            single { this@DimoApp.applicationContext }
          },
      )
    }

    CoreService.start(applicationContext)

    ProcessLifecycleOwner.get().lifecycle.addObserver(this)

    messageProcessor = PackedMessageProcessor()
    applicationScope.launch {
      messageProcessor.start()
    }

    // init dji msdk
    CoroutineScope(Dispatchers.Main).launch {
      delay(3000)
      val callback: DjiCallback by lazy { GlobalContext.get().get() }
      SDKManager
        .getInstance()
        .init(this@DimoApp, callback)
    }

    val messageHandler: MessageHandler by lazy { GlobalContext.get().get() }

    applicationScope.launch {
      messageHandler.handle()
    }

    val viewModel: AppViewModel = GlobalContext.get().get()

    // mock
    applicationScope.launch {
      mock(viewModel)
    }

    applicationScope.launch {
      val outStream = GlobalContext.get().get<MutableSharedFlow<MessageContent>>(named("out"))
      outStream.collect {
        log("!!!outstream", "hex: ${it.encode().fmtHex()}")
      }
    }

    // FIXME
    // board <-> connector(tcp client) <-> processor(hb, pack) <-slice/combine-> terminal
    applicationScope.launch mock@{
      val mockBoardToTerminalStream = MutableSharedFlow<MessageContent>()
      val mockTerminalToBoardStream = MutableSharedFlow<MessageContent>()
      val mockProcessorToTerminalStream = MutableSharedFlow<PackedMessage>()

      launch {
        if (true) return@launch
        // mock agent connector
        // mockDemonstrator <-> gammaConnector <-> mockProcessor
        GammaConnector(
          host = "localhost",
          toTerminalStream = mockBoardToTerminalStream,
          fromTerminalStream = mockTerminalToBoardStream,
          deviceStream = GlobalContext.get().get(named("device")),
          boardStream = GlobalContext.get().get<MutableStateFlow<Board>>(named("board")),
        ).start()
      }

      val outStream = GlobalContext.get().get<MutableSharedFlow<MessageContent>>(named("out"))
      val packedOutStream =
        outStream
          .flatMapConcat {
            PackedMessage
              .pack(
                content = it,
                device = Device.None,
                srcMountableType = MountableType.Terminal,
                dstMountableType = MountableType.Gamma,
              ).slice(MAX_LEN__MSG_CONTENT)
              .asFlow()
          }.shareIn(applicationScope, started = SharingStarted.Lazily, replay = 0)

      launch {
        if (true) return@launch
        // receive from gammaConnector and send to inStream
        MessageProcessor(
          boardToProcessorStream = mockBoardToTerminalStream,
          processorToBoardStream = mockTerminalToBoardStream,
          processorToTerminalStream = mockProcessorToTerminalStream,
          terminalToProcessorStream = packedOutStream,
          deviceStream = MutableStateFlow(Device.None),
          locationStream = MutableStateFlow(Location.None),
          mountableType = MountableType.Gamma,
          licenseStream = MutableStateFlow(License(MAC_DUMMY)),
          updateLicense = { _ -> true },
          name = "mockProcessor",
        ).start()
      }

      // like agent -> dji -> in, omitting the dji part
      val inStream = GlobalContext.get().get<MutableSharedFlow<PackedMessage>>(named("in"))
      launch {
        mockProcessorToTerminalStream
          .map { it.slice(MAX_LEN__MSG_CONTENT) }
          .flatMapConcat { slices ->
            flow {
              for (slice in slices) {
                emit(slice)
                delay(5)
              }
            }
          }
          .collect {
            log("mock process to terminal", "hex: ${it.encode().fmtHex()}")
            inStream.emit(it.apply { raw = it.content.encode() })
          }
      }
    }
    // ^^^ mock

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
                    Napier.v("url: ${defaults.updater.endpoint}/download/$fileName")
                    client
                      .prepareGet("${defaults.updater.endpoint}/download/${fileName.encodeURLPath()}")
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
                  GlobalContext.get().get<EventManager>().post(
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

    val prefsStream: StateFlow<UserPreferences> by lazy { GlobalContext.get().get(named("prefs")) }
    val database: Database by lazy { GlobalContext.get().get() }
    when (prefsStream.value.security.vacuumMode) {
      UserPreferences.VacuumMode.KeepSubjects -> database.functionalQueries.vacuumData()
      UserPreferences.VacuumMode.All -> database.functionalQueries.vacuumDataExceptSubjects()
      UserPreferences.VacuumMode.None -> {}
    }
  }
}
