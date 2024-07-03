package com.wanontech.dimo.ui.history

import com.benasher44.uuid.Uuid
import kotlinx.datetime.Instant

data class MissionSummary(
  val id: Uuid,
  val t: Instant,
  val tMin: Instant,
  val tMax: Instant,
  val total: Long,
)
