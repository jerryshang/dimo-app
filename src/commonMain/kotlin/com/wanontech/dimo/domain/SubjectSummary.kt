package com.wanontech.dimo.domain

import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class SubjectSummary(
  val subject: Subject,
  val summaries: Map<@Contextual Uuid, MetricSummary>,
) {
  val total: Int
    get() = summaries.values.sumOf { it.total }
}
