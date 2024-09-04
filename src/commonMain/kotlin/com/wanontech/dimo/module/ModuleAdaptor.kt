package com.wanontech.dimo.module

import com.wanontech.dimo.domain.PayloadPosition

sealed interface ModuleAdaptor {
  /**
   * System determined
   */
  data object Idle : ModuleAdaptor

  sealed interface Payload : ModuleAdaptor {
    companion object : ModuleAdaptor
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
  data object Direct : ModuleAdaptor

  /**
   * mock from user preferences
   */
  data object Mock : ModuleAdaptor
}
