package com.wanontech.dimo.mock

import com.wanontech.dimo.board.FunctionMode
import com.wanontech.dimo.board.gamma.GAMMA_DEFAULT_PORT
import com.wanontech.dimo.board.gamma.MessageDecoder
import com.wanontech.dimo.board.gamma.PaState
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
import com.wanontech.dimo.board.gamma.trm.CfgNbCmd
import com.wanontech.dimo.board.gamma.trm.CfgNbLteCmd
import com.wanontech.dimo.board.gamma.trm.HeartbeatResponse
import com.wanontech.dimo.board.gamma.trm.QueryVersionCmd
import com.wanontech.dimo.board.gamma.trm.SetGpioModeCmd
import com.wanontech.dimo.board.gamma.trm.SetTxPowerOffsetCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchCmd
import com.wanontech.dimo.board.gamma.trm.StartCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceCmd
import com.wanontech.dimo.board.gamma.trm.StartTraceLteCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchCmd
import com.wanontech.dimo.board.gamma.trm.StopCatchLteCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceCmd
import com.wanontech.dimo.board.gamma.trm.StopTraceLteCmd
import com.wanontech.dimo.board.gamma.trm.UnknownTerminalMessage
import com.wanontech.helper.log
import fmtHex
import io.ktor.network.selector.ActorSelectorManager
import io.ktor.network.sockets.ServerSocket
import io.ktor.network.sockets.Socket
import io.ktor.network.sockets.aSocket
import io.ktor.network.sockets.openReadChannel
import io.ktor.network.sockets.openWriteChannel
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.readAvailable
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GammaDemonstrator(
  private val port: Int = GAMMA_DEFAULT_PORT,
) : Simulator {
  private var serverJob: Job? = null
  private var heartbeatJob: Job? = null
  private var reportUeInfoJob: Job? = null
  private var lteReportUeInfoJob: Job? = null
  private var serverSocket: ServerSocket? = null
  private var funcMode: FunctionMode = FunctionMode.Unspecified
  private var paState: PaState = PaState.Standby

  override fun start() {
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
    serverJob?.cancel()
    heartbeatJob?.cancel()
    reportUeInfoJob?.cancel()
    lteReportUeInfoJob?.cancel()
    serverSocket?.close()
    println("GammaDemonstrator stopped")
  }

  private suspend fun handleClient(socket: Socket) {
    val readChannel = socket.openReadChannel()
    val writeChannel = socket.openWriteChannel(autoFlush = true)
    startHeartbeat(writeChannel)
    startReportUeInfo(writeChannel)
    startLteReportUeInfo(writeChannel)

    val buffer = ByteArray(1024)
    while (!readChannel.isClosedForRead) {
      val readBytes = readChannel.readAvailable(buffer, 0, buffer.size)
      if (readBytes <= 0) break

      val bytes = buffer.copyOf(readBytes)
      log("GBrd.  accept", bytes.fmtHex())

      val message = MessageDecoder.decodeFromTerminal(bytes)
      log("GBrd.  decode", message.toString())

      val response: BoardToTerminalMessage? =
        when (message) {
          is HeartbeatResponse -> null
          is QueryVersionCmd -> QueryVersionAck.mock()
          is SetGpioModeCmd -> {
            paState =
              when (message) {
                SetGpioModeCmd.on -> PaState.On
                SetGpioModeCmd.off -> PaState.Off
                SetGpioModeCmd.init -> PaState.Standby
                else -> PaState.Standby
              }
            SetGpioModeAck(result = true)
          }

          is SetTxPowerOffsetCmd -> SetTxPowerOffsetAck(result = true, cellId = message.cellId)
          is CfgNbCmd -> CfgNbAck(result = true, cellId = message.cellId)
          is CfgNbLteCmd -> CfgNbLteAck(result = true, cellId = message.cellId)
          is StartCatchCmd -> {
            funcMode = FunctionMode.Capture
            StartCatchAck(result = true, cellId = message.cellId)
          }

          is StartCatchLteCmd -> {
            funcMode = FunctionMode.Capture
            StartCatchLteAck(result = true, cellId = message.cellId)
          }

          is StopCatchCmd -> {
            funcMode = FunctionMode.Unspecified
            StopCatchAck(result = true, cellId = message.cellId)
          }

          is StopCatchLteCmd -> {
            funcMode = FunctionMode.Unspecified
            StopCatchLteAck(result = true, cellId = message.cellId)
          }

          is StartTraceCmd -> {
            funcMode = FunctionMode.Trace
            StartTraceAck(result = true, cellId = message.cellId)
          }

          is StartTraceLteCmd -> {
            funcMode = FunctionMode.Trace
            StartTraceLteAck(result = true, cellId = message.cellId)
          }

          is StopTraceCmd -> {
            funcMode = FunctionMode.Unspecified
            StopTraceAck(result = true, cellId = message.cellId)
          }

          is StopTraceLteCmd -> {
            funcMode = FunctionMode.Unspecified
            StopTraceLteAck(result = true, cellId = message.cellId)
          }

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
    }
  }

  private fun startHeartbeat(writeChannel: ByteWriteChannel) {
    heartbeatJob?.cancel()
    heartbeatJob =
      CoroutineScope(Dispatchers.IO).launch {
        delay(500)
        while (isActive) {
          val heartbeat = HeartbeatMessage.mock().encode()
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
          delay((500L..2500L).random())
          if (!funcMode.active || paState != PaState.On) continue
          val msg = ReportUeInfoMessage.mock().encode()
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
}
