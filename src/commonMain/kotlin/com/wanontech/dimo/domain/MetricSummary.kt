package com.wanontech.dimo.domain

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class MetricSummary(
  val total: Int,
  val lastT: Instant,
  val lastSi: Int,
  val avgSi: Int,
) {
  companion object {
    val None = MetricSummary(0, Instant.DISTANT_PAST, -1, -1)
  }
}
