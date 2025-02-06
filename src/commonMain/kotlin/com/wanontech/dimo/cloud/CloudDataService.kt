package com.wanontech.dimo.cloud

import com.wanontech.dimo.domain.Metric

interface CloudDataService {
  suspend fun uploadMetrics(metrics: List<Metric>): Boolean
}
