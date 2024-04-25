@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.helper

import com.amap.api.maps.model.LatLng
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.module.SignalHelper
import com.wanontech.dimo.module.SignalStrength
import org.locationtech.jts.geom.Coordinate
import org.locationtech.jts.geom.GeometryFactory
import org.locationtech.jts.geom.Polygon
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tan

/**
 * if no vehicle height defined
 */
const val DEF_HEIGHT = 50.0

/**
 * device coverage angle
 */
const val DEF_COVERAGE_ANGLE = 60.0

fun Metric.latLng(): LatLng = LatLng(latitude?.toDouble() ?: Double.NaN, longitude?.toDouble() ?: Double.NaN)

fun Metric.polygon(): List<LatLng> =
  regularPolygon(
    latLng(),
    radius(altitude?.toDouble() ?: DEF_HEIGHT, SignalHelper.normalizeBeta(signalLevel)),
  ).map {
    LatLng(
      it.latitude,
      it.longitude,
    )
  }

fun regularPolygon(
  /**
   * vehicle position
   */
  center: LatLng,
  /**
   * coverage radius
   */
  radius: Double,
  /**
   * edge
   */
  edge: Int = 12,
  /**
   * vehicle direction, in radians
   */
  angle: Double = 0.0,
): List<LatLng> =
  (0 until edge).map {
    LatLng(
      center.latitude + radius / 111_320 * cos(angle + it * (2 * PI / edge)),
      center.longitude + radius / 96_490 * sin(angle + it * (2 * PI / edge)),
    )
  }

/**
 * coverage radius from vehicle height
 *
 * 60: coverage angle of the device
 */
fun radius(
  height: Double,
  strength: SignalStrength,
) = height * tan(DEF_COVERAGE_ANGLE * PI / 180.0) * (strength.measure / 100.0)

val factory = GeometryFactory()

fun List<LatLng>.intersectionWith(other: List<LatLng>): List<LatLng> =
  jtsPolygon().intersection(other.jtsPolygon()).coordinates.map { LatLng(it.y, it.x) }
//    .dropLast(1)

fun List<LatLng>.jtsPolygon(): Polygon =
  factory.createPolygon(
    factory.createLinearRing(
      (this + listOf(this.first())).map {
        Coordinate(
          it.longitude,
          it.latitude,
        )
      }.toTypedArray<Coordinate>(),
    ),
  )
