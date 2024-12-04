package com.wanontech.dimo.vehicle

import com.wanontech.dimo.domain.PackedMessage
import dji.v5.manager.aircraft.payload.listener.PayloadDataListener
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

object DjiDataListener : PayloadDataListener, KoinComponent {
  private val inStream by inject<MutableSharedFlow<PackedMessage>>()

  override fun onDataFromPayloadUpdate(bytes: ByteArray) {
    try {
      val pm = PackedMessage.decode(bytes)
      CoroutineScope(SupervisorJob()).launch {
        inStream.emit(pm)
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
