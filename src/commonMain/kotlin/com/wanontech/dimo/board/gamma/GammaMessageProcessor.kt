package com.wanontech.dimo.board.gamma

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.board.gamma.ctl.HeartbeatResponse
import com.wanontech.dimo.board.gamma.enb.HeartbeatMessage
import com.wanontech.dimo.board.gamma.enb.ReportUeInfoMessage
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
    msg: BoardToControlMessage,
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

//        outStream.emit(HeartbeatResponse())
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
//                  earfcn = currentBoard.cellStates[msg.cellId], //FIXME get config from configs
                ),
              ),
          )
        db.metricQueries.insert(metric.saveable())
        metricStream.value = metric
      }

      else -> {
        TODO()
      }
    }
  }
}
