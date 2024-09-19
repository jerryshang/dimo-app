package com.wanontech.dimo.vehicle

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.MAX_LEN__MSG_CONTENT
import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.module.BoardAdaptor
import com.wanontech.dimo.module.BoardConfig
import com.wanontech.dimo.module.MockMode
import com.wanontech.helper.log
import dji.v5.manager.aircraft.payload.PayloadIndexType
import fmtHex
import io.github.aakira.napier.Napier
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge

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

open class MessageHandler(
  outStream: SharedFlow<MessageContent>,
  rawOutStream: MutableSharedFlow<ByteArray>,
  private val deviceStream: StateFlow<Device>,
  private val boardStream: StateFlow<Board>,
  private val boardConfigStream: StateFlow<BoardConfig>,
  private val em: EventManager,
) {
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
    }.flatMapConcat { it.asFlow() }

  suspend fun handle() =
    coroutineScope {
      packedMessageStream
        .combine(boardConfigStream) { packedMessage, boardConfig ->
          Pair(packedMessage, boardConfig)
        }.collect { (packedMessage, cfg) ->
          Napier.v(
            "module: ${cfg.adaptor}, " +
              "mode: ${cfg.mountableType}, " +
              "message: ${packedMessage.encode().fmtHex()}",
          )
          val bytes = packedMessage.encode()
          if (cfg.adaptor is BoardAdaptor.Dji &&
            cfg.mockMode != MockMode.Demonstration
          ) {
            val payloadPosition = cfg.adaptor.payloadPosition
            log(LM_DJI_SEND, "  sent bytes: ${bytes.fmtHex()}")

            DjiDataSender(em, payloadPosition).send(bytes)
          } else if (cfg.adaptor == BoardAdaptor.Mock) {
          }
        }
    }
}
