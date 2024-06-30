package com.wanontech.dimo.module

import com.wanontech.dimo.MAC_DUMMY
import com.wanontech.helper.dummyEarfcn
import com.wanontech.helper.dummySignalLevel
import kotlinx.serialization.Serializable

@Serializable
data class ModuleExt(
  val moduleId: String = MAC_DUMMY,
  val earfcn: Int = dummyEarfcn,
  val signalStrength: Int = dummySignalLevel,
) {
  companion object {
    val None = ModuleExt()
  }
}
