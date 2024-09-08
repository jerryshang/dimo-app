package com.wanontech.dimo.vehicle

import com.wanontech.dimo.domain.PackedMessage
import dji.v5.manager.aircraft.payload.listener.PayloadDataListener
import fmtHex
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

class DjiDataListener(
  private val inStream: MutableSharedFlow<PackedMessage>,
) : PayloadDataListener {
  override fun onDataFromPayloadUpdate(bytes: ByteArray) {
    try {
      Napier.v("recv bytes: ${bytes.fmtHex()}")
      val pm = PackedMessage.decode(bytes)
      CoroutineScope(SupervisorJob()).launch {
        inStream.emit(pm)
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
