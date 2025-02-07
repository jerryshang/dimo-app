package com.wanontech.dimo.cloud

import com.wanontech.dimo.domain.Metric
import kotlin.uuid.Uuid

expect class MqttCloudDataService(
  host: String,
  port: Int,
  topic: String,
  username: String? = null,
  password: String? = null,
) : CloudDataService {
  override suspend fun uploadMetrics(
    metrics: List<Metric>,
    callback: (Uuid, Boolean) -> Unit,
  )
}
