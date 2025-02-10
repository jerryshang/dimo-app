package com.wanontech.helper

import com.wanontech.dimo.domain.Location
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class HexCoord(
  val q: Int,
  val r: Int,
) // Cube coordinates are (q, r, -q-r)

class HexGrid(
  val initialHexagon: Hexagon,
  val hexSize: Double,
) {
  private val sqrt3 = sqrt(3.0)

  // Convert GPS location to relative position in meters
  private fun gpsToMeters(
    base: Location,
    target: Location,
  ): Pair<Double, Double> {
    val earthRadius = 6378137.0 // Earth radius in meters

    val dLat = Math.toRadians(target.latitude - base.latitude.toDouble())
    val dLng = Math.toRadians(target.longitude - base.longitude.toDouble())
    val x = dLng * earthRadius * kotlin.math.cos(Math.toRadians(base.latitude.toDouble()))
    val y = dLat * earthRadius

    return Pair(x, y)
  }

  // Convert cube coordinates back to GPS location
  private fun metersToGps(
    base: Location,
    dx: Double,
    dy: Double,
  ): Location {
    val earthRadius = 6378137.0

    val dLat = dy / earthRadius
    val dLng = dx / (earthRadius * kotlin.math.cos(Math.toRadians(base.latitude.toDouble())))

    val lat = base.latitude.toDouble() + Math.toDegrees(dLat)
    val lng = base.longitude + Math.toDegrees(dLng)

    return Location(lat, lng)
  }

  // Find axial coordinates from x, y in meters
  private fun pointToHex(
    x: Double,
    y: Double,
  ): HexCoord {
    val q = (sqrt3 / 3 * x - y / 3) / hexSize
    val r = (2.0 / 3 * y) / hexSize
    return hexRound(q, r)
  }

  // Round floating point hex coordinates to nearest hex
  private fun hexRound(
    q: Double,
    r: Double,
  ): HexCoord {
    var rq = q.roundToInt()
    var rr = r.roundToInt()
    val s = (-q - r).roundToInt()

    val qDiff = abs(rq - q)
    val rDiff = abs(rr - r)
    val sDiff = abs(s + q + r)

    if (qDiff > rDiff && qDiff > sDiff) {
      rq = -rr - s
    } else if (rDiff > sDiff) {
      rr = -rq - s
    }

    return HexCoord(rq, rr)
  }

  // Get the hexagon containing the target location
  fun findHexagon(target: Location): Hexagon {
    // Convert GPS points to 2D coordinates in meters
    val (x, y) = gpsToMeters(initialHexagon.center, target)

    // Find the hex coordinates
    val hexCoord = pointToHex(x, y)

    // Compute the center of the target hex in meters
    val centerX = hexSize * (sqrt3 * hexCoord.q + sqrt3 / 2 * hexCoord.r)
    val centerY = hexSize * (3.0 / 2 * hexCoord.r)

    // Convert back to GPS for the center point
    val hexCenter = metersToGps(initialHexagon.center, centerX, centerY)

    // Compute vertices based on hex center
    val vertices =
      (0 until 6).map { i ->
        val angle = Math.PI / 180 * (60 * i - 30)
        val vx = centerX + hexSize * kotlin.math.cos(angle)
        val vy = centerY + hexSize * kotlin.math.sin(angle)
        metersToGps(initialHexagon.center, vx, vy)
      }

    return Hexagon(hexCenter, vertices)
  }
}
