package com.wanontech.dimo.vehicle

import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_dji_payload_send_error
import com.wanontech.dimo.ui.device.stringRes
import com.wanontech.helper.log
import dji.v5.common.callback.CommonCallbacks
import dji.v5.common.error.IDJIError

class DjiDataCallback(
  private val em: EventManager,
  private val position: PayloadPosition,
) : CommonCallbacks.CompletionCallback {
  override fun onSuccess() {
  }

  override fun onFailure(error: IDJIError) {
    em.post(Event.Level.Warning, Res.string.event_dji_payload_send_error, position.stringRes())
    log("payload error: " + "${error.errorCode()}, ${error.description() ?: ""}")
  }
}
