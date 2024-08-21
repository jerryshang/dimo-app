package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
data class SubjectSummary(
  val subject: Subject,
  val summaries: Map<@Contextual Uuid, MetricSummary>,
) {
  val total: Int
    get() = summaries.values.sumOf { it.total }
}
