package com.wanontech.dimo.vehicle

import com.wanontech.dimo.domain.PayloadPosition

expect suspend fun reListenOn(position: PayloadPosition)

expect fun clearPayloadListeners()
