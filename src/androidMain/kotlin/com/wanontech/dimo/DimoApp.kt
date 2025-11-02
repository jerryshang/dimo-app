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
import kotlin.time.ExperimentalTime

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

  @OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
  override fun onCreate() {
    super<Application>.onCreate()

    // init logger first (needed for exception handler)
    Napier.base(DebugAntilog())
    Napier.d("DimoApp.onCreate")

    // Set up global exception handler to catch DJI SDK crashes on background threads
    // This must be set AFTER logger init but BEFORE DJI SDK init
    val defaultHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
      try {
        // Check if this is a DJI-related crash
        val stackTrace = throwable.stackTraceToString()
        val isDjiRelated = stackTrace.contains("dji.") ||
                          stackTrace.contains("DJI") ||
                          thread.name.contains("DJI", ignoreCase = true)

        if (isDjiRelated) {
          Napier.e("Caught DJI SDK crash on thread '${thread.name}': ${throwable.message}", throwable)

          // Try to post error message to EventManager if it's initialized
          try {
            if (GlobalContext.getOrNull() != null) {
              GlobalContext.get().get<EventManager>().post(
                level = Level.Error,
                message = "DJI SDK crashed: ${throwable.javaClass.simpleName}. App will continue in mock mode.",
              )
            }
          } catch (e: Exception) {
            Napier.e("Failed to post DJI error to EventManager: ${e.message}")
          }

          // Don't crash the app for DJI SDK errors - just log and continue
          Napier.w("Suppressed DJI SDK crash to keep app running in mock mode")
          return@setDefaultUncaughtExceptionHandler
        }
      } catch (e: Exception) {
        Napier.e("Error in uncaught exception handler: ${e.message}", e)
      }

      // For non-DJI exceptions, use the default handler (which will crash the app)
      defaultHandler?.uncaughtException(thread, throwable)
    }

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

    // init dji msdk - fully isolated to prevent crashes
    CoroutineScope(Dispatchers.Main).launch {
      delay(3000)

      var djiInitialized = false

      try {
        // Ensure external cache directory exists to prevent DJI SDK crash on Android 16
        // DJI SDK's internal logging requires getExternalCacheDir() to not return null
        try {
          // Check if external storage is available
          val externalStorageState = Environment.getExternalStorageState()
          val isExternalStorageAvailable = Environment.MEDIA_MOUNTED == externalStorageState ||
            Environment.MEDIA_MOUNTED_READ_ONLY == externalStorageState

          Napier.i("External storage state: $externalStorageState, available: $isExternalStorageAvailable")

          val externalCacheDir = applicationContext.externalCacheDir
          if (externalCacheDir == null) {
            Napier.w("External cache directory is null (Android 16 scoped storage), using internal cache for DJI SDK")
            // On Android 16 with scoped storage, external cache might be restricted
            // Ensure internal cache directory exists as fallback
            val internalCache = applicationContext.cacheDir
            if (!internalCache.exists()) {
              internalCache.mkdirs()
            }
            Napier.i("Using internal cache directory: ${internalCache.absolutePath}")
          } else {
            // Ensure external cache directory exists
            if (!externalCacheDir.exists()) {
              val created = externalCacheDir.mkdirs()
              Napier.i("Created external cache directory: ${externalCacheDir.absolutePath}, success: $created")
            } else {
              Napier.i("External cache directory already exists: ${externalCacheDir.absolutePath}")
            }
          }
        } catch (e: Exception) {
          Napier.e("Failed to setup cache directory for DJI SDK: ${e.message}", e)
        }

        // Attempt DJI SDK initialization
        val callback: DjiCallback by lazy { GlobalContext.get().get() }
        Napier.i("Attempting DJI SDK initialization...")
        SDKManager
          .getInstance()
          .init(this@DimoApp, callback)

        djiInitialized = true
        Napier.i("DJI SDK initialization call completed successfully")

      } catch (e: UnsatisfiedLinkError) {
        Napier.e("DJI SDK native library error: ${e.message}", e)
        GlobalContext.get().get<EventManager>().post(
          level = Level.Error,
          message = "DJI SDK initialization failed: Native library error. App will continue in mock mode.",
        )
      } catch (e: NoClassDefFoundError) {
        Napier.e("DJI SDK class not found: ${e.message}", e)
        GlobalContext.get().get<EventManager>().post(
          level = Level.Error,
          message = "DJI SDK initialization failed: SDK classes not found. App will continue in mock mode.",
        )
      } catch (e: NullPointerException) {
        Napier.e("DJI SDK null pointer exception (likely Android 16 compatibility issue): ${e.message}", e)
        GlobalContext.get().get<EventManager>().post(
          level = Level.Error,
          message = "DJI SDK initialization failed: Android 16 compatibility issue. App will continue in mock mode.",
        )
      } catch (e: Exception) {
        Napier.e("DJI SDK initialization failed: ${e.message}", e)
        GlobalContext.get().get<EventManager>().post(
          level = Level.Error,
          message = "DJI SDK initialization failed: ${e.javaClass.simpleName}. App will continue in mock mode.",
        )
      } catch (e: Throwable) {
        // Catch any other errors including runtime errors
        Napier.e("DJI SDK fatal error: ${e.message}", e)
        GlobalContext.get().get<EventManager>().post(
          level = Level.Error,
          message = "DJI SDK fatal error. App will continue in mock mode.",
        )
      }

      if (!djiInitialized) {
        Napier.w("DJI SDK is not available. The app will operate in mock mode only.")
      }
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

    // FIXME
    // board <-> connector(tcp client) <-> processor(hb, pack) <-slice/combine-> terminal
    applicationScope.launch mock@{
      val mockBoardToTerminalStream = MutableSharedFlow<MessageContent>()
      val mockTerminalToBoardStream = MutableSharedFlow<MessageContent>()
      val mockProcessorToTerminalStream = MutableSharedFlow<PackedMessage>()
      val mockDeviceStream = MutableStateFlow(Device.None)
      val mockBoardStream = MutableStateFlow<Board>(Board.BoardDummy)

      launch {
//        if (true) return@launch
        // mock agent connector
        // mockDemonstrator <-> gammaConnector <-> mockProcessor
        GammaConnector(
          host = "localhost",
          toTerminalStream = mockBoardToTerminalStream,
          fromTerminalStream = mockTerminalToBoardStream,
          deviceStream = mockDeviceStream,
          boardStream = mockBoardStream,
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
//        if (true) return@launch
        // receive from gammaConnector and send to inStream
        MessageProcessor(
          boardToProcessorStream = mockBoardToTerminalStream,
          processorToBoardStream = mockTerminalToBoardStream,
          processorToTerminalStream = mockProcessorToTerminalStream,
          terminalToProcessorStream = packedOutStream,
          deviceStream = mockDeviceStream,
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
          }.collect {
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
