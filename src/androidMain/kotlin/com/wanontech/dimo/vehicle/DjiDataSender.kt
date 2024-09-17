package com.wanontech.dimo.vehicle

import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.device.DataSender
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_payload_offline
import com.wanontech.dimo.ui.device.stringRes
import com.wanontech.helper.log
import dji.v5.manager.aircraft.payload.PayloadCenter

class DjiDataSender(
  private val em: EventManager,
  private val payloadPosition: PayloadPosition,
) : DataSender {
  override fun send(bytes: ByteArray) {
    PayloadCenter
      .getInstance()
      .payloadManager[payloadPosition.djiPayloadIndexType()]
      ?.sendDataToPayload(
        bytes,
        DjiDataCallback(em, payloadPosition),
      )
      ?: let {
        em.post(
          level = Event.Level.Warning,
          message = Res.string.event_dji_payload_offline,
          payloadPosition.stringRes(),
        )
        log(LM_DJI_SEND, "payload error: payload $payloadPosition not online")
      }
  }
}
