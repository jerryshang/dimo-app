package com.wanontech.dimo.vehicle

import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.module.beta.enb.MessageSysInitSuccInd
import com.wanontech.dimo.module.beta.lmt.MessageSysInitSuccRsp
import com.wanontech.helper.log
import dji.v5.common.callback.CommonCallbacks
import dji.v5.common.error.IDJIError
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import dji.v5.manager.aircraft.payload.listener.PayloadDataListener
import fmtHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

val djiDataCallback =
  object : CommonCallbacks.CompletionCallback {
    override fun onSuccess() {
    }

    override fun onFailure(error: IDJIError) {
      log("payload error: " + "${error.errorCode()}, ${error.description() ?: ""}")
    }
  }

val payload = PayloadCenter.getInstance().payloadManager[PayloadIndexType.LEFT_OR_MAIN]

class DjiHandler(
  private val inStream: MutableSharedFlow<PackedMessage>,
  private val outStream: SharedFlow<MessageContent>,
  private val deviceStream: StateFlow<Device>,
  private val scope: CoroutineScope,
) : PayloadDataListener {
  suspend fun send(): Nothing {
    outStream.collect { content ->
      PackedMessage.pack(
        content,
        device = deviceStream.value,
        srcModuleType = ModuleType.TERMINAL,
        dstModuleType = ModuleType.BETA,
      ).let { pm ->
        if (pm.content !is MessageDevice.MessageDeviceOut && pm.content !is MessageSysInitSuccRsp) {
          log("DjiHandler.send", pm.toString())
        }
        payload?.sendDataToPayload(pm.encode(), djiDataCallback)
          ?: log("payload error: " + "payload not online")
      }
    }
  }

  override fun onDataFromPayloadUpdate(bytes: ByteArray) {
    scope.launch {
      try {
        val pm = PackedMessage.decode(bytes)
        if (pm.content !is MessageDevice.MessageDeviceIn &&
          pm.content !is MessageSysInitSuccInd &&
          pm.content !is MessageContent.Segment
        ) {
          log("DjiHandler.onDataFromPayload", "bytes: ${bytes.fmtHex()}")
          log("DjiHandler.onDataFromPayload", "decoded: $pm")
        }
        inStream.emit(pm)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }
}
