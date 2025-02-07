package com.wanontech.dimo.ui.history

import kotlinx.datetime.Instant
import kotlin.uuid.Uuid

data class MetricCriteria(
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
