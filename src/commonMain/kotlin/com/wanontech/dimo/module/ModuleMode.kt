package com.wanontech.dimo.module

import com.wanontech.dimo.domain.ModuleType

sealed interface ModuleMode {
  /**
   * Determined from message pack
   */
  data object Unspecified : ModuleMode

  /**
   * for direct/mock channel
   */
  sealed class Alpha : ModuleMode {
    companion object : ModuleMode {
    }
  }

  data object Tdd : Alpha()

  data object Fdd : Alpha()

  /**
   * for direct/mock channel
   */
  data object Beta : ModuleMode

  companion object {
    val mockable = listOf(Unspecified, Alpha, Beta)
  }
}

val ModuleMode.type: ModuleType
  get() =
    when (this) {
      ModuleMode.Fdd -> ModuleType.FDD
      ModuleMode.Tdd -> ModuleType.TDD
      ModuleMode.Beta -> ModuleType.BETA
      ModuleMode.Alpha -> ModuleType.ALPHA
      ModuleMode.Unspecified -> ModuleType.Unspecified
    }
