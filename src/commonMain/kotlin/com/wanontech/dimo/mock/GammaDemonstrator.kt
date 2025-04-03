package com.wanontech.dimo.mock

import com.wanontech.dimo.board.gamma.GAMMA_DEFAULT_PORT
import com.wanontech.dimo.board.gamma.MessageDecoder
import com.wanontech.dimo.board.gamma.ctl.HeartbeatResponse
import com.wanontech.dimo.board.gamma.ctl.VersionMessage
import com.wanontech.dimo.board.gamma.enb.HeartbeatMessage
import com.wanontech.dimo.board.gamma.enb.LteReportUeInfoMessage
import com.wanontech.dimo.board.gamma.enb.ReportUeInfoMessage
import com.wanontech.dimo.board.gamma.enb.VersionResponse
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
  private var ueEnabled: Boolean = true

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

  @OptIn(ExperimentalStdlibApi::class)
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
      log("GBrd.  accept: ${bytes.fmtHex()}")

      val message = MessageDecoder.decodeFromControl(bytes)
      log("GBrd.  decode: $message")

      val response =
        when (message) {
          is VersionMessage -> VersionResponse.mock().encode()
          is HeartbeatResponse -> log("got hb from terminal").let { null }
          else -> null
        }
      response?.let { writeChannel.writeFully(it, 0, it.size) }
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
          if (!ueEnabled) continue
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
          if (!ueEnabled) continue
          val msg = LteReportUeInfoMessage.mock().encode()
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
