package com.wanontech.dimo.domain

import com.wanontech.helper.dummySsi

data class EinSummary(
  val ein: String,
  val lastLocation: Location,
  val avgSsi: Float = dummySsi,
  val total: Int = 0,
) {
  companion object
}
