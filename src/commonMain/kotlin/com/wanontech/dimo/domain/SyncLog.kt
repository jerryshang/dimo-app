package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

data class SyncLog(
  val id: Uuid,
  val metricId: Uuid,
  val dest: String,
  val state: SyncState,
  val t: Instant = Clock.System.now(),
) {
  enum class SyncState {
    Ready,
    Done,
    Failed,
    ;

    companion object {
      fun of(code: String?) = entries.firstOrNull { it.name.uppercase() == code?.uppercase() } ?: Ready
    }
  }

  companion object
}
