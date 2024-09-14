package com.wanontech.dimo.domain

import com.wanontech.helper.dummySsi
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class MetricSummary(
  val total: Int,
  val lastT: Instant,
  val lastSsi: Float,
  val avgSsi: Float,
  val lastBoardExt: String? = null,
) {
  companion object {
    val None = MetricSummary(0, Instant.DISTANT_PAST, dummySsi, dummySsi)
  }
}
