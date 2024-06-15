package com.wanontech.dimo.vehicle

import com.wanontech.dimo.MAX_LEN__MSG_CONTENT
import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import segment

val djiDataCallback =
  object : CommonCallbacks.CompletionCallback {
    override fun onSuccess() {
    }

    override fun onFailure(error: IDJIError) {
      log("payload error: " + "${error.errorCode()}, ${error.description() ?: ""}")
    }
  }

val payloads =
  listOf(
    PayloadCenter.getInstance().payloadManager[PayloadIndexType.LEFT_OR_MAIN],
    PayloadCenter.getInstance().payloadManager[PayloadIndexType.UP],
  )

class DjiHandler(
  private val inStream: MutableSharedFlow<PackedMessage>,
  private val outStream: SharedFlow<MessageContent>,
  private val deviceStream: StateFlow<Device>,
  private val moduleStream: StateFlow<Module>,
  private val scope: CoroutineScope,
) : PayloadDataListener {
  @OptIn(ExperimentalCoroutinesApi::class)
  suspend fun send(): Unit =
    outStream
      .map {
        PackedMessage.pack(
          it,
          device = deviceStream.value,
          srcModuleType = ModuleType.TERMINAL,
          dstModuleType = if (it is MessageDevice.MessageDeviceOut) ModuleType.DEVICE else moduleStream.value.type,
        )
      }.map { it.slice(MAX_LEN__MSG_CONTENT) }
      .flatMapConcat { it.asFlow() }
      .collect { pm ->
//        log("DjiHandler.send: pm ::", pm.toString())
        val bytes = pm.content.encode()
        log(
          "DjiHandler.send: hex::",
          "type: ${bytes.segment(2, 2).fmtHex()}, " +
            "size: ${bytes.size}, " +
            "bytes: ${pm.content.encode().fmtHex()}",
        )

        if (pm.content !is MessageDevice.MessageDeviceOut &&
          pm.content !is MessageSysInitSuccRsp &&
          (pm.content is MessageAlpha && (pm.content as MessageAlpha).header.type != RecvPktType.RecvHeartBeatCnf)
        ) {
          log("DjiHandler.send", pm.toString())
        }

        payloads.forEach {
          it?.sendDataToPayload(pm.encode(), djiDataCallback)
            ?: log("payload error: " + "payload not online")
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
