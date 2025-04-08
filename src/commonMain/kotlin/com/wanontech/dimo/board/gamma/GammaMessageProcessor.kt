package com.wanontech.dimo.board.gamma

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.FunctionMode
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.gamma.brd.BoardToTerminalMessage
import com.wanontech.dimo.board.gamma.brd.CfgNbAck
import com.wanontech.dimo.board.gamma.brd.CfgNbLteAck
import com.wanontech.dimo.board.gamma.brd.GetCellCfgAck
import com.wanontech.dimo.board.gamma.brd.GetCellCfgSimpleAck
import com.wanontech.dimo.board.gamma.brd.HeartbeatMessage
import com.wanontech.dimo.board.gamma.brd.QueryVersionAck
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoLteMessage
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoMessage
import com.wanontech.dimo.board.gamma.brd.SetGpioModeAck
import com.wanontech.dimo.board.gamma.brd.SetTimeAck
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
import com.wanontech.dimo.board.gamma.trm.CfgNbCmd
import com.wanontech.dimo.board.gamma.trm.CfgNbLteCmd
import com.wanontech.dimo.board.gamma.trm.HeartbeatResponse
import com.wanontech.dimo.board.gamma.trm.SetGpioModeCmd
import com.wanontech.dimo.board.gamma.trm.SetTimeCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceLteCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceLteCmd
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
import com.wanontech.dimo.jsonSerde
import com.wanontech.helper.id
import com.wanontech.helper.log
import com.wanontech.helper.tickerFlow
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.serialization.encodeToString
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named
import kotlin.time.Duration.Companion.seconds

const val LM_GAMMA_PROC_INIT = "GPcs.    init"
const val LM_GAMMA_PROC_PROCESS = "GPcs. process"

class GammaMessageProcessor : KoinComponent {
  val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private val eventManager by inject<EventManager>()
  private val viewModel: AppViewModel by inject()
  private val db: Database by inject()
  private val prefs: StateFlow<UserPreferences> by inject(named("prefs"))
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState> by inject()
  private val outStream: MutableSharedFlow<MessageContent> by inject(named("out"))
  private val deviceStream: MutableStateFlow<Device> by inject(named("device"))
  private val boardStream: MutableStateFlow<Board> by inject(named("board"))
  private val missionStream: MutableStateFlow<Mission> by inject(named("mission"))
  private val activeEinsStream: StateFlow<List<String>> by inject(named("activeEins"))
  private val metricStream: MutableStateFlow<Metric> by inject(named("metric"))

  private val interval = 10_000L
  private var cfgJob: Job? = null

  init {
    // handle board online
    coroutineScope.launch {
      log(LM_GAMMA_PROC_INIT, "Handling gamma board changing")
      boardStream
        .scan<Board, Board>(Board.BoardDummy) { previous, current ->
          if ((previous == BoardGamma.Standby || previous == Board.BoardDummy || !previous.active) &&
            (current.type == MountableType.Gamma && current.active)
          ) {
            current as BoardGamma

            // set time when connected
            // if lost and reconnected, will cause error
            outStream.emit(SetTimeCmd(Clock.System.now()))
          }
          current
        }.collect {}
    }

    // heartbeat to board, every 5 seconds
    coroutineScope.launch {
      tickerFlow(period = 5.seconds)
        .onEach {
          if (boardStream.value.active) {
            outStream.emit(
              HeartbeatResponse(),
            )
          }
        }.collect()
    }

    // handle subjects change
    coroutineScope.launch {
      viewModel.activeSubjects
        .map { subjects -> subjects.map { it.ein } }
        .distinctUntilChanged()
        .scan<List<String>, List<String>>(
          emptyList(),
        ) { previous, current ->
          (boardStream.value as? BoardGamma)?.let { board ->
            if (!board.active || board.rfStatus != RfStatus.On) return@scan current

            if (previous.isEmpty() && current.isNotEmpty() && board.funcMode == FunctionMode.Capture) {
              stopCatch()
              startTrace()
            } else if (previous.isNotEmpty() && current.isEmpty() && board.funcMode == FunctionMode.Trace) {
              stopTrace()
              startCatch()
            }
          }
          current
        }.collect()
    }

    // handle cell configs change
    coroutineScope.launch {
      boardStream
        .map { it as? BoardGamma }
        .filterNotNull()
        .filter { it.active && it.rfStatus == RfStatus.On }
        .map { it.cellConfigs }
        .distinctUntilChanged()
        .collect {
          println("config by cell configs")
          cfgNb()
        }
    }
  }

  private suspend fun updateBoard(
    rfStatus: RfStatus = RfStatus.Unspecified,
    funcMode: FunctionMode = FunctionMode.Unspecified,
  ) {
    (boardStream.value as? BoardGamma)?.let { board ->
      boardStream.emit(
        board.copy(
          rfStatus = if (rfStatus == RfStatus.Unspecified) board.rfStatus else rfStatus,
          funcMode = if (funcMode == FunctionMode.Unspecified) board.funcMode else funcMode,
        ),
      )
    }
  }

  private suspend fun periodicEmit(vararg messages: MessageContent) {
    messages.forEach {
      delay(50)
      outStream.emit(it)
    }
  }

  private suspend fun stopCatch() {
    periodicEmit(
      StopCatchCmd(cellId = 0, keepCfg = false),
      StopCatchLteCmd(cellId = 1, keepCfg = false),
      StopCatchCmd(cellId = 2, keepCfg = false),
      StopCatchLteCmd(cellId = 3, keepCfg = false),
    )

    updateBoard(funcMode = FunctionMode.Unspecified)
  }

  private suspend fun stopTrace() {
    periodicEmit(
      StopTraceCmd(cellId = 0),
      StopTraceLteCmd(cellId = 1),
      StopTraceCmd(cellId = 2),
      StopTraceLteCmd(cellId = 3),
    )

    updateBoard(funcMode = FunctionMode.Unspecified)
  }

  private suspend fun startCatch() {
    val ueIds = activeEinsStream.value.map { UeId(imsi = it, guti = "0") }
    // 各小区启动定位
    periodicEmit(
      StartTraceCmd(cellId = 0, ueIds = ueIds),
      StartTraceLteCmd(cellId = 1, ueIds = ueIds),
      StartTraceCmd(cellId = 2, ueIds = ueIds),
      StartTraceLteCmd(cellId = 3, ueIds = ueIds),
    )

    updateBoard(funcMode = FunctionMode.Capture)
  }

  private suspend fun startTrace() {
    periodicEmit(
      StartCatchCmd.template.copy(cellId = 0),
      StartCatchLteCmd.template.copy(cellId = 1),
      StartCatchCmd.template.copy(cellId = 2),
      StartCatchLteCmd.template.copy(cellId = 3),
    )

    updateBoard(funcMode = FunctionMode.Trace)
  }

  private fun cfgNb() {
    cfgJob?.cancel()

    println("config nb")
    cfgJob =
      coroutineScope.launch {
        (boardStream.value as? BoardGamma)?.let { board ->
          listOf(0, 2).forEach { cellId ->
            delay(50)
            launch {
              println("config cell $cellId")
              val cellConfig = board.cellConfigs[cellId]
              val channels = board.cellConfigs[cellId].channels
              if (channels.size == 1) {
                outStream.emit(
                  CfgNbCmd.template.copy(
                    cellId = cellId,
                    mnc = cellConfig.mnc ?: 0,
                    arfcnDl = channels[0].arfcn,
                  ),
                )
              } else {
                while (isActive) {
                  for (channel in channels) {
                    outStream.emit(
                      CfgNbCmd.template.copy(
                        cellId = cellId,
                        mnc = cellConfig.mnc ?: 0,
                        arfcnDl = channel.arfcn,
                      ),
                    )
                    delay(interval)
                  }
                }
              }
            }
          }

          listOf(1, 3).forEach { cellId ->
            delay(50)
            launch {
              println("config cell $cellId")
              val cellConfig = board.cellConfigs[cellId]
              val channels = board.cellConfigs[cellId].channels
              if (channels.size == 1) {
                outStream.emit(
                  CfgNbLteCmd.template.copy(
                    cellId = cellId,
                    mnc = cellConfig.mnc ?: 0,
                    arfcnDl = channels[0].arfcn,
                  ),
                )
              } else {
                while (isActive) {
                  for (channel in channels) {
                    outStream.emit(
                      CfgNbLteCmd.template.copy(
                        cellId = cellId,
                        mnc = cellConfig.mnc ?: 0,
                        arfcnDl = channel.arfcn,
                      ),
                    )
                    delay(interval)
                  }
                }
              }
            }
          }
        }
      }
  }

  /**
   * 开启功放：依次执行
   * - PA待机、
   * - 配置频点、
   * - （配置衰减）、
   * - 启动PA
   * - 根据黑名单情况
   *   - 启动定位
   *   - 或侦码
   */
  suspend fun startRf() {
    // 开启功放为接收状态
    outStream.emit(SetGpioModeCmd.init)
    (boardStream.value as? BoardGamma)?.let {
      // 配置频点参数
//      println("config by start rf")
//      cfgNb()
      // the config will triggered by configs handlers
      // TODO check it

      // delay 0.5 sec for cfg job starts? not sure if needed
      delay(1000)
      // 配置功率衰减
      // outStream.emit(SetTxPowerOffsetCmd(cellId = 0, arfcn = 0, txAtten = 0))

      if (activeEinsStream.value.isEmpty()) {
        startCatch()
      } else {
        startTrace()
      }
    }
    outStream.emit(SetGpioModeCmd.on)
    updateBoard(rfStatus = RfStatus.On)
  }

  /**
   * 关闭功放：执行关闭PA，根据当前运行模式关闭定位或侦码
   */
  suspend fun stopRf() {
    cfgJob?.cancel()

    // 配置关闭 PA
    outStream.emit(SetGpioModeCmd.off)
    updateBoard(rfStatus = RfStatus.Off)
    // 结束侦码/定位
    (boardStream.value as? BoardGamma)?.let {
      when (it.funcMode) {
        FunctionMode.Capture -> stopCatch()
        FunctionMode.Trace -> stopTrace()
        else -> {}
      }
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
      is GetCellCfgAck -> {
        eventManager.notify(message = "got cell cfg")
        if (msg is GetCellCfgSimpleAck) {
          boardStream.emit(
            currentBoard.copy(
              cellStates =
                currentBoard.cellStates.mapIndexed { idx, cellState ->
                  if (idx == msg.cellId) {
                    cellState.copy(arfcn = msg.arfcnDl)
                  } else {
                    cellState
                  }
                },
            ),
          )
        } else {
          TODO()
        }
      }

      is CfgNbAck -> eventManager.notify(message = "config cell ${msg.cellId}, success: ${msg.result}")
      is CfgNbLteAck -> eventManager.notify(message = "config cell ${msg.cellId}, success: ${msg.result}")
      is SetGpioModeAck -> eventManager.notify(message = "set gpio mode, success: ${msg.result}")
      is SetTxPowerOffsetAck -> eventManager.notify(message = "set tx power att cell ${msg.cellId}, success: ${msg.result}")
      is StartCatchAck -> {
        log(LM_GAMMA_PROC_PROCESS, "start catch mode of cell ${msg.cellId}, success: ${msg.result}")
        eventManager.post(message = "start catch mode of cell ${msg.cellId}, success: ${msg.result}")
      }

      is StartCatchLteAck -> {
        log(
          LM_GAMMA_PROC_PROCESS,
          "start lte catch mode of cell ${msg.cellId}, success: ${msg.result}",
        )
        eventManager.post(message = "start lte catch mode of cell ${msg.cellId}, success: ${msg.result}")
      }

      is StartTraceAck -> eventManager.post(message = "start trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is StartTraceLteAck -> eventManager.post(message = "start lte trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopCatchAck -> eventManager.post(message = "stop catch mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopCatchLteAck -> eventManager.post(message = "stop lte catch mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopTraceAck -> eventManager.post(message = "stop trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is StopTraceLteAck -> eventManager.post(message = "start lte trace mode of cell ${msg.cellId}, success: ${msg.result}")
      is SetTimeAck -> eventManager.post(message = "set time ack")
      is UnknownBoardMessage -> TODO()
    }
  }
}
