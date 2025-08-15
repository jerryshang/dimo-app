package com.wanontech.helper

import com.wanontech.dimo.domain.Location
import kotlin.time.ExperimentalTime

const val EARTH_RADIUS_METERS = 6371000.0

fun Location.Companion.distanceInMeters(
  loc1: Location,
  loc2: Location,
): Float {
  val lat1 = Math.toRadians(loc1.latitude.toDouble())
  val lat2 = Math.toRadians(loc2.latitude.toDouble())
  val deltaLat = Math.toRadians((loc2.latitude - loc1.latitude).toDouble())
  val deltaLon = Math.toRadians((loc2.longitude - loc1.longitude).toDouble())

  val a =
    Math.sin(deltaLat / 2) * Math.sin(deltaLat / 2) +
      Math.cos(lat1) * Math.cos(lat2) *
      Math.sin(deltaLon / 2) * Math.sin(deltaLon / 2)

  val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))

  return (EARTH_RADIUS_METERS * c).toFloat()
}

@OptIn(ExperimentalTime::class)
fun Location.Companion.destinationPoint(
  start: Location,
  distanceMeters: Double,
  bearingDegrees: Double,
): Location {
  val d = distanceMeters / EARTH_RADIUS_METERS // angular distance
  val bearing = Math.toRadians(bearingDegrees)
  val lat1 = Math.toRadians(start.latitude.toDouble())
  val lon1 = Math.toRadians(start.longitude.toDouble())

  val lat2 =
    Math.asin(
      Math.sin(lat1) * Math.cos(d) +
        Math.cos(lat1) * Math.sin(d) * Math.cos(bearing),
    )

  val lon2 =
    lon1 +
      Math.atan2(
        Math.sin(bearing) * Math.sin(d) * Math.cos(lat1),
        Math.cos(d) - Math.sin(lat1) * Math.sin(lat2),
      )

  return Location(
    Math.toDegrees(lat2).toFloat(),
    Math.toDegrees(lon2).toFloat(),
  )
}

fun Location.Companion.createCenteredHexagon(
  center: Location,
  sizeMeters: Double,
): List<Location> =
  (0..5).map { i ->
    val angle = 60.0 * i
    destinationPoint(center, sizeMeters, angle)
  }

@OptIn(ExperimentalTime::class)
fun Location.Companion.hexagonCenter(
  point: Location,
  sizeMeters: Double,
): Location {
  // Constants for pointy-top hexagon
  val width = sizeMeters * Math.sqrt(3.0)
  val height = sizeMeters * 2.0

  // Convert lat/lng to approximate rectangular coordinates
  val y = point.latitude * EARTH_RADIUS_METERS * Math.PI / 180.0
  val x =
    point.longitude * EARTH_RADIUS_METERS * Math.PI / 180.0 *
      Math.cos(Math.toRadians(point.latitude.toDouble()))

  // Find the row and column of the hexagon
  val row = Math.round(y / (height * 0.75)).toInt()
  val col = Math.round((x - (row % 2) * width / 2) / width).toInt()

  // Calculate the center point in rectangular coordinates
  val centerX = col * width + (row % 2) * width / 2
  val centerY = row * height * 0.75

  // Convert back to lat/lng
  val centerLat = (centerY * 180.0 / (EARTH_RADIUS_METERS * Math.PI)).toFloat()
  val centerLng =
    (
      centerX * 180.0 / (
        EARTH_RADIUS_METERS * Math.PI *
          Math.cos(Math.toRadians(centerLat.toDouble()))
      )
    ).toFloat()

  return Location(centerLat, centerLng)
}

fun Location.Companion.createGridAlignedHexagon(
  point: Location,
  sizeMeters: Double,
): List<Location> {
  val center = hexagonCenter(point, sizeMeters)
  return createCenteredHexagon(center, sizeMeters)
}
