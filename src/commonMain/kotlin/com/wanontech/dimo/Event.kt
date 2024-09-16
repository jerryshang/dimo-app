package com.wanontech.dimo

import com.benasher44.uuid.Uuid
import com.benasher44.uuid.uuidOf
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import ulid.ULID

data class Event(
  val message: String,
  val t: Instant = Clock.System.now(),
  val level: Level = Level.Info,
  val repeats: Int = 1,
  val id: Uuid = uuidOf(ULID.nextULID().toBytes()),
  val state: State = State.New,
) {
  enum class Level {
    Success,
    Info,
    Warning,
    Failed,
  }

  enum class State {
    None,
    New,
    Read,
  }
}
