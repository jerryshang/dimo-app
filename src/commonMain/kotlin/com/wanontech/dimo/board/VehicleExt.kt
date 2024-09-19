package com.wanontech.dimo.board

import com.wanontech.dimo.MAC_DUMMY
import kotlinx.serialization.Serializable

@Serializable
data class VehicleExt(
  val droneSn: String = MAC_DUMMY,
  val height: Float = Float.NaN,
) {
  companion object {
    val None = VehicleExt()
  }
}
