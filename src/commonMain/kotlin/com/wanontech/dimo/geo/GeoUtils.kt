package com.wanontech.dimo.geo

import com.wanontech.dimo.domain.Location

object GeoUtils {
  const val EARTH_RADIUS = 6378137.0

  fun metersToGps(
    base: Location,
    dx: Double,
    dy: Double,
  ): Location {
    val dLat = dy / EARTH_RADIUS
    val dLng = dx / (EARTH_RADIUS * kotlin.math.cos(Math.toRadians(base.latitude.toDouble())))
    val latitude = base.latitude + Math.toDegrees(dLat)
    val longitude = base.longitude + Math.toDegrees(dLng)
    return Location(latitude, longitude)
  }

  fun gpsToMeters(
    base: Location,
    target: Location,
  ): Pair<Double, Double> {
    val dLat = Math.toRadians(target.latitude - base.latitude.toDouble())
    val dLng = Math.toRadians(target.longitude - base.longitude.toDouble())
    val x = dLng * EARTH_RADIUS * kotlin.math.cos(Math.toRadians(base.latitude.toDouble()))
    val y = dLat * EARTH_RADIUS
    return Pair(x, y)
  }
}
