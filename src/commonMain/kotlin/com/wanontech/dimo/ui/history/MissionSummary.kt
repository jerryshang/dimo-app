package com.wanontech.dimo.ui.history

import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class MissionSummary
  @OptIn(ExperimentalTime::class)
  constructor(
    val id: Uuid,
    val t: Instant,
    val tMin: Instant,
    val tMax: Instant,
    val total: Long,
  )
