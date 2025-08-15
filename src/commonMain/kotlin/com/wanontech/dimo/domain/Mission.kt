package com.wanontech.dimo.domain

import com.wanontech.helper.dummyUuid
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class Mission
  @OptIn(ExperimentalTime::class)
  constructor(
    val id: Uuid,
    val t: Instant = Clock.System.now(),
  ) {
    companion object {
      @OptIn(ExperimentalTime::class)
      val None = Mission(dummyUuid)
    }
  }
