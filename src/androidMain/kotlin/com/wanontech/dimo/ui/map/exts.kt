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
const val defaultZoom = 17.0f

// Guangzhou Tower
val defaultCameraPosition =
  CameraPosition(
    LatLng(DEFAULT_LATITUDE.toDouble(), DEFAULT_LONGITUDE.toDouble()),
    defaultZoom,
    0f,
    0f,
  )

val colorTrace = Color(0x99FFEB3B)
val colorIntersection = Color(0xddff0000)
val colorRanging = Color(0x33ffffff)
val colorTransparent = Color(0x00000000)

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
