package com.wanontech.dimo

import com.wanontech.helper.id
import ulid.ULID
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Event(
  val message: String,
  val id: Uuid = id(),
  val level: Level = Level.Info,
  val detail: String? = null,
  val mode: Mode = Mode.Both,
  val mergeable: Boolean = false,
  val state: State = State.None,
  val occurs: Int = 1,
) {
  @OptIn(ExperimentalTime::class)
  val t: Instant
    get() = Instant.fromEpochMilliseconds(ULID.fromBytes(id.toByteArray()).timestamp)

  enum class Level {
    Debug,
    Info,
    Warning,
    Error,
  }

  /**
   * for mode = Normal/Transient only
   */
  enum class State {
    None,
    Unread,
    Read,
  }

  enum class Mode {
    /**
     * toast and log
     */
    Both,

    /**
     * toast only
     */
    Transient,

    /**
     * log only
     */
    Silent,
  }
}
