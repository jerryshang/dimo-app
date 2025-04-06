package com.wanontech.dimo.board.gamma

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.board.gamma.brd.BoardToTerminalMessage
import com.wanontech.dimo.board.gamma.brd.CfgNbAck
import com.wanontech.dimo.board.gamma.brd.CfgNbLteAck
import com.wanontech.dimo.board.gamma.brd.HeartbeatMessage
import com.wanontech.dimo.board.gamma.brd.QueryVersionAck
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoLteMessage
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoMessage
import com.wanontech.dimo.board.gamma.brd.SetGpioModeAck
import com.wanontech.dimo.board.gamma.brd.SetTxPowerOffsetAck
import com.wanontech.dimo.board.gamma.brd.StartCatchAck
import com.wanontech.dimo.board.gamma.brd.StartCatchLteAck
import com.wanontech.dimo.board.gamma.brd.StartTraceAck
import com.wanontech.dimo.board.gamma.brd.StartTraceLteAck
import com.wanontech.dimo.board.gamma.brd.StopCatchAck
import com.wanontech.dimo.board.gamma.brd.StopCatchLteAck
import com.wanontech.dimo.board.gamma.brd.StopTraceAck
import com.wanontech.dimo.board.gamma.brd.StopTraceLteAck
import com.wanontech.dimo.board.gamma.brd.UnknownBoardMessage
import com.wanontech.dimo.board.gamma.trm.HeartbeatResponse
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.jsonSerde
import com.wanontech.helper.id
import com.wanontech.helper.log
import com.wanontech.helper.tickerFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named
import kotlin.time.Duration.Companion.seconds

const val LM_GAMMA_PROC_INIT = "gprc.    init"
const val LM_GAMMA_PROC_PROCESS = "gprc. process"

class GammaMessageProcessor : KoinComponent {
  private val eventManager by inject<EventManager>()
  val viewModel: AppViewModel by inject()
  private val db: Database by inject()
  private val prefs: StateFlow<UserPreferences> by inject(named("prefs"))
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState> by inject()
  private val outStream: MutableSharedFlow<MessageContent> by inject(named("out"))
  private val deviceStream: MutableStateFlow<Device> by inject(named("device"))
  private val boardStream: MutableStateFlow<Board> by inject(named("board"))
  private val missionStream: MutableStateFlow<Mission> by inject(named("mission"))
  private val subjectsStream: StateFlow<List<Subject>> by inject(named("subjects"))
  private val metricStream: MutableStateFlow<Metric> by inject(named("metric"))

  init {
    CoroutineScope(Dispatchers.IO).launch {
      log(LM_GAMMA_PROC_INIT, "Handling gamma board changing")
      boardStream
        .scan<Board, Board>(Board.BoardDummy) { previous, current ->
          if ((previous == BoardGamma.Standby || previous == Board.BoardDummy || !previous.active) &&
            (current.type == MountableType.Gamma && current.active)
          ) {
            current as BoardGamma

            // first active, do something
            // TODO
          }
          current
        }.collect {}
    }

    CoroutineScope(Dispatchers.IO).launch {
      tickerFlow(period = 5.seconds)
        .onEach {
          if (boardStream.value.active) {
            outStream.emit(
              HeartbeatResponse(),
            )
          }
        }.collect()
    }
  }

  suspend fun processMessage(
    msg: BoardToTerminalMessage,
    pack: MessagePack = MessagePack.GammaToTerminal,
  ) {
    val currentBoard = boardStream.value as? BoardGamma ?: BoardGamma.Standby
    when (msg) {
      is HeartbeatMessage -> {
        log(LM_GAMMA_PROC_PROCESS, "got heartbeat")
        boardStream.emit(
          currentBoard.copy(
            active = true,
            lastSeen = Clock.System.now(),
            cellStates = msg.cellStates,
          ),
        )
      }

      is ReportUeInfoMessage -> {
        log(LM_GAMMA_PROC_PROCESS, "got reportUeInfo")
        val metric =
          Metric(
            id = id(),
            missionId = missionStream.value.id,
            t = Clock.System.now(),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            olc =
              OpenLocationCode.encode(
                pack.latitude.toDouble(),
                pack.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ein = msg.ue.imsi,
            ssi = msg.rssi / 100.0f,
            deviceId = deviceStream.value.id,
            boardExt =
              jsonSerde.encodeToString(
                ModuleExt(
                  type = MountableType.Gamma,
                  earfcn = currentBoard.cellConfigs[msg.cellId].channels[0].arfcn,
                ),
              ),
          )
        db.metricQueries.insert(metric.saveable())
        metricStream.value = metric
      }

      is ReportUeInfoLteMessage -> {
        log(LM_GAMMA_PROC_PROCESS, "got reportUeLteInfo")
        val metric =
          Metric(
            id = id(),
            missionId = missionStream.value.id,
            t = Clock.System.now(),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            olc =
              OpenLocationCode.encode(
                pack.latitude.toDouble(),
                pack.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ein = msg.ue.imsi,
            ssi = msg.rssi / 100.0f,
            deviceId = deviceStream.value.id,
            boardExt =
              jsonSerde.encodeToString(
                ModuleExt(
                  type = MountableType.Gamma,
                  earfcn = currentBoard.cellConfigs[msg.cellId].channels[0].arfcn,
                ),
              ),
          )
        db.metricQueries.insert(metric.saveable())
        metricStream.value = metric
      }

      is QueryVersionAck -> eventManager.notify(message = "version info: $msg")
      is CfgNbAck -> eventManager.notify(message = "config cell ${msg.cellId}, success: ${msg.result}")
      is CfgNbLteAck -> eventManager.notify(message = "config cell ${msg.cellId}, success: ${msg.result}")
      is SetGpioModeAck -> eventManager.notify(message = "set gpio mode, success: ${msg.result}")
      is SetTxPowerOffsetAck -> eventManager.notify(message = "set tx power att cell ${msg.cellId}, success: ${msg.result}")
      is StartCatchAck -> eventManager.notify(message = "start catch mode of cell ${msg.cellId}, success: ${msg.result}")
      is StartCatchLteAck -> eventManager.notify(message = "start lte catch mode of cell ${msg.cellId}, success: ${msg.result}")
      is StartTraceAck -> eventManager.notify(message = "start trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is StartTraceLteAck -> eventManager.notify(message = "start lte trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopCatchAck -> eventManager.notify(message = "stop catch mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopCatchLteAck -> eventManager.notify(message = "stop lte catch mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopTraceAck -> eventManager.notify(message = "stop trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopTraceLteAck -> eventManager.notify(message = "start lte trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is UnknownBoardMessage -> TODO()
    }
  }
}
