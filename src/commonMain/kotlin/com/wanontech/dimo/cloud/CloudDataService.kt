package com.wanontech.dimo.cloud

import com.wanontech.dimo.domain.Metric
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface CloudDataService {
  @OptIn(ExperimentalUuidApi::class)
  suspend fun uploadMetrics(
    metrics: List<Metric>,
    callback: (Uuid, Boolean) -> Unit,
  )
}
