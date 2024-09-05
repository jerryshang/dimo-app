package com.wanontech.dimo.vehicle

import com.wanontech.dimo.domain.PackedMessage
import dji.v5.manager.aircraft.payload.listener.PayloadDataListener
import fmtHex
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

class DjiDataReceiver(
  private val inStream: MutableSharedFlow<PackedMessage>,
  private val scope: CoroutineScope,
) : PayloadDataListener {
  override fun onDataFromPayloadUpdate(bytes: ByteArray) {
    try {
      Napier.v("recv bytes: ${bytes.fmtHex()}")
      val pm = PackedMessage.decode(bytes)
      scope.launch {
        inStream.emit(pm)
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }
}
