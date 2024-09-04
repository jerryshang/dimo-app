package com.wanontech.dimo.module

import com.wanontech.dimo.domain.ModuleType

sealed interface ModuleProvider {
  val name: String

  /**
   * Determined from message pack
   */
  data object Unspecified : ModuleProvider {
    override val name: String
      get() = "Unspecified"
  }

  /**
   * for direct/mock channel
   */
  sealed class Alpha : ModuleProvider {
    companion object : ModuleProvider {
      override val name: String
        get() = "Alpha"
    }
  }

  data object Tdd : Alpha() {
    override val name: String
      get() = "Tdd"
  }

  data object Fdd : Alpha() {
    override val name: String
      get() = "Fdd"
  }

  /**
   * for direct/mock channel
   */
  data object Beta : ModuleProvider {
    override val name: String
      get() = "Beta"
  }

  companion object {
    fun of(name: String?): ModuleProvider = listOf(Alpha, Tdd, Fdd, Beta).firstOrNull { it.name == name } ?: Unspecified

    val mockable = listOf(Tdd, Fdd, Beta)
  }
}

val ModuleProvider.type: ModuleType
  get() =
    when (this) {
      ModuleProvider.Fdd -> ModuleType.FDD
      ModuleProvider.Tdd -> ModuleType.TDD
      ModuleProvider.Beta -> ModuleType.BETA
      ModuleProvider.Alpha -> ModuleType.ALPHA
      ModuleProvider.Unspecified -> ModuleType.Unspecified
    }
