package com.wanontech.dimo.domain

import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class SyncLog
  @OptIn(ExperimentalTime::class)
  constructor(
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
