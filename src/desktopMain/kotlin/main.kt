@file:Suppress("ktlint:standard:filename")

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.wanontech.dimo.APP_TITLE
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.board.Connector
import com.wanontech.dimo.board.Connector.Companion.DummyConnector
import com.wanontech.dimo.board.DirectMessageProcessor
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.board.alpha.AlphaConnector
import com.wanontech.dimo.board.beta.BetaConnector
import com.wanontech.dimo.board.gamma.GAMMA_DEFAULT_HOST
import com.wanontech.dimo.board.gamma.GammaConnector
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.di.appModules
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.mock.mock
import com.wanontech.dimo.ui.App
import com.wanontech.dimo.ui.map.MapViewModel
import io.github.aakira.napier.DebugAntilog
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.koin.compose.KoinContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.qualifier.named
import java.util.Locale

fun main() =
  application {
    println(">>> application start")
    Locale.setDefault(Locale("zh", "CN"))

    Napier.base(DebugAntilog())

    startKoin {
      modules(appModules())
    }

    val applicationScope = CoroutineScope(SupervisorJob())

    val inStream = GlobalContext.get().get<MutableSharedFlow<MessageContent>>(named("in"))
    val terminalLocationStream: MutableStateFlow<Location> = MutableStateFlow(Location.None)
    val boardConnectorStream: MutableStateFlow<MountableType> =
      MutableStateFlow(MountableType.Gamma)

    val viewModel: AppViewModel = GlobalContext.get().get()

    val messageProcessor = DirectMessageProcessor()
    val messageProcessorScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    messageProcessorScope.launch {
      messageProcessor.start()
    }

    val outStream = GlobalContext.get().get<MutableSharedFlow<MessageContent>>(named("out"))
    val rawOutStream = GlobalContext.get().get<MutableSharedFlow<ByteArray>>(named("rawOut"))
    val boardStream = GlobalContext.get().get<MutableStateFlow<Board>>(named("board"))
    val boardConfigStream =
      GlobalContext.get().get<MutableStateFlow<BoardConfig>>(named("boardConfig"))

    var connector: Connector? = null

    applicationScope.launch {
      boardConnectorStream
        .combine(boardConfigStream) { type, cfg ->
          Pair(type, cfg.mockMode)
        }.collect { (type, mode) ->
          connector?.stop()
          connector = null

          connector =
            when (type) {
              MountableType.Alpha, MountableType.Tdd, MountableType.Fdd -> {
                AlphaConnector(
                  inStream = inStream,
                  outStream = outStream,
                  deviceStream = GlobalContext.get().get(named("device")),
                  boardStream = boardStream,
                  rawOutStream = rawOutStream,
                )
              }

              MountableType.Beta ->
                BetaConnector(
                  inStream = inStream,
                  outStream = outStream,
                  deviceStream = GlobalContext.get().get(named("device")),
                  boardStream = boardStream,
                )

              MountableType.Gamma ->
                GammaConnector(
                  host = if (mode == MockMode.Demonstration) "localhost" else GAMMA_DEFAULT_HOST,
                  toTerminalStream = inStream,
                  fromTerminalStream = outStream,
                  deviceStream = GlobalContext.get().get(named("device")),
                  boardStream = boardStream,
                )

              else -> DummyConnector
            }
          boardStream.emit(Board.template(type))
          connector?.let {
            launch {
              it.start()
            }
          }
        }
    }

    // simulation
    applicationScope.launch {
      mock(viewModel)
    }

    val database: Database = GlobalContext.get().get()
    val prefsStream: StateFlow<UserPreferences> = GlobalContext.get().get(named("prefs"))
    KoinContext {
      Window(
        onCloseRequest = {
          try {
            // Stop the connector to prevent resource leaks
            runBlocking {
              connector?.stop()
            }
            connector = null

            // Cancel the message processor coroutine scope
            messageProcessorScope.cancel()

            // Clean up database based on vacuum mode
            when (prefsStream.value.security.vacuumMode) {
              UserPreferences.VacuumMode.KeepSubjects -> database.functionalQueries.vacuumData()
              UserPreferences.VacuumMode.All -> database.functionalQueries.vacuumDataExceptSubjects()
              UserPreferences.VacuumMode.None -> {}
            }

            // Cancel all coroutines in the application scope
            applicationScope.cancel()
          } catch (e: Exception) {
            Napier.e("Error during application shutdown", e)
          } finally {
            exitApplication()
          }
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
                vm = viewModel,
              )
            },
          setBoardType = {
            applicationScope.launch {
              boardConnectorStream.emit(it)
              boardStream.emit(Board.template(it))
            }
          },
        )
      }
    }
  }
