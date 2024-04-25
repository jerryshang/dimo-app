package com.wanontech.dimo.vehicle

data class Location(
  val longitude: Double = Double.NaN,
  val latitude: Double = Double.NaN,
  val altitude: Double = Double.NaN,
) {
  companion object {
    val Unknown = Location()
  }

  override fun toString(): String =
    when (this) {
      Location.Unknown -> "UNKOWN"
      else -> "[lng: $longitude, lat: $latitude, alt: $altitude]"
    }
}
