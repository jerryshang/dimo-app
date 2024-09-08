package com.wanontech.dimo.vehicle

import com.wanontech.dimo.domain.PayloadPosition
import io.github.aakira.napier.Napier

actual suspend fun reListenOn(position: PayloadPosition) {
  Napier.v("listenOnPayload, dummy function for desktop")
}

actual fun clearPayloadListeners() {
  Napier.v("clearPayloadListeners, dummy function for desktop")
}
