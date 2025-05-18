package com.wanontech.dimo.board.gamma

import com.wanontech.dimo.decodeByDst
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MountableType
import com.wanontech.helper.log
import fmtHex
import io.ktor.network.selector.ActorSelectorManager
import io.ktor.network.sockets.aSocket
import io.ktor.network.sockets.openReadChannel
import io.ktor.network.sockets.openWriteChannel
import io.ktor.utils.io.ByteReadChannel
import io.ktor.utils.io.ByteWriteChannel
import io.ktor.utils.io.readAvailable
import io.ktor.utils.io.writeFully
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class RelayService(
  private val scope: CoroutineScope,
  private val relayStream: MutableSharedFlow<MessageContent>,
  private val outStream: MutableSharedFlow<MessageContent>,
  private var host: String,
  private val port: Int = 16595,
  private val onConnected: (Boolean) -> Unit,
) {
  private var connectJob: Job? = null
  private var acceptJob: Job? = null
  private var respondJob: Job? = null
  private var writeChannel: ByteWriteChannel? = null

  @Suppress("ktlint:standard:property-naming")
  private val LM_RELAY = "RelayService"

  /**
   * Start the relay service by connecting to the TCP server and setting up message relay
   * Will retry connection forever if it fails
   */
  fun start(): Job =
    scope.launch {
      log(LM_RELAY, "Starting relay service to $host:$port")

      // Cancel any existing jobs
      stop()

      // Start a new connection with retry
      connectJob =
        launch {
          var connected = false
          var retryCount = 0

          while (!connected && isActive) {
            try {
              // Exponential backoff for retries (max 30 seconds)
              if (retryCount > 0) {
                val delayTime = minOf(30_000L, 1000L * (1 shl minOf(retryCount - 1, 4)))
                log(
                  LM_RELAY,
                  "Retry attempt #$retryCount, waiting ${delayTime}ms before reconnecting",
                )
                delay(delayTime)
              }

              connect()
              connected = true
              onConnected(true)
              log(LM_RELAY, "Successfully connected after $retryCount retries")
            } catch (e: Exception) {
              retryCount++
              log(LM_RELAY, "Connection error (attempt #$retryCount): ${e.message}")
              onConnected(false)
            }
          }
        }
    }

  /**
   * Stop the relay service and cancel all jobs
   */
  suspend fun stop() {
    log(LM_RELAY, "Stopping relay service")

    acceptJob?.cancelAndJoin()
    respondJob?.cancelAndJoin()
    connectJob?.cancelAndJoin()

    acceptJob = null
    respondJob = null
    connectJob = null
    writeChannel = null

    onConnected(false)
  }

  /**
   * Connect to the TCP server and set up message relay
   */
  private suspend fun connect() =
    coroutineScope {
      log(LM_RELAY, "Connecting to $host:$port")

      val selectorManager = ActorSelectorManager(Dispatchers.IO)
      val socket = aSocket(selectorManager).tcp().connect(host, port)

      log(LM_RELAY, "Connected to $host:$port")

      val receiveChannel = socket.openReadChannel()
      writeChannel = socket.openWriteChannel(autoFlush = true)

      // Launch coroutines for receiving and sending messages
      acceptJob =
        launch(Dispatchers.IO) {
          try {
            accept(receiveChannel)
          } catch (e: Exception) {
            log(LM_RELAY, "Error in accept: ${e.message}")
          }
        }

      respondJob =
        launch(Dispatchers.IO) {
          try {
            respond(writeChannel!!)
          } catch (e: Exception) {
            log(LM_RELAY, "Error in respond: ${e.message}")
          }
        }
    }

  /**
   * Receive messages from the TCP server and emit them to outStream
   */
  private suspend fun accept(channel: ByteReadChannel) {
    log(LM_RELAY, "Starting to accept messages from server")

    val buffer = ByteArray(8192) // 8KB buffer for reading data

    while (scope.isActive) {
      try {
        // Read available bytes (up to buffer size)
        val bytesRead = channel.readAvailable(buffer, 0, buffer.size)

        if (bytesRead > 0) {
          // Create a copy of the bytes that were actually read
          val messageBytes = buffer.copyOf(bytesRead)

          // Create a MessageContent from the bytes
          val message = MessageContent.decodeByDst(MountableType.Gamma, messageBytes)

          log(LM_RELAY, "Received ${messageBytes.fmtHex()}")

          outStream.emit(message)
        } else if (bytesRead == -1) {
          // End of stream reached
          log(LM_RELAY, "End of stream reached")
          break
        }
      } catch (e: Exception) {
        log(LM_RELAY, "Error reading from server: ${e.message}")
        break
      }
    }
  }

  /**
   * Send messages from relayStream to the TCP server
   */
  private suspend fun respond(channel: ByteWriteChannel) {
    log(LM_RELAY, "Starting to relay messages to server")

    relayStream.collect { message ->
      try {
        val bytes = message.encode()

        channel.writeFully(bytes)
        channel.flush()

        log(LM_RELAY, "Relayed message to server: ${bytes.fmtHex()}")
      } catch (e: Exception) {
        log(LM_RELAY, "Error writing to server: ${e.message}")
        return@collect
      }
    }
  }
}
