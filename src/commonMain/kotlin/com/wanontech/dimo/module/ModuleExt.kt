package com.wanontech.dimo.module

import com.wanontech.dimo.MAC_DUMMY
import kotlinx.serialization.Serializable

@Serializable
data class ModuleExt(
  val moduleId: String = MAC_DUMMY,
  /**
   * dlearfcn
   */
  val earfcn: Int = 0,
//  val rfLevel: Int = 0,
)
