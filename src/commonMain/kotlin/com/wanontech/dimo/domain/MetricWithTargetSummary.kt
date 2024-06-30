package com.wanontech.dimo.domain

import com.wanontech.helper.dummyEin
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class MetricWithTargetSummary(
  val ein: String = dummyEin,
  val target: Target? = null,
  val records: List<Metric>,
) {
  val total: Int = records.size
  val lastT: Instant = records.maxOf { it.t }
  val lastSi: Int = records.maxBy { it.t }.si
  val avgSi: Int =
    records.filter { it.si >= 0 }.let { if (it.isEmpty()) -1 else it.sumOf { it.si } / it.size }

  companion object {
  }
}
