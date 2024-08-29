package com.wanontech.dimo.vehicle

import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.helper.log
import dji.v5.manager.aircraft.payload.listener.PayloadDataListener
import fmtHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.launch

class DjiDataReceiver(
  private val inStream: MutableSharedFlow<PackedMessage>,
  private val scope: CoroutineScope,
) : PayloadDataListener {
  override fun onDataFromPayloadUpdate(bytes: ByteArray) {
    scope.launch {
      try {
        log(LM_DJI_CALLBACK, "bytes: ${bytes.fmtHex()}")
        val pm = PackedMessage.decode(bytes)
        inStream.emit(pm)
      } catch (e: Exception) {
        e.printStackTrace()
      }
    }
  }
}
