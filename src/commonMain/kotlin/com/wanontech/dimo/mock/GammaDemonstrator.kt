package com.wanontech.dimo.mock

import bytes
import com.wanontech.dimo.board.FunctionMode
import com.wanontech.dimo.board.gamma.BaseMessage
import com.wanontech.dimo.board.gamma.CmdType
import com.wanontech.dimo.board.gamma.GAMMA_DEFAULT_PORT
import com.wanontech.dimo.board.gamma.GnbState
import com.wanontech.dimo.board.gamma.MessageDecoder
import com.wanontech.dimo.board.gamma.PaState
import com.wanontech.dimo.board.gamma.brd.BoardToTerminalMessage
import com.wanontech.dimo.board.gamma.brd.CfgNbAck
import com.wanontech.dimo.board.gamma.brd.CfgNbLteAck
import com.wanontech.dimo.board.gamma.brd.FreqScanReport
import com.wanontech.dimo.board.gamma.brd.GetCellCfgByCmdAck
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
import com.wanontech.dimo.board.gamma.brd.WriteOpRecordAck
import com.wanontech.dimo.board.gamma.trm.CfgNbCmd
import com.wanontech.dimo.board.gamma.trm.CfgNbLteCmd
import com.wanontech.dimo.board.gamma.trm.GetCellCfgCmd
import com.wanontech.dimo.board.gamma.trm.HeartbeatResponse
import com.wanontech.dimo.board.gamma.trm.QueryVersionCmd
import com.wanontech.dimo.board.gamma.trm.SetBlackUeListCmd
import com.wanontech.dimo.board.gamma.trm.SetBlackUeListLteCmd
import com.wanontech.dimo.board.gamma.trm.SetGpioModeCmd
import com.wanontech.dimo.board.gamma.trm.SetTimeCmd
import com.wanontech.dimo.board.gamma.trm.SetTxPowerOffsetCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StartFreqScanCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceLteCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StopFreqScanCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceLteCmd
import com.wanontech.dimo.board.gamma.trm.TerminalToBoardMessage
import com.wanontech.dimo.board.gamma.trm.UnknownTerminalMessage
import com.wanontech.dimo.board.gamma.trm.WriteOpRecordCmd
import com.wanontech.helper.log
import fmtHex
import io.ktor.network.selector.ActorSelectorManager
import io.ktor.network.sockets.ServerSocket
import io.ktor.network.sockets.Socket
import io.ktor.network.sockets.aSocket
import io.ktor.network.sockets.openReadChannel
import io.ktor.network.sockets.openWriteChannel
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.readByte
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.collections.ArrayDeque
import kotlin.collections.mutableListOf
import kotlin.random.Random

class GammaDemonstrator(
  private val port: Int = GAMMA_DEFAULT_PORT,
  private val legacyMock: LegacyMock? = null,
) : Simulator {
  private var serverJob: Job? = null
  private var heartbeatJob: Job? = null
  private var reportUeInfoJob: Job? = null
  private var lteReportUeInfoJob: Job? = null
  private var serverSocket: ServerSocket? = null
  private var funcMode: FunctionMode = FunctionMode.Unspecified
  private var paState: PaState = PaState.Standby
  private val cellStates: MutableMap<Int, GnbState> =
    mutableMapOf(0 to GnbState.Idle, 1 to GnbState.Idle, 2 to GnbState.Idle, 3 to GnbState.Idle)

  private var currentScanArfcns = emptyList<Int>()
  private var scanJob: Job? = null
  private val scanStream = MutableSharedFlow<Boolean>()

  private val lastCmds: MutableMap<Int, MutableMap<CmdType, TerminalToBoardMessage>> =
    mutableMapOf(
      0 to
        mutableMapOf(
          CmdType.CfgNb to CfgNbCmd.template,
          CmdType.SetTxPowerOffset to SetTxPowerOffsetCmd.template,
          CmdType.StartCatch to StartCatchCmd.template,
          CmdType.StartTrace to StartTraceCmd.template,
        ),
      1 to
        mutableMapOf(
          CmdType.CfgNbLte to CfgNbLteCmd.template.copy(cellId = 1),
          CmdType.SetTxPowerOffset to SetTxPowerOffsetCmd.template.copy(cellId = 1),
          CmdType.StartCatchLte to StartCatchLteCmd.template.copy(cellId = 1),
          CmdType.StartTraceLte to StartTraceLteCmd.template.copy(cellId = 1),
        ),
      2 to
        mutableMapOf(
          CmdType.CfgNb to CfgNbCmd.template.copy(cellId = 2),
          CmdType.SetTxPowerOffset to SetTxPowerOffsetCmd.template.copy(cellId = 2),
          CmdType.StartCatch to StartCatchCmd.template.copy(cellId = 2),
          CmdType.StartTrace to StartTraceCmd.template.copy(cellId = 2),
        ),
      3 to
        mutableMapOf(
          CmdType.CfgNbLte to CfgNbLteCmd.template.copy(cellId = 3),
          CmdType.SetTxPowerOffset to SetTxPowerOffsetCmd.template.copy(cellId = 3),
          CmdType.StartCatchLte to StartCatchLteCmd.template.copy(cellId = 3),
          CmdType.StartTraceLte to StartTraceLteCmd.template.copy(cellId = 3),
        ),
    )

  override fun start() {
    legacyMock?.start("gamma")
    serverJob =
      CoroutineScope(Dispatchers.IO).launch {
        val selectorManager = ActorSelectorManager(Dispatchers.IO)
        serverSocket = aSocket(selectorManager).tcp().bind("0.0.0.0", port)
        println("GammaDemonstrator started on port $port")
        try {
          while (isActive) {
            val socket = serverSocket!!.accept()
            launch { handleClient(socket) }
          }
        } catch (e: Exception) {
          println("Gamma Server stopped because of ${e.message}")
        } finally {
          serverSocket?.close()
          println("Gamma Server stopped")
        }
      }
  }

  override fun stop() {
    legacyMock?.stop()
    serverJob?.cancel()
    heartbeatJob?.cancel()
    reportUeInfoJob?.cancel()
    lteReportUeInfoJob?.cancel()
    scanJob?.cancel()
    serverSocket?.close()
    println("GammaDemonstrator stopped")
  }

  private suspend fun handleClient(socket: Socket) {
    val readChannel = socket.openReadChannel()
    val writeChannel = socket.openWriteChannel(autoFlush = true)
    startHeartbeat(writeChannel)
    startReportUeInfo(writeChannel)
    startLteReportUeInfo(writeChannel)

    val headerBytes = BaseMessage.HEADER.bytes()
    val footerBytes = BaseMessage.FOOTER.bytes()

    val headerWindow = ArrayDeque<Byte>(headerBytes.size)
    val footerWindow = ArrayDeque<Byte>(footerBytes.size)
    val messageBuffer = mutableListOf<Byte>()

    while (true) {
      val nextByte =
        try {
          readChannel.readByte()
        } catch (_: Throwable) {
          break
        }

      if (headerWindow.size == headerBytes.size) {
        headerWindow.removeFirst()
      }
      headerWindow.addLast(nextByte)

      if (headerWindow.size < headerBytes.size) {
        continue
      }

      val matchesHeader =
        headerWindow.withIndex().all { (idx, value) -> value == headerBytes[idx] }

      if (!matchesHeader) {
        continue
      }

      messageBuffer.clear()
      messageBuffer.addAll(headerWindow)
      footerWindow.clear()
      headerWindow.forEach { footerWindow.addLast(it) }

      while (true) {
        val byte =
          try {
            readChannel.readByte()
          } catch (_: Throwable) {
            return
          }

        messageBuffer.add(byte)

        if (footerWindow.size == footerBytes.size) {
          footerWindow.removeFirst()
        }
        footerWindow.addLast(byte)

        val footerDetected =
          footerWindow.size == footerBytes.size &&
            footerWindow.withIndex().all { (idx, value) -> value == footerBytes[idx] }

        if (!footerDetected) {
          continue
        }

        val bytes = messageBuffer.toByteArray()
        val msg = MessageDecoder.decodeFromTerminal(bytes)
        if (msg !is HeartbeatResponse && msg !is SetGpioModeCmd) {
          log("GBrd.  accept", bytes.fmtHex())
          log("GBrd.  decode", msg.toString())
        }

        val response: BoardToTerminalMessage? =
          when (msg) {
            is HeartbeatResponse -> null

            is QueryVersionCmd -> QueryVersionAck.mock()

            is GetCellCfgCmd -> {
              if (msg.cmdParam == 0) {
                GetCellCfgSimpleAck.mock(cellId = msg.cellId)
              } else {
                lastCmds[msg.cellId]?.get(CmdType.fromCode(msg.cmdParam))?.let {
                  GetCellCfgByCmdAck(cellId = msg.cellId, cfgData = it)
                }
              }
            }

            is SetGpioModeCmd -> {
              paState =
                when (msg) {
                  SetGpioModeCmd.off -> PaState.Off
                  else -> PaState.On
                }
              SetGpioModeAck(result = true)
            }

            is SetTxPowerOffsetCmd -> {
              lastCmds[msg.cellId]?.set(CmdType.SetTxPowerOffset, msg)
              SetTxPowerOffsetAck(result = true, cellId = msg.cellId)
            }

            is CfgNbCmd -> {
              lastCmds[msg.cellId]?.set(CmdType.CfgNb, msg)
              cellStates[msg.cellId] = GnbState.Configuring
              CfgNbAck(result = true, cellId = msg.cellId)
            }

            is CfgNbLteCmd -> {
              lastCmds[msg.cellId]?.set(CmdType.CfgNbLte, msg)
              cellStates[msg.cellId] = GnbState.Configuring
              CfgNbLteAck(result = true, cellId = msg.cellId)
            }

            is StartCatchCmd -> {
              lastCmds[msg.cellId]?.set(CmdType.StartCatch, msg)
              cellStates[msg.cellId] = GnbState.Catching
              StartCatchAck(result = true, cellId = msg.cellId)
            }

            is StartCatchLteCmd -> {
              lastCmds[msg.cellId]?.set(CmdType.StartCatchLte, msg)
              cellStates[msg.cellId] = GnbState.Catching
              StartCatchLteAck(result = true, cellId = msg.cellId)
            }

            is StopCatchCmd -> {
              cellStates[msg.cellId] = GnbState.Idle
              StopCatchAck(result = true, cellId = msg.cellId)
            }

            is StopCatchLteCmd -> {
              cellStates[msg.cellId] = GnbState.Idle
              StopCatchLteAck(result = true, cellId = msg.cellId)
            }

            is StartTraceCmd -> {
              lastCmds[msg.cellId]?.set(CmdType.StartTrace, msg)
              cellStates[msg.cellId] = GnbState.Tracing
              StartTraceAck(result = true, cellId = msg.cellId)
            }

            is StartTraceLteCmd -> {
              lastCmds[msg.cellId]?.set(CmdType.StartTraceLte, msg)
              cellStates[msg.cellId] = GnbState.Tracing
              StartTraceLteAck(result = true, cellId = msg.cellId)
            }

            is StopTraceCmd -> {
              cellStates[msg.cellId] = GnbState.Idle
              StopTraceAck(result = true, cellId = msg.cellId)
            }

            is StopTraceLteCmd -> {
              cellStates[msg.cellId] = GnbState.Idle
              StopTraceLteAck(result = true, cellId = msg.cellId)
            }

            is SetTimeCmd -> SetTimeAck(result = true)

            is StartFreqScanCmd -> {
              println("StartFreqScanCmd: $msg")
              currentScanArfcns = msg.arfcns.filter { it != 0 }
              startFreqReport(writeChannel)
              FreqScanReport.template.copy(reportStep = FreqScanReport.ReportStep.Start)
            }

            is StopFreqScanCmd -> {
              currentScanArfcns = emptyList()
              StopFreqScanAck(result = true)
            }

            is SetBlackUeListCmd -> {
              SetBlackUeListAck(cellId = msg.cellId, result = true)
            }

            is SetBlackUeListLteCmd -> {
              SetBlackUeListLteAck(cellId = msg.cellId, result = true)
            }

            is WriteOpRecordCmd -> WriteOpRecordAck(result = true)

            is UnknownTerminalMessage -> null
            null -> null
          }

        response?.let {
          val rspBytes = it.encode()
          try {
            writeChannel.writeFully(rspBytes, 0, rspBytes.size)
          } catch (e: Exception) {
            log("response failed: ${e.message}")
          }
        }

        headerWindow.clear()
        break
      }
    }
  }

  private fun startHeartbeat(writeChannel: ByteWriteChannel) {
    heartbeatJob?.cancel()
    heartbeatJob =
      CoroutineScope(Dispatchers.IO).launch {
        delay(500)
        while (isActive) {
          val heartbeat = HeartbeatMessage.mock(paState = paState, cellStates = cellStates).encode()
          try {
            writeChannel.writeFully(heartbeat, 0, heartbeat.size)
          } catch (e: Exception) {
            log("Heartbeat failed: ${e.message}")
            break
          }
          delay(5000)
        }
      }
  }

  private fun startReportUeInfo(writeChannel: ByteWriteChannel) {
    reportUeInfoJob?.cancel()
    reportUeInfoJob =
      CoroutineScope(Dispatchers.IO).launch {
        while (isActive) {
          delay((500L..1500L).random())
          if (paState != PaState.On || cellStates.none { it.value == GnbState.Tracing || it.value == GnbState.Catching }) continue
          val msg =
            ReportUeInfoMessage
              .mock(
                cellId = cellStates.filter { it.value == GnbState.Tracing || it.value == GnbState.Catching }.keys.random(),
              ).encode()
          try {
            writeChannel.writeFully(msg, 0, msg.size)
          } catch (e: Exception) {
            log("Ue failed: ${e.message}")
            break
          }
        }
      }
  }

  private fun startLteReportUeInfo(writeChannel: ByteWriteChannel) {
    lteReportUeInfoJob?.cancel()
    lteReportUeInfoJob =
      CoroutineScope(Dispatchers.IO).launch {
        while (isActive) {
          delay((500L..2500L).random())
          if (!funcMode.active || paState != PaState.On) continue
          val msg = ReportUeInfoLteMessage.mock().encode()
          try {
            writeChannel.writeFully(msg, 0, msg.size)
          } catch (e: Exception) {
            log("Ue failed: ${e.message}")
            break
          }
        }
      }
  }

  private fun startFreqReport(writeChannel: ByteWriteChannel) {
    scanJob?.cancel()
    scanJob =
      CoroutineScope(Dispatchers.IO).launch {
        repeat(Random.nextInt(0, 4)) {
          delay((50L..100L).random())
          val msg =
            FreqScanReport.template
              .copy(
                reportStep = FreqScanReport.ReportStep.Data,
                dlArfcn = currentScanArfcns.random(),
                rsrp = Random.nextInt(-100, -60),
                pci = Random.nextInt(499, 503),
              ).encode()
          try {
            writeChannel.writeFully(msg, 0, msg.size)
          } catch (_: Exception) {
          }
        }
        val msg = FreqScanReport.template.copy(reportStep = FreqScanReport.ReportStep.Stop).encode()
        try {
          delay((100L..300L).random())
          writeChannel.writeFully(msg, 0, msg.size)
        } catch (_: Exception) {
        }
      }
  }
}
