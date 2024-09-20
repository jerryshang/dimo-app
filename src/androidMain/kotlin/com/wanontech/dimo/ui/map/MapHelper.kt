package com.wanontech.dimo.ui.map

import android.content.Context
import android.graphics.Bitmap
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.amap.api.maps.model.BitmapDescriptor
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.CameraPosition
import com.amap.api.maps.model.LatLng
import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.DEFAULT_LATITUDE
import com.wanontech.dimo.DEFAULT_LONGITUDE
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Position
import com.wanontech.helper.EARTH_RADIUS_IN_METERS
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummySsi
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

const val MAX_RADIUS = 3

// ref: https://github.com/bocops/open-geotiling
val deltas = doubleArrayOf(20.0, 1.0, 0.05, 0.0025, 0.000125)

fun Float.ssiToP(): Float =
  when (this) {
    in 1f..<40f -> 0.1f
    in 40f..<70f -> 0.3f
    in 70f..<90f -> 0.9f
    in 91f..Float.MAX_VALUE -> 1.0f
    else -> 0.0f
  }

fun Int.rToP(): Float =
  when (this) {
    0 -> 1.0f
    in 1..3 -> 0.9f
    in 4..9 -> 0.3f
    in 10..15 -> 0.1f
    else -> 0.0f
  }

fun OpenLocationCode.CodeArea.move(
  x: Int,
  y: Int,
): String =
  OpenLocationCode.encode(
    centerLatitude + y * deltas[length / 2 - 1],
    centerLongitude + x * deltas[length / 2 - 1],
  )

val movements =
  listOf(
    Pair(0, -1), // top right -> bottom right
    Pair(-1, 0), // bottom right -> bottom left
    Pair(0, 1), // bottom left -> top left
    Pair(1, 0), // top left -> top right
  )

fun AreaSummary.surroundings(r: Int = 1): List<AreaSummary> {
  if (r < 1) return listOf()
  val around = mutableListOf<AreaSummary>()
  // move to top right first
  var point = OpenLocationCode.decode(olc).move(r, r)
  movements.forEach {
    val (x, y) = it
    (0..<(r * 2)).forEach { _ ->
      point = OpenLocationCode.decode(point).move(x, y)
      around.add(
        AreaSummary(
          olc = point,
          ein = ein,
          ssi = dummySsi,
          total = 0,
          p = ssi.ssiToP() * r.rToP(),
        ),
      )
    }
  }
  return around.toList()
}

fun List<AreaSummary>.predictions(): List<AreaSummary> =
  map { center ->
    listOf(center.copy(p = center.ssi.ssiToP())) +
      (0..MAX_RADIUS).map { center.surroundings(it) }.flatten()
  }.flatten()
    .groupBy { it.olc }
    .mapValues { entry ->
      AreaSummary(
        olc = entry.key,
        ein = dummyEin,
        ssi = dummySsi,
        total = 0,
        p =
          entry.value
            .map { it.p }
            .average()
            .toFloat(),
      )
    }.values
    .toList()

fun Position.toLatLng(): LatLng = LatLng(latitude.toDouble(), longitude.toDouble())

fun Location.toLatLng(): LatLng = LatLng(latitude.toDouble(), longitude.toDouble())

fun Metric.hasLocation(): Boolean =
  (!latitude.isNaN() && latitude != 0.0f) &&
    (!longitude.isNaN() && longitude != 0.0f)

fun Metric.toLatLng(): LatLng =
  LatLng(
    latitude.toDouble(),
    longitude.toDouble(),
  )

fun Metric.toPosition(): Position = if (hasLocation()) Position(latitude, longitude) else Position.NAP

@Suppress("ktlint:standard:property-naming")
const val defaultZoom = 19.0f

// Yuexiu Hill?
val defaultCameraPosition =
  CameraPosition(
    LatLng(DEFAULT_LATITUDE.toDouble(), DEFAULT_LONGITUDE.toDouble()).asGcj02(),
    defaultZoom,
    0f,
    0f,
  )

fun Int.toBitmapDescriptor(context: Context): BitmapDescriptor {
  val vectorDrawable = ResourcesCompat.getDrawable(context.resources, this, context.theme)
  val bitmap =
    vectorDrawable?.toBitmap(
      vectorDrawable.intrinsicWidth,
      vectorDrawable.intrinsicHeight,
      Bitmap.Config.ARGB_8888,
    )
  return BitmapDescriptorFactory.fromBitmap(bitmap!!)
}

fun String.toLatLngs() =
  OpenLocationCode.decode(this).let {
    listOf(
      LatLng(it.northLatitude, it.westLongitude),
      LatLng(it.northLatitude, it.eastLongitude),
      LatLng(it.southLatitude, it.eastLongitude),
      LatLng(it.southLatitude, it.westLongitude),
    )
  }

fun String.toLatLng() =
  OpenLocationCode.decode(this).let {
    LatLng(it.centerLatitude, it.centerLongitude)
  }

fun haversine(
  l1: Location,
  l2: Location,
): Double {
  if (!l2.valid() || !l1.valid()) return Double.POSITIVE_INFINITY

  val dLat = Math.toRadians((l2.latitude - l1.latitude).toDouble())
  val dLon = Math.toRadians((l2.longitude - l1.longitude).toDouble())

  val a =
    sin(dLat / 2).pow(2) +
      cos(Math.toRadians(l1.latitude.toDouble())) * cos(Math.toRadians(l2.latitude.toDouble())) *
      sin(dLon / 2).pow(2)

  val c = 2 * atan2(sqrt(a), sqrt(1 - a))

  return EARTH_RADIUS_IN_METERS * c
}

fun LatLng.asGcj02(): LatLng = CoordinateTransformUtils.wgs84ToGcj02(longitude, latitude).let { LatLng(it.lat, it.lng) }
