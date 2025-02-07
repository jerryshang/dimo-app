package com.wanontech.dimo.ui.history

import kotlinx.datetime.Instant
import kotlin.uuid.Uuid

data class MissionSummary(
  val id: Uuid,
  val t: Instant,
  val tMin: Instant,
  val tMax: Instant,
  val total: Long,
)
