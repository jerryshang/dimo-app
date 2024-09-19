package com.wanontech.dimo.module

import com.wanontech.dimo.MAC_DUMMY
import com.wanontech.dimo.domain.MountableType
import com.wanontech.helper.dummyEarfcn
import com.wanontech.helper.dummySsi
import kotlinx.serialization.Serializable

@Serializable
data class ModuleExt(
  val type: MountableType,
  val moduleId: String = MAC_DUMMY,
  val earfcn: Int = dummyEarfcn,
  val ssi: Float = dummySsi,
  val ssiDl: Float = 0.0f,
  val ssiUl: Float = 0.0f,
) {
  companion object {
    val None = ModuleExt(MountableType.Unspecified)
  }
}
