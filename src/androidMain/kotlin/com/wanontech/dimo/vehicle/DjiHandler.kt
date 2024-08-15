package com.wanontech.dimo.vehicle

import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.MAX_LEN__MSG_CONTENT
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_payload_offline
import com.wanontech.dimo.resources.event_dji_payload_send_error
import com.wanontech.dimo.ui.device.stringRes
import com.wanontech.helper.log
import dji.v5.common.callback.CommonCallbacks
import dji.v5.common.error.IDJIError
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import dji.v5.manager.aircraft.payload.listener.PayloadDataListener
import fmtHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

const val LM_DJI_SEND = "djip.    send"
const val LM_DJI_CALLBACK = "djip.callback"

fun PayloadPosition.djiPayloadIndexType() =
  when (this) {
    PayloadPosition.LEFT_OR_MAIN -> PayloadIndexType.LEFT_OR_MAIN
    PayloadPosition.RIGHT -> PayloadIndexType.RIGHT
    PayloadPosition.UP -> PayloadIndexType.UP
    PayloadPosition.EXTERNAL -> PayloadIndexType.EXTERNAL
  }

class DjiHandler(
  private val inStream: MutableSharedFlow<PackedMessage>,
  private val outStream: SharedFlow<MessageContent>,
  private val rawOutStream: MutableSharedFlow<ByteArray>,
  private val deviceStream: StateFlow<Device>,
  private val moduleStream: StateFlow<Module>,
  prefsStream: StateFlow<UserPreferences>,
  private val em: EventManager,
  private val scope: CoroutineScope,
) : PayloadDataListener {
  private val payloadPositionStream = prefsStream.map { it.module.payloadPosition }.distinctUntilChanged()

  class DjiDataCallback(
    private val em: EventManager,
    private val position: PayloadPosition,
  ) : CommonCallbacks.CompletionCallback {
    override fun onSuccess() {
    }

    override fun onFailure(error: IDJIError) {
      em.post(Event.Type.Warning, Res.string.event_dji_payload_send_error, position.stringRes())
      log("payload error: " + "${error.errorCode()}, ${error.description() ?: ""}")
    }
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  suspend fun send(): Unit =
    outStream
      .map {
        PackedMessage
          .pack(
            it,
            device = deviceStream.value,
            srcModuleType = ModuleType.TERMINAL,
            dstModuleType = if (it is MessageDevice.MessageDeviceOut) ModuleType.DEVICE else moduleStream.value.type,
          ).also {
            log(LM_DJI_SEND, "  full bytes: ${it.encode().fmtHex()}")
          }
      }.map {
        it.slice(MAX_LEN__MSG_CONTENT).also { slices ->
          slices.forEach { log(LM_DJI_SEND, "sliced bytes: ${it.encode().fmtHex()}") }
        }
      }.flatMapConcat { it.asFlow() }
      .map {
        // FIXME if no this map, some value will lose
        log(LM_DJI_SEND, "asflow bytes: ${it.encode().fmtHex()}")
        it
      }.combine(payloadPositionStream) { pm, pp -> Pair(pm, pp) }
      .collect { (pm, pp) ->
        val bytes = pm.encode()
        log(LM_DJI_SEND, "  sent bytes: ${bytes.fmtHex()}")

        val payload = PayloadCenter.getInstance().payloadManager[pp.djiPayloadIndexType()]
        payload?.sendDataToPayload(bytes, DjiDataCallback(em, pp))
          ?: let {
            em.post(
              type = Event.Type.Warning,
              res = Res.string.event_dji_payload_offline,
              pp.stringRes(),
            )
            log(LM_DJI_SEND, "payload error: payload $pp not online")
          }
//        delay(DJI_MESSAGE_INTERVAL.milliseconds)
      }

  @OptIn(ExperimentalCoroutinesApi::class)
  suspend fun sendRaw(): Unit =
    rawOutStream
      .map {
        PackedMessage.pack(
          pack =
            MessagePack(
              deviceId = deviceStream.value.id,
              srcModuleType = ModuleType.TERMINAL,
              dstModuleType = moduleStream.value.type,
            ),
          bodyBytes = it,
        )
      }.map { it.slice(MAX_LEN__MSG_CONTENT) }
      .flatMapConcat { it.asFlow() }
      .combine(payloadPositionStream) { pm, pp -> Pair(pm, pp) }
      .collect { (pm, pp) ->
        val bytes = pm.encode()
        log(LM_DJI_SEND, "bytes: ${bytes.fmtHex()}")

        val payload = PayloadCenter.getInstance().payloadManager[pp.djiPayloadIndexType()]
        payload?.sendDataToPayload(bytes, DjiDataCallback(em, pp))
          ?: let {
            em.post(
              type = Event.Type.Warning,
              res = Res.string.event_dji_payload_offline,
              pp.stringRes(),
            )
            log(LM_DJI_SEND, "payload error: payload $pp not online")
          }
      }

  override fun onDataFromPayloadUpdate(bytes: ByteArray) {
    scope.launch {
      try {
        log(LM_DJI_CALLBACK, "bytes: ${bytes.fmtHex()}")
        val pm = PackedMessage.decode(bytes)
        inStream.emit(pm)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }
}
