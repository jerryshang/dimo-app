@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui.map

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.amap.api.maps.model.BitmapDescriptor
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.CameraPosition
import com.amap.api.maps.model.LatLng
import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.DEFAULT_LATITUDE
import com.wanontech.dimo.DEFAULT_LONGITUDE
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Position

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

// Guangzhou Tower
val defaultCameraPosition =
  CameraPosition(
    LatLng(DEFAULT_LATITUDE.toDouble(), DEFAULT_LONGITUDE.toDouble()),
    defaultZoom,
    0f,
    0f,
  )

val colorTileBorder = Color.White.copy(alpha = 0.2f)
val colorTileBackground = Color(0x00F04A00)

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

fun Int.toAlpha(): Float =
  when (this) {
    in 1..40 -> 0.2f
    in 41..70 -> 0.4f
    in 71..90 -> 0.6f
    in 91..Int.MAX_VALUE -> 1.0f
    else -> 0.1f
  }
