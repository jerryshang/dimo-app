package com.wanontech.dimo.vehicle

import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.device.DataSender
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_payload_offline
import com.wanontech.dimo.ui.home.stringRes
import com.wanontech.helper.log
import dji.v5.manager.aircraft.payload.PayloadCenter
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class DjiDataSender(
  private val payloadPosition: PayloadPosition,
) : DataSender,
  KoinComponent {
  private val eventManager by inject<EventManager>()

  override fun send(bytes: ByteArray) {
    try {
      PayloadCenter
        .getInstance()
        .payloadManager[payloadPosition.djiPayloadIndexType()]
        ?.sendDataToPayload(
          bytes,
          DjiDataCallback(payloadPosition),
        )
        ?: let {
          eventManager.post(
            level = Event.Level.Warning,
            message = Res.string.event_dji_payload_offline,
            payloadPosition.stringRes(),
          )
          log(LM_DJI_SEND, "payload error: payload $payloadPosition not online")
        }
    } catch (e: Exception) {
      log(LM_DJI_SEND, "DJI SDK error when sending data: ${e.message}")
      eventManager.post(
        level = Event.Level.Error,
        message = "Failed to send data via DJI SDK. DJI may not be available.",
      )
    }
  }
}
