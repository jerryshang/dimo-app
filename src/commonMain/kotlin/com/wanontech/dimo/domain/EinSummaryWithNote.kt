package com.wanontech.dimo.domain

import kotlin.time.ExperimentalTime
import kotlin.time.Instant

data class EinSummaryWithNote
  @OptIn(ExperimentalTime::class)
  constructor(
    val ein: String,
    val note: String?,
    val lastSeen: Instant,
    val total: Long = 0,
  )
