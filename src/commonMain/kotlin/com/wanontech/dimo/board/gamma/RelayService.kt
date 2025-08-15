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
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/**
 * Exception thrown when the server disconnects unexpectedly
 */
private class ServerDisconnectedException(
  message: String,
) : Exception(message)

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
  private var heartbeatJob: Job? = null
  private var writeChannel: ByteWriteChannel? = null

  // Track the last time we received a message from the server
  @OptIn(ExperimentalTime::class)
  private var lastMessageTime = Clock.System.now().toEpochMilliseconds()

  @Suppress("ktlint:standard:property-naming")
  // Timeout for server messages (6 seconds)
  private val SERVER_MESSAGE_TIMEOUT = 6_000L

  @Suppress("ktlint:standard:property-naming")
  private val LM_RELAY = "rlys.    conn"

  @Suppress("ktlint:standard:property-naming")
  private val LM_RELAY_FRWD = "rlys.    frwd"

  @Suppress("ktlint:standard:property-naming")
  private val LM_RELAY_RECV = "rlys.    recv"

  //                     "djip.    send"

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

              // Wait for any of the jobs to complete (which would indicate a disconnection)
              val disconnectJob =
                launch {
                  try {
                    // This will suspend until one of the jobs completes
                    acceptJob?.join() ?: respondJob?.join()

                    // If we get here, one of the jobs has completed, which means we're disconnected
                    log(LM_RELAY, "Detected disconnection, will reconnect")
                    connected = false
                    retryCount = 0 // Reset retry count for reconnection
                  } catch (e: Exception) {
                    log(LM_RELAY, "Error waiting for disconnect: ${e.message}")
                  }
                }

              // Wait for the disconnect job to complete
              disconnectJob.join()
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
    heartbeatJob?.cancelAndJoin()
    connectJob?.cancelAndJoin()

    acceptJob = null
    respondJob = null
    heartbeatJob = null
    connectJob = null
    writeChannel = null

    onConnected(false)
  }

  /**
   * Connect to the TCP server and set up message relay
   */
  @OptIn(ExperimentalTime::class)
  private suspend fun connect() =
    coroutineScope {
      log(LM_RELAY, "Connecting to $host:$port")

      val selectorManager = ActorSelectorManager(Dispatchers.IO)
      val socket = aSocket(selectorManager).tcp().connect(host, port)

      log(LM_RELAY, "Connected to $host:$port")

      val receiveChannel = socket.openReadChannel()
      writeChannel = socket.openWriteChannel(autoFlush = true)

      // Initialize the last message time to now
      lastMessageTime = Clock.System.now().toEpochMilliseconds()

      // Launch coroutines for receiving and sending messages
      acceptJob =
        launch(Dispatchers.IO) {
          try {
            accept(receiveChannel)
          } catch (e: Exception) {
            log(LM_RELAY, "Error in accept: ${e.message}")
            if (e is ServerDisconnectedException) {
              // Server disconnected, trigger reconnect
              log(LM_RELAY, "Server disconnected, triggering reconnect")
              throw e
            }
          }
        }

      respondJob =
        launch(Dispatchers.IO) {
          try {
            respond(writeChannel!!)
          } catch (e: Exception) {
            log(LM_RELAY, "Error in respond: ${e.message}")
            if (e is ServerDisconnectedException) {
              // Server disconnected, trigger reconnect
              log(LM_RELAY, "Server disconnected, triggering reconnect")
              throw e
            }
          }
        }

      // Start the heartbeat job to monitor for server inactivity
      heartbeatJob =
        launch(Dispatchers.IO) {
          try {
            monitorServerActivity()
          } catch (e: Exception) {
            log(LM_RELAY, "Error in heartbeat: ${e.message}")
            if (e is ServerDisconnectedException) {
              // Server inactive, trigger reconnect
              log(LM_RELAY, "Server inactive, triggering reconnect")
              throw e
            }
          }
        }
    }

  /**
   * Receive messages from the TCP server and emit them to outStream
   */
  @OptIn(ExperimentalTime::class)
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

          log(LM_RELAY_RECV, "  msg: $message")
          log(LM_RELAY_RECV, "bytes: ${messageBytes.fmtHex()}")
          onConnected(true)

          // Update the last message time
          lastMessageTime = Clock.System.now().toEpochMilliseconds()

          outStream.emit(message)
        } else if (bytesRead == -1) {
          // End of stream reached - server has closed the connection
          log(LM_RELAY, "Server closed the connection, initiating reconnect")
          throw ServerDisconnectedException("Server closed the connection")
        }
      } catch (e: Exception) {
        log(LM_RELAY, "Error reading from server: ${e.message}")
        if (e is ServerDisconnectedException) {
          throw e // Propagate this exception to trigger reconnect
        }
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

        log(LM_RELAY_FRWD, "bytes: ${bytes.fmtHex()}")
      } catch (e: Exception) {
        log(LM_RELAY, "Error writing to server: ${e.message}")
        // If we can't write to the server, it might be disconnected
        throw ServerDisconnectedException("Failed to write to server: ${e.message}")
      }
    }
  }

  /**
   * Monitor server activity and throw ServerDisconnectedException if no messages are received for SERVER_MESSAGE_TIMEOUT
   */
  @OptIn(ExperimentalTime::class)
  private suspend fun monitorServerActivity() {
    log(LM_RELAY, "Starting server activity monitor with timeout of ${SERVER_MESSAGE_TIMEOUT}ms")

    while (scope.isActive) {
      val currentTime = Clock.System.now().toEpochMilliseconds()
      val timeSinceLastMessage = currentTime - lastMessageTime

      if (timeSinceLastMessage > SERVER_MESSAGE_TIMEOUT) {
        log(
          LM_RELAY,
          "No messages received from server for ${timeSinceLastMessage}ms, reconnecting",
        )
        throw ServerDisconnectedException("Server inactive for ${timeSinceLastMessage}ms")
      }

      // Check every second
      delay(1000)
    }
  }
}
