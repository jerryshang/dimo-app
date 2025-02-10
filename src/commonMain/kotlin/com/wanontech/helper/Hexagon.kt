package com.wanontech.helper

import com.wanontech.dimo.domain.Location

data class Hexagon(
  val center: Location,
  val vertices: List<Location>,
  val ssi: Float = Float.NaN,
) {
  companion object {
    /**
     * Creates a centered hexagon from a location and size
     */
    fun createCentered(
      center: Location,
      sizeMeters: Double,
    ): Hexagon {
      val vertices = Location.createCenteredHexagon(center, sizeMeters)
      return Hexagon(center, vertices)
    }
  }
}
