package com.wanontech.dimo.geo

import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.geo.GeoUtils.gpsToMeters
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class Hexagon(
  override val center: Location,
  override val vertices: List<Location>,
) : Tile {
  companion object {
    fun pin(
      target: Location,
      size: Double,
    ): Hexagon {
      val vertices =
        (0 until 6).map { i ->
          val angle = Math.PI / 180 * (60 * i - 30)
          val dx = size * kotlin.math.cos(angle)
          val dy = size * kotlin.math.sin(angle)
          GeoUtils.metersToGps(target, dx, dy)
        }
      return Hexagon(target, vertices)
    }

    // Get the hexagon containing the target location
    fun pin(
      target: Location,
      sizeMeters: Double,
      center: Location,
    ): Hexagon {
      // Convert GPS points to 2D coordinates in meters
      val (x, y) = gpsToMeters(center, target)

      // Find the hex coordinates
      val hexCoord = pointToHex(x, y, sizeMeters)

      // Compute the center of the target hex in meters
      val centerX = sizeMeters * (sqrt3 * hexCoord.q + sqrt3 / 2 * hexCoord.r)
      val centerY = sizeMeters * (3.0 / 2 * hexCoord.r)

      // Convert back to GPS for the center point
      val hexCenter = GeoUtils.metersToGps(center, centerX, centerY)

      // Compute vertices based on hex center
      val vertices =
        (0 until 6).map { i ->
          val angle = Math.PI / 180 * (60 * i - 30)
          val vx = sizeMeters * kotlin.math.cos(angle)
          val vy = sizeMeters * kotlin.math.sin(angle)
          GeoUtils.metersToGps(hexCenter, vx, vy)
        }

      return Hexagon(hexCenter, vertices)
    }

    data class HexCoord(
      val q: Int,
      val r: Int,
    ) // Cube coordinates are (q, r, -q-r)

    private val sqrt3 = sqrt(3.0)

    // Find axial coordinates from x, y in meters
    private fun pointToHex(
      x: Double,
      y: Double,
      hexSize: Double,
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
  }
}
