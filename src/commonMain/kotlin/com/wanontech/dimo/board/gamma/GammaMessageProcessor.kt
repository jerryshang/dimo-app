package com.wanontech.dimo.board.gamma

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.Event
import com.wanontech.dimo.Event.Level
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.Band
import com.wanontech.dimo.board.ExtraServiceState
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.board.NeighborCell
import com.wanontech.dimo.board.RfStatus
import com.wanontech.dimo.board.arfcnBase
import com.wanontech.dimo.board.arfcnsCmCb
import com.wanontech.dimo.board.arfcnsCuCt
import com.wanontech.dimo.board.gamma.brd.BoardToTerminalMessage
import com.wanontech.dimo.board.gamma.brd.CfgNbAck
import com.wanontech.dimo.board.gamma.brd.CfgNbLteAck
import com.wanontech.dimo.board.gamma.brd.FreqScanReport
import com.wanontech.dimo.board.gamma.brd.GetCellCfgAck
import com.wanontech.dimo.board.gamma.brd.GetCellCfgSimpleAck
import com.wanontech.dimo.board.gamma.brd.HeartbeatMessage
import com.wanontech.dimo.board.gamma.brd.QueryVersionAck
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoLteMessage
import com.wanontech.dimo.board.gamma.brd.ReportUeInfoMessage
import com.wanontech.dimo.board.gamma.brd.SetBlackUeListAck
import com.wanontech.dimo.board.gamma.brd.SetBlackUeListLteAck
import com.wanontech.dimo.board.gamma.brd.SetGpioModeAck
import com.wanontech.dimo.board.gamma.brd.SetTimeAck
import com.wanontech.dimo.board.gamma.brd.SetTxPowerOffsetAck
import com.wanontech.dimo.board.gamma.brd.StartCatchAck
import com.wanontech.dimo.board.gamma.brd.StartCatchLteAck
import com.wanontech.dimo.board.gamma.brd.StartTraceAck
import com.wanontech.dimo.board.gamma.brd.StartTraceLteAck
import com.wanontech.dimo.board.gamma.brd.StopCatchAck
import com.wanontech.dimo.board.gamma.brd.StopCatchLteAck
import com.wanontech.dimo.board.gamma.brd.StopFreqScanAck
import com.wanontech.dimo.board.gamma.brd.StopTraceAck
import com.wanontech.dimo.board.gamma.brd.StopTraceLteAck
import com.wanontech.dimo.board.gamma.brd.UnknownBoardMessage
import com.wanontech.dimo.board.gamma.brd.WriteOpRecordAck
import com.wanontech.dimo.board.gamma.trm.CfgNbCmd
import com.wanontech.dimo.board.gamma.trm.CfgNbLteCmd
import com.wanontech.dimo.board.gamma.trm.HeartbeatResponse
import com.wanontech.dimo.board.gamma.trm.SetGpioModeCmd
import com.wanontech.dimo.board.gamma.trm.SetTimeCmd
import com.wanontech.dimo.board.gamma.trm.SetTxPowerOffsetCmd
import com.wanontech.dimo.board.gamma.trm.StartFreqScanCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceLteCmd
import com.wanontech.dimo.board.gamma.trm.TerminalToBoardMessage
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
import com.wanontech.dimo.domain.ScanState
import com.wanontech.dimo.jsonSerde
import com.wanontech.helper.id
import com.wanontech.helper.log
import com.wanontech.helper.tickerFlow
import fmtHex
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named
import kotlin.random.Random
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime

const val LM_GAMMA_PROC_INIT = "GPcs.    init"
const val LM_GAMMA_PROC_PROCESS = "GPcs. process"
val paModel = PaModel.B97501

@OptIn(ExperimentalTime::class)
class GammaMessageProcessor : KoinComponent {
  val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
  private val eventManager by inject<EventManager>()
  private val viewModel: AppViewModel by inject()
  private val db: Database by inject()
  private val prefs: StateFlow<UserPreferences> by inject(named("prefs"))
  private val outStream: MutableSharedFlow<MessageContent> by inject(named("out"))
  private val deviceStream: MutableStateFlow<Device> by inject(named("device"))
  private val boardStream: MutableStateFlow<Board> by inject(named("board"))
  private val missionStream: MutableStateFlow<Mission> by inject(named("mission"))
  private val activeEinsStream: StateFlow<List<String>> by inject(named("activeEins"))
  private val metricStream: MutableStateFlow<Metric> by inject(named("metric"))

  private val relayStream: MutableSharedFlow<MessageContent> = MutableSharedFlow()
  private var relayService: RelayService? = null
  private val extraStateStream: MutableStateFlow<ExtraServiceState> by inject(named("extraStateStream"))

  private val gammaPrefs =
    prefs.map { it.gammaPrefs }.stateIn(
      scope = coroutineScope,
      started = SharingStarted.Eagerly,
      initialValue = GammaPrefs(),
    )

  private val workModeStream: MutableStateFlow<WorkMode> = MutableStateFlow(WorkMode.Unspecified)
  private val cellConfigStream: StateFlow<List<List<CellConfig>>> =
    boardStream
      .map { it as? BoardGamma }
      .filterNotNull()
      .map {
        it.cellOptions.map { list ->
          list.configs.map { c ->
            CellConfig(
              arfcn = c.arfcn,
              pci = c.pci,
            )
          }
        }
      }.stateIn(scope = coroutineScope, started = SharingStarted.Eagerly, initialValue = listOf())

  private var cfgManager: CellCfgEmitterManager? = null

  private var emitterManagerJob: Job? = null

  private var scannedConfigs: Deferred<List<CellConfig>>? = null

  init {
    coroutineScope.launch {
      gammaPrefs
        .map { Pair(it.relayEnabled, it.relayHost) }
        .combine(boardStream) { p, b -> Triple(p.first, p.second, b.type == MountableType.Gamma) }
        .distinctUntilChanged()
        .collect { (relayEnabled, relayHost, isGamma) ->
          // Stop any existing relay service
          relayService?.stop()
          relayService = null
          extraStateStream.emit(ExtraServiceState(relay = false))

          // Create a new relay service if enabled
          if (relayEnabled && isGamma) {
            log(LM_GAMMA_PROC_INIT, "Starting relay service to $relayHost")
            relayService =
              RelayService(
                scope = coroutineScope,
                relayStream = relayStream,
                outStream = outStream,
                host = relayHost,
                onConnected = {
                  coroutineScope.launch {
                    extraStateStream.emit(
                      ExtraServiceState(relay = it),
                    )
                  }
                },
              ).apply { start() }
          } else {
            log(LM_GAMMA_PROC_INIT, "Relay service disabled")
          }
        }
    }
    // handle board online
    coroutineScope.launch {
      log(LM_GAMMA_PROC_INIT, "Handling gamma board changing")
      boardStream
        .scan<Board, Board>(Board.BoardDummy) { previous, current ->
          if ((previous == BoardGamma.Standby || previous == Board.BoardDummy || !previous.active) &&
            (current.type == MountableType.Gamma && current.active)
          ) {
            current as BoardGamma

            boardStream.emit(current.copy(candidateConfigs = prefs.value.gammaPrefs.candidateConfigs))

            // set time when connected
            // if lost and reconnected, will cause error
            if (!gammaPrefs.value.relayEnabled) {
              outStream.emit(SetTimeCmd(Clock.System.now()))
            }
            eventManager.post(
              level = Level.Debug,
              message = "Gamma is now active.",
              mode = Event.Mode.Silent,
            )
          } else if (previous.active && !current.active && current.type == MountableType.Gamma) {
            eventManager.post(
              level = Event.Level.Info,
              message = "Gamma is now inactive.",
              mode = Event.Mode.Silent,
            )
          }
          current
        }.collect {}
    }

    // heartbeat to board, every 5 seconds
    coroutineScope.launch {
      tickerFlow(period = 5.seconds)
        .onEach {
          if (boardStream.value.active) {
            if (!gammaPrefs.value.relayEnabled) {
              outStream.emit(HeartbeatResponse())
            }
          }
        }.collect()
    }

    var firstEmission = true
    // when rf on or off, start or stop cfg emitters
    coroutineScope.launch {
      boardStream
        .map { it as? BoardGamma }
        .filterNotNull()
        .filter { it.active }
        .map { it.rfStatus == RfStatus.On }
        .distinctUntilChanged()
        .collect { rfOn ->
          cfgManager?.stop() // Stop all jobs in cfgManager
          emitterManagerJob?.cancel()

          if (gammaPrefs.value.relayEnabled) return@collect

          if (rfOn) {
            cfgManager =
              CellCfgEmitterManager(
                scope = coroutineScope,
                workModeStream = workModeStream,
                cellConfigsStream = cellConfigStream,
                onNextCellConfig = ::configCell,
                onNextCellTac = ::updateCellTac,
                gammaPrefs = gammaPrefs.value,
              )
            emitterManagerJob = cfgManager?.start()
          } else {
            if (firstEmission) {
              firstEmission = false
              if (!gammaPrefs.value.resetWhenConnect) return@collect
            }
//             stop each cell's trace/catch
//             but, based on provider's app
//             no need to stop trace/capture, why?
            listOf(0, 2).forEach { cellIdx ->
              sendAndDelay(StopTraceCmd(cellIdx), 100)
              sendAndDelay(StopCatchCmd(cellIdx, false), 100)
            }
            listOf(1, 3).forEach { cellIdx ->
              sendAndDelay(StopTraceLteCmd(cellIdx), 100)
              sendAndDelay(StopCatchLteCmd(cellIdx, false), 100)
            }
//             not working?
            sendAndDelay(SetGpioModeCmd.off)

            // clear arfcn
            boardMutex.withLock {
              (boardStream.value as? BoardGamma)?.let { board ->
                boardStream.emit(
                  board.copy(
                    cellStates =
                      board.cellStates.map { it.copy(arfcn = -1, ready = false) },
                  ),
                )
              }
            }
          }
        }
    }

    // handle subjects change
    coroutineScope.launch {
      viewModel.activeSubjects
        .map { subjects -> subjects.map { it.ein } }
        .distinctUntilChanged()
        .scan<List<String>, List<String>>(
          emptyList(),
        ) { previous, current ->
//          val board = boardStream.value as? BoardGamma
          if (previous.isEmpty() && current.isNotEmpty()) { // && board?.funcMode == FunctionMode.Capture) {
            workModeStream.emit(WorkMode.Trace)
          } else if (previous.isNotEmpty() && current.isEmpty()) { // && board?.funcMode == FunctionMode.Trace) {
            workModeStream.emit(WorkMode.Catch)
          }
          current
        }.collect()
    }

    // when cell ready, do start catch/trace/...
    coroutineScope.launch {
      activeEinsStream
        .combine(
          boardStream
            .map { it as? BoardGamma }
            .filterNotNull()
            .map { it.cellStates },
        ) { eins, cellStates -> Pair(eins, cellStates.map { it.ready }) }
        .distinctUntilChanged()
        .collect { (eins, cellReadies) ->
          if (gammaPrefs.value.relayEnabled) return@collect

          cellReadies.forEachIndexed { cellIdx, ready ->
            if (!ready) return@forEachIndexed
            // stop old mode if ein changes
            // there is some problem to fix
            if (false) {
              if (cellIdx == 0 || cellIdx == 2) {
                sendAndDelay(StopTraceCmd(cellIdx), 100)
                sendAndDelay(StopCatchCmd(cellIdx, false), 100)
              }
              if (cellIdx == 1 || cellIdx == 3) {
                sendAndDelay(StopTraceLteCmd(cellIdx), 100)
                sendAndDelay(StopCatchLteCmd(cellIdx, false), 100)
              }
            }

            CellSlot
              .fromIndex(cellIdx)
              ?.let {
                val workMode = if (eins.isEmpty()) WorkMode.Catch else WorkMode.Trace
                eventManager.log(message = "cellId=$cellIdx::: start mode: ${workMode.name}")
                log("cellId=$cellIdx::: start mode: ${workMode.name}")

                StartCmdBuilder.cmdFor(it, workMode, eins)
              }?.let {
                sendAndDelay(it, 100)
              }
          }
        }
    }

    coroutineScope.launch {
      boardStream
        .map { boardStream.value as? BoardGamma }
        .filterNotNull()
        .map { it.scanning }
        .distinctUntilChanged()
        .collect { scanning ->
          scannedConfigs?.cancel()
          if (scanning) {
            scannedConfigs = scanFrequency()
            val cfgs: List<CellConfig> = (scannedConfigs?.await()) ?: emptyList()
            viewModel.updatePrefs(
              prefs.value.copy(
                gammaPrefs =
                  prefs.value.gammaPrefs.copy(
                    candidateConfigs = cfgs,
                  ),
              ),
            )
          }
        }
    }
  }

  private suspend fun updateBoard(rfStatus: RfStatus = RfStatus.Unspecified) {
    boardMutex.withLock {
      (boardStream.value as? BoardGamma)?.let { board ->
        boardStream.emit(
          board.copy(
            rfStatus = if (rfStatus == RfStatus.Unspecified) board.rfStatus else rfStatus,
          ),
        )
      }
    }
  }

  private suspend fun updateBoard(scanning: Boolean) {
    boardMutex.withLock {
      (boardStream.value as? BoardGamma)?.let { board ->
        boardStream.emit(
          board.copy(
            scanning = scanning,
          ),
        )
      }
    }
  }

  private suspend fun updateCellMatch(cellIdx: Int) {
    boardMutex.withLock {
      (boardStream.value as? BoardGamma)?.let { board ->
        boardStream.emit(
          board.copy(
            cellStates =
              board.cellStates.map {
                if (it.idx == cellIdx) it.copy(lastMatched = Clock.System.now()) else it
              },
          ),
        )
      }
    }
  }

  private suspend fun updateBoard(arfcn: Int) {
    boardMutex.withLock {
      (boardStream.value as? BoardGamma)?.let { board ->
        boardStream.emit(
          board.copy(
            candidateConfigs =
              if (arfcn == -1) {
                emptyList()
              } else {
                board.candidateConfigs + CellConfig(arfcn = arfcn)
              },
          ),
        )
      }
    }
  }

  private suspend fun updateBoard(scanState: ScanState) {
    boardMutex.withLock {
      (boardStream.value as? BoardGamma)?.let { board ->
        boardStream.emit(
          board.copy(scanState = scanState),
        )
      }
    }
  }

  private val waitingMutex = Mutex()
  private val cellCfgDefers = mutableMapOf<Int, CompletableDeferred<Boolean>>()

  // Mutex to protect boardStream updates
  private val boardMutex = Mutex()
  private val cfgMutex = Mutex()

  /**
   * polling the cell config
   * - 关闭PA（如果band变更）
   * - PA初始化
   * - 配置频点
   * - 配置衰减
   * - 启动PA
   */
  private suspend fun configCell(
    cellIdx: Int,
    cfg: CellConfig,
    previous: CellConfig?,
  ): Boolean {
    if (cfg.arfcn == 0) return false
    log("cellId=$cellIdx::: -----------------------")

    updateCellReady(cellIdx, false)

    eventManager.log(message = "cellId=$cellIdx::: try to set arfcn to ${cfg.arfcn}, from: ${previous?.arfcn}")

    log("cellId=$cellIdx::: try switch arfcn to ${cfg.arfcn}, from: ${previous?.arfcn}")
    // if band changed, deactivate old pa gpios first
    val paDeactivated =
      previous
        ?.let {
          if (Band.byArfcnDl(it.arfcn) != Band.byArfcnDl(cfg.arfcn)) {
            sendAndDelay(
              msg = SetGpioModeCmd.deactivation(it.arfcn, cellIdx, paModel),
              timeout = gammaPrefs.value.cmdCfgPaTimeout * 1_000L,
            )
          } else {
            true
          }
        }.also {
          log("cellId=$cellIdx::: pa deactivated")
        } ?: true
    if (!paDeactivated) return false

    if (cfg.arfcn == previous?.arfcn) {
      // maybe failed before.
      delay(Random.nextLong(1000, 3000))
      log("cellId=$cellIdx::: postponed some seconds")
    }

    // 通道2和4是4G通道，它们会之间的PA规则需要特殊处理
    // - 1 通道2
    // 	- 如果是97502
    // 		- 如果要开B3，且通道4也是B3，把通道4的B3一起关了
    // 	- 如果不是97502
    // 		- 如果要开B39，且通道4是B8，把通道4的B8关掉
    // - 3 通道4
    // 	- 如果是97502
    // 		- 如果要关B40，且通道2也是B40，把通道4的B40一起关掉
    // 		- 如果要开B39，且通道2是B8，把通道2的B8关掉
    val sidePaDeactivated =
      previous
        ?.let { prev ->
          when (cellIdx) {
            1 -> {
              val paSharedCellIdx = 3
              val paSharedCellArfcn =
                (boardStream.value as? BoardGamma)?.cellStates?.get(paSharedCellIdx)?.arfcn ?: 0
              if (paModel == PaModel.B97502) {
                if (Band.byArfcnDl(cfg.arfcn) == Band.B3 && Band.byArfcnDl(paSharedCellArfcn) == Band.B3) {
                  sendAndDelay(
                    msg = SetGpioModeCmd.deactivation(paSharedCellArfcn, paSharedCellIdx, paModel),
                    timeout = gammaPrefs.value.cmdCfgPaTimeout * 1_000L,
                  )
                } else {
                  true
                }
              } else {
                if (Band.byArfcnDl(cfg.arfcn) == Band.B39 && Band.byArfcnDl(paSharedCellArfcn) == Band.B8) {
                  sendAndDelay(
                    msg = SetGpioModeCmd.deactivation(paSharedCellArfcn, paSharedCellIdx, paModel),
                    timeout = gammaPrefs.value.cmdCfgPaTimeout * 1_000L,
                  )
                } else {
                  true
                }
              }
            }

            3 -> {
              val paSharedCellIdx = 1
              val paSharedCellArfcn =
                (boardStream.value as? BoardGamma)?.cellStates?.get(paSharedCellIdx)?.arfcn ?: 0
              if (paModel == PaModel.B97502) {
                if (Band.byArfcnDl(prev.arfcn) == Band.B40 && Band.byArfcnDl(paSharedCellArfcn) == Band.B40) {
                  sendAndDelay(
                    msg = SetGpioModeCmd.deactivation(paSharedCellArfcn, paSharedCellIdx, paModel),
                    timeout = gammaPrefs.value.cmdCfgPaTimeout * 1_000L,
                  )
                } else if (Band.byArfcnDl(cfg.arfcn) == Band.B39 && Band.byArfcnDl(paSharedCellArfcn) == Band.B8) {
                  sendAndDelay(
                    msg = SetGpioModeCmd.deactivation(paSharedCellArfcn, paSharedCellIdx, paModel),
                    timeout = gammaPrefs.value.cmdCfgPaTimeout * 1_000L,
                  )
                } else {
                  true
                }
              } else {
                true
              }
            }

            else -> true
          }
        }.also {
          log("cellId=$cellIdx::: side pa deactivated")
        } ?: true
    if (!sidePaDeactivated) return false

    // then initialize gpios for the new one
    val paInitialized =
      sendAndDelay(
        msg = SetGpioModeCmd.initialization(cfg.arfcn, cellIdx, paModel),
        timeout = gammaPrefs.value.cmdCfgPaTimeout * 1_000L,
      )
    if (!paInitialized) return false
    log("cellId=$cellIdx::: pa initialized")

    // 配置频点信息
    CellSlot
      .fromIndex(cellIdx)
      ?.let {
        val airSync = (boardStream.value as? BoardGamma)?.airSync == 1
        val cmdCfgNb =
          CellCfgCmdBuilder.cmdFor(
            cellSlot = it,
            cfg = cfg,
            airSync = airSync,
            frameOffsets = prefs.value.frameOffsets,
            isB97502 = paModel == PaModel.B97502,
          )

        updateCellArfcn(cellIdx, cfg.arfcn)
        val nbConfigured =
          sendAndWait(
            cellIdx = cellIdx,
            msg = cmdCfgNb,
            timeout = gammaPrefs.value.cmdCfgNbTimeout * 1_000L,
          )
        if (!nbConfigured) {
          updateCellArfcn(cellIdx, -1)
          log("cellId=$cellIdx::: arfcn configured failed")
          return false
        }
        if (boardStream.value.rfStatus != RfStatus.On) {
          log("cellId=$cellIdx::: rf is off, fail me")
          return false
        }
      }.also {
        eventManager.log(message = "cellId=$cellIdx::: arfcn configured to ${cfg.arfcn}")
        log("cellId=$cellIdx::: arfcn configured to ${cfg.arfcn}")
      } ?: let {
      return false
    }

    // 配置功率衰减
    val txAttConfigured =
      sendAndWait(
        cellIdx = cellIdx,
        msg =
          SetTxPowerOffsetCmd(
            cellId = cellIdx,
            arfcn = cfg.arfcn,
            txAtten = 0,
          ),
        timeout = Timeouts.txAtt,
      )
    if (!txAttConfigured) return false
    log("cellId=$cellIdx::: ta configured")

    // 配置启动PA控制口
    val paActivated =
      sendAndDelay(
        msg = SetGpioModeCmd.activation(cfg.arfcn, cellIdx, paModel),
        timeout = gammaPrefs.value.cmdCfgPaTimeout * 1_000L,
      )

    if (paActivated) {
      log("cellId=$cellIdx::: pa activated")
      updateCellReady(cellIdx, true)
    }

    return paActivated
  }

  private val scanningMutex = Mutex()
  private val scanningDefer: CompletableDeferred<Boolean>? = null
  private val neighborCells = mutableListOf<NeighborCell>()

  private fun scanFrequency() =
    coroutineScope.async {
      neighborCells.clear()
      (0 until gammaPrefs.value.scanRounds).forEach { _ ->
        val bandCandidates = (arfcnsCmCb + arfcnsCuCt).groupBy { Band.byArfcnDl(it) }
        bandCandidates.map { (band, arfcns) ->
          updateBoard(scanState = ScanState(band))
          val cellId = CellSlot.entries.firstOrNull { band in it.bands }?.index ?: -1
          sendAndDelay(SetGpioModeCmd.off)
          sendAndDelay(SetGpioModeCmd.activation(band = band, cellId = cellId))
          scanAndWait(msg = StartFreqScanCmd(arfcns = arfcns), timeout = arfcns.size * 1_000L)
        }
      }
      updateBoard(scanState = ScanState.Idle)
      updateBoard(scanning = false)

      // select best config, set pci
      val candidates: Map<Int, CellConfig> =
        neighborCells.groupBy { it.arfcn }.mapValues { (arfcn, neighbors) ->
          val pci =
            PciHelper.selectBestPci(
              neighbors,
              if (Band.byArfcnDl(arfcn).generation == Band.Generation.NR) 1007 else 503,
            )
          CellConfig(arfcn = arfcn, pci = pci)
        }
      // TODO: order by operator's band priority

      // append common arfcn, with pci 50
      val results =
        candidates.values +
          (
            (arfcnBase.toSet() - candidates.keys).map {
              CellConfig(it, 50)
            }
          ).toList()
      results
    }

  @OptIn(ExperimentalTime::class)
  private suspend fun scanAndWait(
    msg: StartFreqScanCmd,
    timeout: Long = 3_000L,
    minBlockTime: Long = 300L,
  ): Boolean {
    val startTime = Clock.System.now().toEpochMilliseconds()

    val deferred = CompletableDeferred<Boolean>()

    outStream.emit(msg)

    val ackResult =
      withTimeoutOrNull(timeout) {
        deferred.await()
      } ?: false

    deferred.cancel()

    val elapsedTime = Clock.System.now().toEpochMilliseconds() - startTime
    if (elapsedTime < minBlockTime) {
      delay(minBlockTime - elapsedTime)
    }

    return ackResult
  }

  /**
   * send message and wait for processMessage to complete it
   * Ensures a minimum blocking time of 500ms even if the deferred completes sooner
   */
  @OptIn(ExperimentalTime::class)
  private suspend fun sendAndWait(
    cellIdx: Int,
    msg: TerminalToBoardMessage,
    timeout: Long = 1_000L,
    minBlockTime: Long = 500L, // Minimum time to block in milliseconds
  ): Boolean {
    // Record the start time
    val startTime = Clock.System.now().toEpochMilliseconds()

    // Create and register the deferred
    val deferred = CompletableDeferred<Boolean>()
    waitingMutex.withLock {
      cellCfgDefers[cellIdx] = deferred
    }

//    log("cellId=$cellIdx", "sendAndWait, cellCfgDefers: $cellCfgDefers")

    if (msg is CfgNbCmd || msg is CfgNbLteCmd) {
      cfgMutex.withLock {
        outStream.emit(msg)
        // I just don't kn
        delay(Random.nextLong(100, 300))
      }
    } else {
      // Emit the message
      outStream.emit(msg)
    }

    // Wait for the result with timeout
    val ackResult =
      withTimeoutOrNull(timeout) {
        deferred.await()
      } ?: false

    // Cancel the deferred
    deferred.cancel()
    waitingMutex.withLock { cellCfgDefers.remove(cellIdx) }

    // Calculate how much time has elapsed
    val elapsedTime = Clock.System.now().toEpochMilliseconds() - startTime

    // If we completed faster than minBlockTime, delay for the remaining time
    if (elapsedTime < minBlockTime) {
      delay(minBlockTime - elapsedTime)
    }

    return ackResult
  }

  /**
   * send message and delay fixed time, ensuring the delay completes before returning
   *
   * This function emits a message and then waits for the specified timeout period.
   * It's used for commands that don't have explicit acknowledgments.
   */
  private suspend fun sendAndDelay(
    msg: TerminalToBoardMessage,
    timeout: Long = 1_000L,
  ): Boolean {
    try {
      // First emit the message
      outStream.emit(msg)

      // Wait for the specified timeout
      delay(timeout)

      // If we reach here, the delay completed successfully
      return true
    } catch (e: Exception) {
      // If any exception occurs (like cancellation), return false
      return false
    }
  }

  private suspend fun updateCellArfcn(
    cellIdx: Int,
    arfcn: Int,
  ) {
    boardMutex.withLock {
      (boardStream.value as? BoardGamma)?.let { board ->
        eventManager.log(message = "cfg cell $cellIdx, arfcn: $arfcn")
        log("cellId=$cellIdx::: set cell arfcn to $arfcn")
        boardStream.emit(
          board.copy(
            cellStates =
              board.cellStates.mapIndexed { idx, state ->
                if (idx == cellIdx) {
                  state.copy(arfcn = arfcn)
                } else {
                  state
                }
              },
          ),
        )
      }
    }
  }

  private suspend fun updateCellReady(
    cellIdx: Int,
    ready: Boolean,
  ) {
    boardMutex.withLock {
      (boardStream.value as? BoardGamma)?.let { board ->
        log("cellId=$cellIdx::: set ready to $ready")
        boardStream.emit(
          board.copy(
            cellStates =
              board.cellStates.mapIndexed { idx, state ->
                if (idx == cellIdx) {
                  state.copy(ready = ready)
                } else {
                  state
                }
              },
          ),
        )
      }
    }
  }

  private suspend fun updateCellTac(
    idx: Int,
    cfg: CellConfig,
    tac: Int,
  ) {
    CellSlot.fromIndex(idx)?.let {
      val airSync = (boardStream.value as? BoardGamma)?.airSync == 1
      eventManager.log(message = "cfg cell ${it.index}, tac: $tac")
      sendAndWait(
        cellIdx = it.index,
        msg =
          CellCfgCmdBuilder.cmdFor(
            cellSlot = it,
            cfg = cfg,
            airSync = airSync,
            tac = tac,
            isB97502 = paModel == PaModel.B97502,
            frameOffsets = prefs.value.frameOffsets,
          ),
      )
    }
  }

  suspend fun startRf() {
    updateBoard(rfStatus = RfStatus.On)
    // i don't know if it needed
//    workModeStream.emit(if (activeEinsStream.value.isEmpty()) WorkMode.Catch else WorkMode.Trace)
  }

  suspend fun stopRf() {
    updateBoard(rfStatus = RfStatus.Off)
    // i don't know if it needed
//    workModeStream.emit(WorkMode.Unspecified)
  }

  private suspend fun onReportUeInfo(
    cellIdx: Int,
    ein: String,
    ssi: Float,
    pack: MessagePack,
  ) {
    val currentBoard = boardStream.value as? BoardGamma ?: BoardGamma.Standby
    log("cellId=$cellIdx::: got ue info: $ein, $ssi")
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
        ein = ein,
        ssi = ssi,
        deviceId = deviceStream.value.id,
        boardExt =
          jsonSerde.encodeToString(
            ModuleExt(
              type = MountableType.Gamma,
              earfcn = currentBoard.cellStates[cellIdx].arfcn,
              cellId = cellIdx,
            ),
          ),
      )
    db.metricQueries.insert(metric.saveable())
    metricStream.value = metric

    if (metric.ein in activeEinsStream.value) {
      cfgManager?.onImsiCaught(cellIdx)
      updateCellMatch(cellIdx)
    }
  }

  suspend fun processMessage(
    msg: BoardToTerminalMessage,
    pack: MessagePack = MessagePack.GammaToTerminal,
  ) {
    if (gammaPrefs.value.relayEnabled) {
      relayStream.emit(msg)
    }
    when (msg) {
      is HeartbeatMessage -> {
//        log(LM_GAMMA_PROC_PROCESS, "got heartbeat")
        boardMutex.withLock {
          val currentBoard = boardStream.value as? BoardGamma ?: BoardGamma.Standby
          boardStream.emit(
            currentBoard.copy(
              active = true,
              lastSeen = Clock.System.now(),
              cellStates =
                currentBoard.cellStates.map { state ->
                  msg.cellStates
                    .firstOrNull { state.idx == it.idx }
                    ?.let {
                      if (it.gnbState.isWorking || true) {
                        state.copy(gnbState = it.gnbState, airSyncState = it.airSyncState)
                      } else {
                        // wipe out arfcn when cell is not working
                        it
                      }
                    }
                    ?: state
                },
              telemetry =
                BoardGamma.BoardTelemetry(
                  voltage = msg.voltage.first(),
                  voltageBattery = msg.voltage[1],
                  temperature = msg.temperature.first(),
                  temperatureChip = msg.temperature[1],
                  temperatureRf = msg.temperature[2],
                  deviceState = msg.devState,
                ),
            ),
          )
        }
      }

      is ReportUeInfoMessage -> {
        onReportUeInfo(cellIdx = msg.cellId, ein = msg.ue.imsi, ssi = msg.ssi, pack = pack)
      }

      is ReportUeInfoLteMessage -> {
        onReportUeInfo(cellIdx = msg.cellId, ein = msg.ue.imsi, ssi = msg.ssi, pack = pack)
      }

      is QueryVersionAck -> {
        log(LM_GAMMA_PROC_PROCESS, "version: $msg")
      }

      is GetCellCfgAck -> {
//        eventManager.notify(message = "got cell cfg")
        if (msg is GetCellCfgSimpleAck) {
          boardMutex.withLock {
            val currentBoard = boardStream.value as? BoardGamma ?: BoardGamma.Standby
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
          }
        } else {
          // FIXME
          log(LM_GAMMA_PROC_PROCESS, "ignore GetCellCfgByCmdAck")
        }
      }

      is CfgNbAck -> {
        log("cellId=${msg.cellId}::: cfg result: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          eventManager.log(message = "cfg cell ${msg.cellId} ack: ${msg.result}")
          waitingMutex.withLock {
            cellCfgDefers[msg.cellId]?.complete(msg.result)
          }
        }
      }

      is CfgNbLteAck -> {
        log("cellId=${msg.cellId}::: cfg result: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          eventManager.log(message = "cfg cell ${msg.cellId} ack: ${msg.result}")
          waitingMutex.withLock {
            cellCfgDefers[msg.cellId]?.complete(msg.result)
          }
        }
      }

      is SetGpioModeAck -> {
        if (!msg.result) {
          if (!gammaPrefs.value.relayEnabled) {
            eventManager.notify(message = "set gpio mode failed")
          }
        }
        // there is no cell for this command
      }

      is SetTxPowerOffsetAck -> {
//        eventManager.notify(message = "set tx power att cell ${msg.cellId}, success: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          waitingMutex.withLock {
            cellCfgDefers[msg.cellId]?.complete(msg.result)
          }
        }
      }

      is StartCatchAck -> {
        log("cellId=${msg.cellId}::: start catch ack: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          eventManager.log(message = "cell ${msg.cellId}, start catch ack: ${msg.result}")
        }
      }

      is StartCatchLteAck -> {
        log("cellId=${msg.cellId}::: start catch lte ack: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          eventManager.log(message = "cell ${msg.cellId}, start catch ack: ${msg.result}")
        }
      }

      is StartTraceAck -> {
        log("cellId=${msg.cellId}::: start trace ack: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          eventManager.log(message = "cell ${msg.cellId}, start trace ack: ${msg.result}")
        }
      }

      is StartTraceLteAck -> {
        log("cellId=${msg.cellId}::: start trace lte ack: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          eventManager.log(message = "cell ${msg.cellId}, start trace ack: ${msg.result}")
        }
      }

      is StopCatchAck -> {
        log("cellId=${msg.cellId}::: stop catch ack: ${msg.result}")
//        eventManager.post(message = "stop catch mode of cell ${msg.cellId}, success: ${msg.result}")
      }

      is StopCatchLteAck -> {
        log("cellId=${msg.cellId}::: stop catch lte ack: ${msg.result}")
//        eventManager.post(message = "stop lte catch mode of cell ${msg.cellId}, success: ${msg.result}")
      }

      is StopTraceAck -> {
        log("cellId=${msg.cellId}::: stop trace ack: ${msg.result}")
//        eventManager.post(message = "stop trace mode of cell ${msg.cellId}, success: ${msg.result}")
      }

      is StopTraceLteAck -> {
        log("cellId=${msg.cellId}::: stop trace lte ack: ${msg.result}")
//        eventManager.post(message = "start lte trace mode of cell ${msg.cellId}, success: ${msg.result}")
      }

      is SetTimeAck -> {
        log("set time ack::: ${msg.result}")
        eventManager.log(message = "set time ack: ${msg.result}")
      }

      is FreqScanReport -> {
        log("freq scan report::: ${msg.reportStep.name}, arfcn: ${msg.dlArfcn}")
        if (prefs.value.engineering.verboseLogging) {
          eventManager.log(
            message =
              "freq scan rpt: ${msg.reportStep}, result:${msg.scanResult}, " +
                "arfcn: ${msg.dlArfcn}, pci: ${msg.pci}, rsrp: ${msg.rsrp}",
          )
        }
        if (!gammaPrefs.value.relayEnabled) {
          when (msg.reportStep) {
            FreqScanReport.ReportStep.Start -> {
            }

            FreqScanReport.ReportStep.Stop -> {
              scanningDefer?.complete(true)
            }

            FreqScanReport.ReportStep.Data -> {
              if (msg.scanResult == 0) {
                scanningMutex.withLock {
                  neighborCells.add(
                    NeighborCell(arfcn = msg.dlArfcn, pci = msg.pci, rsrp = msg.rsrp),
                  )
                }
              }
            }

            FreqScanReport.ReportStep.Unknown -> {}
          }
        }
      }

      is StopFreqScanAck -> {
        log("stop freq scan ack::: ${msg.result}")
        if (!gammaPrefs.value.relayEnabled) {
          updateBoard(scanning = false)
        }
      }

      is SetBlackUeListAck -> {
        log("set black ue list ack::: ${msg.result}")
      }

      is SetBlackUeListLteAck -> {
        log("set black ue list lte ack::: ${msg.result}")
      }

      is WriteOpRecordAck -> {
        log("write op record ack::: ${msg.result}")
      }

      is UnknownBoardMessage -> {
        log("unknown message::: ${msg.raw.fmtHex()}")
        if (prefs.value.engineering.verboseLogging) {
          eventManager.log(message = "unknown message: ${msg.raw.fmtHex()}")
        }
      }
    }
  }
}
