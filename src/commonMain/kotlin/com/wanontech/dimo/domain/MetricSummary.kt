package com.wanontech.dimo.domain

import com.wanontech.helper.dummySsi
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Serializable
data class MetricSummary
  @OptIn(ExperimentalTime::class)
  constructor(
    val total: Int,
    @Contextual
    val lastT: Instant,
    val lastSsi: Float,
    val avgSsi: Float,
    val lastBoardExt: String? = null,
  ) {
    companion object {
      @OptIn(ExperimentalTime::class)
      val None = MetricSummary(0, Instant.DISTANT_PAST, dummySsi, dummySsi)
    }
  }
