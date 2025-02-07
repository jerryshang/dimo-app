package com.wanontech.dimo.cloud

import com.wanontech.dimo.domain.Metric
import kotlin.uuid.Uuid

actual class MqttCloudDataService actual constructor(
  host: String,
  port: Int,
  topic: String,
  username: String?,
  password: String?,
) : CloudDataService {
  actual override suspend fun uploadMetrics(
    metrics: List<Metric>,
    callback: (Uuid, Boolean) -> Unit,
  ) {
    TODO("Not yet implemented")
  }
}
