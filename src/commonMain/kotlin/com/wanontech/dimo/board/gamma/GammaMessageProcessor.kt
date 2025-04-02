package com.wanontech.dimo.board.gamma

import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.module.gamma.BoardToControlMessage
import com.wanontech.dimo.module.gamma.ctl.HeartbeatResponse
import com.wanontech.dimo.module.gamma.enb.HeartbeatMessage
import com.wanontech.helper.log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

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
    CoroutineScope(Dispatchers.Default).launch {
      log(LM_GAMMA_PROC_INIT, "Handling board changing")
      boardStream
        .scan<Board, Board>(Board.BoardDummy) { previous, current ->
          if ((previous == Board.BoardGamma.Standby || previous == Board.BoardDummy || !previous.active) &&
            (current.type == MountableType.Gamma && current.active)
          ) {
            current as Board.BoardGamma

            // first active, do something
            // TODO
          }
          current
        }.collect {}
    }
  }

  suspend fun processMessage(msg: BoardToControlMessage) {
    val currentBoard = boardStream.value as? Board.BoardGamma ?: Board.BoardGamma.Standby
    when (msg) {
      is HeartbeatMessage -> {
        boardStream.emit(
          currentBoard.copy(),
        )

        outStream.emit(HeartbeatResponse())
      }

      else -> {
        TODO()
      }
    }
  }
}
