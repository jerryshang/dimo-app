package com.wanontech.dimo.vehicle

import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.PayloadPosition
import dji.v5.manager.aircraft.payload.PayloadCenter
import dji.v5.manager.aircraft.payload.PayloadIndexType
import io.github.aakira.napier.Napier
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow

suspend fun MutableSharedFlow<PackedMessage>.listenOn(position: PayloadPosition) =
  coroutineScope {
    PayloadCenter
      .getInstance()
      .payloadManager[position.djiPayloadIndexType()]
      ?.addPayloadDataListener(
        DjiDataReceiver(this@listenOn, this@coroutineScope),
      )?.also {
        Napier
          .v("Registered listener on ${position.name}")
      }
  }

fun clearListeners() {
  PayloadIndexType.entries.forEach { payloadIndexType ->
    PayloadCenter
      .getInstance()
      .payloadManager[payloadIndexType]
      ?.clearAllPayloadDataListener()
      ?.also {
        Napier.v("Cleared all listeners on ${payloadIndexType.name}")
      }
  }
}
