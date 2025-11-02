package com.wanontech.dimo.vehicle

import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_payload_listened
import com.wanontech.dimo.ui.home.stringRes
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import io.github.aakira.napier.Napier
import org.koin.core.context.GlobalContext

actual suspend fun reListenOn(position: PayloadPosition) {
  try {
    val listener: DjiDataListener = GlobalContext.get().get()
    val em: EventManager = GlobalContext.get().get()
    clearPayloadListeners()
    PayloadCenter
      .getInstance()
      .payloadManager[position.djiPayloadIndexType()]
      ?.addPayloadDataListener(listener)
      ?.also {
        em.notify(
          Event.Level.Info,
          Res.string.event_dji_payload_listened,
          position.stringRes(),
        )
        Napier.v("Registered listener on ${position.name}")
      }
  } catch (e: Exception) {
    Napier.e("Failed to register DJI payload listener for $position: ${e.message}", e)
    GlobalContext.get().get<EventManager>().notify(
      Event.Level.Warning,
      "Failed to register DJI payload listener. DJI SDK may not be available.",
    )
  }
}

actual fun clearPayloadListeners() {
  try {
    Napier.v("Cleared all listeners on each payload location.")
    PayloadIndexType.entries.forEach { payloadIndexType ->
      PayloadCenter
        .getInstance()
        .payloadManager[payloadIndexType]
        ?.clearAllPayloadDataListener()
    }
  } catch (e: Exception) {
    Napier.e("Failed to clear DJI payload listeners: ${e.message}", e)
  }
}
