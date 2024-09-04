package com.wanontech.dimo.vehicle

import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_payload_listened
import com.wanontech.dimo.ui.device.stringRes
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow

suspend fun MutableSharedFlow<PackedMessage>.feedFromPayload(
  position: PayloadPosition,
  em: EventManager,
) = coroutineScope {
  PayloadCenter
    .getInstance()
    .payloadManager[position.djiPayloadIndexType()]
    ?.addPayloadDataListener(
      DjiDataReceiver(this@feedFromPayload, this@coroutineScope),
    )?.also {
      em.post(Event.Type.Info, Res.string.event_dji_payload_listened, position.stringRes())
      Napier
        .v("Registered listener on ${position.name}")
    }
}

fun clearPayloadListeners() {
  Napier.v("Cleared all listeners on each payload location.")
  PayloadIndexType.entries.forEach { payloadIndexType ->
    PayloadCenter
      .getInstance()
      .payloadManager[payloadIndexType]
      ?.clearAllPayloadDataListener()
  }
}
