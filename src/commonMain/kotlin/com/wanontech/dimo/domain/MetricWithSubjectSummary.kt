package com.wanontech.dimo.domain

import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummySsi
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class MetricWithSubjectSummary(
  val ein: String = dummyEin,
  val subject: Subject? = null,
  val records: List<Metric>,
) {
  val total: Int = records.size
  val lastT: Instant = records.maxOf { it.t }
  val lastSsi: Float = records.maxBy { it.t }.ssi
  val avgSsi: Float =
    records.filter { it.ssi >= 0 }.let {
      if (it.isEmpty()) dummySsi else (it.sumOf { m -> m.ssi.toDouble() }.toFloat() / it.size)
    }

  companion object
}
