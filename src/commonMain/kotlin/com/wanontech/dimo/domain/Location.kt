package com.wanontech.dimo.domain

import kotlinx.datetime.Instant

data class Location(
  val t: Instant,
  val latitude: Float,
  val longitude: Float,
  val altitude: Float,
) {
  companion object {
    val None =
      Location(
        t = Instant.DISTANT_PAST,
        latitude = Float.NaN,
        longitude = Float.NaN,
        altitude = Float.NaN,
      )
  }
}
