package com.wanontech.dimo.module

object SignalHelper {
  /**
   * origin: MessageMeasInfoRpt.measureValue
   */
  fun normalizeBeta(origin: Int?): SignalStrength =
    when (origin) {
      in 100..0x7F -> SignalStrength.Strong
      in 40..99 -> SignalStrength.Normal
      in 1..39 -> SignalStrength.Weak
      0 -> SignalStrength.Lost
      else -> SignalStrength.Unknown
    }
}
