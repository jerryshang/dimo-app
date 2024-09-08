package com.wanontech.dimo.module

import com.wanontech.dimo.domain.ModuleType

sealed interface BoardType {
  val name: String

  /**
   * Determined from message pack
   */
  data object Unspecified : BoardType {
    override val name: String
      get() = "Unspecified"
  }

  /**
   * for direct/mock channel
   */
  sealed class Alpha : BoardType {
    companion object : BoardType {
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
  data object Beta : BoardType {
    override val name: String
      get() = "Beta"
  }

  companion object {
    fun of(name: String?): BoardType = listOf(Alpha, Tdd, Fdd, Beta).firstOrNull { it.name == name } ?: Unspecified

    val mockable = listOf(Tdd, Fdd, Beta)
  }
}

val BoardType.type: ModuleType
  get() =
    when (this) {
      BoardType.Fdd -> ModuleType.FDD
      BoardType.Tdd -> ModuleType.TDD
      BoardType.Beta -> ModuleType.BETA
      BoardType.Alpha -> ModuleType.ALPHA
      BoardType.Unspecified -> ModuleType.Unspecified
    }
