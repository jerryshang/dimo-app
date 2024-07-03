package com.wanontech.dimo.ui.history

import com.benasher44.uuid.Uuid
import kotlinx.datetime.Instant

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
