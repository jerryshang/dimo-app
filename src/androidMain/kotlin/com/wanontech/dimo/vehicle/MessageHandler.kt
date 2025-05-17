package com.wanontech.dimo.vehicle

import com.wanontech.dimo.MAX_LEN__MSG_CONTENT
import com.wanontech.dimo.board.BoardAdaptor
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.helper.log
import dji.v5.manager.aircraft.payload.PayloadIndexType
import fmtHex
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

const val LM_DJI_SEND = "djip.    send"
const val LM_DJI_CALLBACK = "djip.callback"

fun PayloadPosition.djiPayloadIndexType() =
  when (this) {
    PayloadPosition.LEFT_OR_MAIN -> PayloadIndexType.LEFT_OR_MAIN
    PayloadPosition.RIGHT -> PayloadIndexType.RIGHT
    PayloadPosition.UP -> PayloadIndexType.UP
    PayloadPosition.EXTERNAL -> PayloadIndexType.EXTERNAL
    PayloadPosition.Unspecified -> PayloadIndexType.LEFT_OR_MAIN
  }

open class MessageHandler : KoinComponent {
  private val outStream: MutableSharedFlow<MessageContent> by inject(named("out"))
  private val rawOutStream: MutableSharedFlow<ByteArray> by inject(named("rawOut"))
  private val deviceStream: MutableStateFlow<Device> by inject(named("device"))
  private val boardStream: MutableStateFlow<Board> by inject(named("board"))
  private val boardConfigStream: MutableStateFlow<BoardConfig> by inject(named("boardConfig"))

  // merge out and raw stream for sending
  @OptIn(ExperimentalCoroutinesApi::class)
  private val packedMessageStream =
    merge(
      outStream
        .map {
          PackedMessage.pack(
            content = it,
            device = deviceStream.value,
            srcMountableType = MountableType.Terminal,
            dstMountableType = if (it is MessageDevice.MessageDeviceOut) MountableType.Device else boardStream.value.type,
          )
        },
      rawOutStream
        .map {
          PackedMessage.pack(
            pack =
              MessagePack(
                deviceId = deviceStream.value.id,
                srcMountableType = MountableType.Terminal,
                dstMountableType = boardStream.value.type,
              ),
            bodyBytes = it,
          )
        },
    ).map {
      it.slice(MAX_LEN__MSG_CONTENT)
    }.flatMapConcat { slices ->
      // Use flow builder to ensure all slices are emitted in order
      flow {
        for (slice in slices) {
          emit(slice)
          // Add a small delay to ensure proper ordering
          delay(5)
        }
      }
    }

  suspend fun handle() =
    coroutineScope {
      packedMessageStream
        .combine(boardConfigStream) { packedMessage, boardConfig ->
          Pair(packedMessage, boardConfig)
        }.collect { (packedMessage, cfg) ->
          val bytes = packedMessage.encode()
          if (cfg.adaptor is BoardAdaptor.Dji &&
            cfg.mockMode != MockMode.Demonstration
          ) {
            val payloadPosition = cfg.adaptor.payloadPosition
            log(LM_DJI_SEND, "  sent bytes: ${bytes.fmtHex()}")

            DjiDataSender(payloadPosition).send(bytes)
          } else if (cfg.adaptor == BoardAdaptor.Mock) {
          }
        }
    }
}
