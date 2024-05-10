package com.wanontech.dimo.domain

data class EinSummary(
  val ein: String,
  val lastLocation: Location,
  val avgSi: Int = -1,
  val total: Int = 0,
) {
  companion object {
  }
}
