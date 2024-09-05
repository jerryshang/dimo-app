package com.wanontech.dimo.vehicle

import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_payload_listened
import com.wanontech.dimo.ui.device.stringRes
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.coroutineScope

suspend fun feedFromAllPayload(
  em: EventManager,
  listener: DjiDataReceiver,
) = coroutineScope {
  PayloadIndexType.entries.forEach { payloadIndexType ->
    PayloadCenter
      .getInstance()
      .payloadManager[payloadIndexType]
      ?.addPayloadDataListener(listener)
      ?.also {
        Napier
          .v("Registered listener on ${payloadIndexType.name}")
      }
    em.post(Event.Type.Info, "registered listener on all payloads.")
  }
}

suspend fun listenOnPayload(
  position: PayloadPosition,
  em: EventManager,
  listener: DjiDataReceiver,
) = coroutineScope {
  clearPayloadListeners(em)
  PayloadCenter
    .getInstance()
    .payloadManager[position.djiPayloadIndexType()]
    ?.addPayloadDataListener(listener)
    ?.also {
      em.post(Event.Type.Info, Res.string.event_dji_payload_listened, position.stringRes())
      Napier
        .v("Registered listener on ${position.name}")
    }
}

fun clearPayloadListeners(em: EventManager) {
  Napier.v("Cleared all listeners on each payload location.")
  PayloadIndexType.entries.forEach { payloadIndexType ->
    PayloadCenter
      .getInstance()
      .payloadManager[payloadIndexType]
      ?.clearAllPayloadDataListener()
  }
}
