package com.wanontech.dimo

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

data class Event(
  val message: String,
  val t: Instant = Clock.System.now(),
  val type: Type = Type.Info,
  val repeats: Int = 1,
) {
  enum class Type {
    Success,
    Info,
    Warning,
    Failed,
  }
}
