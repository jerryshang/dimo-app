package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid
import kotlinx.datetime.Instant

data class Metric(
  val id: Uuid,
  val t: Instant,
  val ein: String,
  val signalLevel: Int? = null,
  val latitude: Float? = Float.NaN,
  val longitude: Float? = Float.NaN,
  val altitude: Float? = Float.NaN,
  val moduleId: String? = null,
  val rfLevel: Int? = null,
  val vehicleExt: String? = null,
  val moduleExt: String? = null,
) {
  companion object
}
