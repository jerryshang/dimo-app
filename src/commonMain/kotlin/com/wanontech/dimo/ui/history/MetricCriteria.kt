package com.wanontech.dimo.ui.history

import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class MetricCriteria
  @OptIn(ExperimentalTime::class)
  constructor(
    /**
     * mission_id in
     */
    val missionIds: List<Uuid> = listOf(),
    /**
     * ein like
     */
    val ein: String = "",
    /**
     * t between
     */
    val from: Instant = Instant.DISTANT_PAST,
    val until: Instant = Instant.DISTANT_FUTURE,
  )
