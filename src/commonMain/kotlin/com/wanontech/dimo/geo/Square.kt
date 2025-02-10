package com.wanontech.dimo.geo

import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.geo.GeoUtils.gpsToMeters
import kotlin.math.floor

data class Square(
  override val center: Location,
  override val vertices: List<Location>,
) : Tile {
  companion object {
    fun pin(
      target: Location,
      size: Double,
    ): Square {
      val actualSize = size * 2
      val halfSize = actualSize / 2
      val vertices =
        listOf(
          GeoUtils.metersToGps(target, -halfSize, halfSize), // Top-left
          GeoUtils.metersToGps(target, halfSize, halfSize), // Top-right
          GeoUtils.metersToGps(target, halfSize, -halfSize), // Bottom-right
          GeoUtils.metersToGps(target, -halfSize, -halfSize), // Bottom-left
        )
      return Square(target, vertices)
    }

    fun pin(
      target: Location,
      size: Double,
      center: Location,
    ): Square {
      val squareSize = size * 2
      val (x, y) = gpsToMeters(center, target)
      val gridX = floor((x + squareSize / 2) / squareSize).toInt()
      val gridY = floor((y + squareSize / 2) / squareSize).toInt()
      val centerX = gridX * squareSize
      val centerY = gridY * squareSize
      val squareCenter = GeoUtils.metersToGps(center, centerX, centerY)
      val vertices =
        listOf(
          GeoUtils.metersToGps(squareCenter, -squareSize / 2, squareSize / 2),
          GeoUtils.metersToGps(squareCenter, squareSize / 2, squareSize / 2),
          GeoUtils.metersToGps(squareCenter, squareSize / 2, -squareSize / 2),
          GeoUtils.metersToGps(squareCenter, -squareSize / 2, -squareSize / 2),
        )
      return Square(squareCenter, vertices)
    }
  }
}
