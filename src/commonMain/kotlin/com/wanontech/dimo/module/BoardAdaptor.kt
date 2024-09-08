package com.wanontech.dimo.module

import com.wanontech.dimo.domain.PayloadPosition

sealed interface BoardAdaptor {
  /**
   * System determined
   */
  data object Idle : BoardAdaptor

  sealed interface Payload : BoardAdaptor {
    companion object : BoardAdaptor
  }

  /**
   * Dji psdk, for android app
   */
  data class Dji(
    val payloadPosition: PayloadPosition = PayloadPosition.Unspecified,
  ) : Payload

  /**
   * tcp connect, for desktop app
   */
  data object Direct : BoardAdaptor

  /**
   * mock from user preferences
   */
  data object Mock : BoardAdaptor
}
