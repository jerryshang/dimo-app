package com.wanontech.dimo.ui

import android.os.Bundle
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.amap.api.maps.AMap
import com.amap.api.maps.AMap.MAP_TYPE_SATELLITE
import com.amap.api.maps.AMapOptions
import com.amap.api.maps.MapView
import com.amap.api.maps.model.CameraPosition
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.Polygon
import com.amap.api.maps.model.PolygonOptions
import com.amap.api.maps.model.PolylineOptions
import com.wanontech.dimo.HOME_LATITUDE
import com.wanontech.dimo.HOME_LONGITUDE
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Position
import com.wanontech.dimo.domain.Position.Companion.NAP
import com.wanontech.dimo.helper.intersectionWith
import com.wanontech.dimo.helper.polygon
import com.wanontech.dimo.module.SignalHelper.normalizeBeta
import com.wanontech.helper.log
import com.wanontech.helper.validateGps
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.VectorSquare

val colorTrace = Color(0x99FFEB3B)
val colorIntersection = Color(0xddff0000)
val colorRanging = Color(0x33ffffff)
val colorTransparent = Color(0x00000000)

@Suppress("RememberReturnType")
@Composable
fun Map(
  metrics: List<Metric>,
  modifier: Modifier = Modifier,
  savedState: Bundle?,
) {
  // TODO Error: remember calls must not return Unit [RememberReturnType from androidx.compose.runtime]
  var previousValue by remember { mutableStateOf(metrics) }
  val currentValue by rememberUpdatedState(metrics)

  var amap by remember { mutableStateOf(null as AMap?) }
  var lastPosition by remember { mutableStateOf(NAP) }

  // for estimate button
  var estimate by remember { mutableStateOf(false) }
  var intersection by remember { mutableStateOf(null as List<LatLng>?) }
  var intersectionPolygon by remember { mutableStateOf(null as Polygon?) }
  var ranges by remember { mutableStateOf<List<List<LatLng>>>(listOf()) }
  val rangePolygons = remember { mutableStateListOf<Polygon>() }

  Box(modifier = modifier) {
    val savedInstanceState = remember { savedState ?: Bundle() }

    AndroidView(
      modifier = Modifier.fillMaxSize(), // Occupy the max size in the Compose UI tree
      factory = { context ->
        MapView(
          context,
          AMapOptions().apply {
            camera(CameraPosition(LatLng(HOME_LATITUDE, HOME_LONGITUDE), 17f, 0f, 0f))
          },
        ).apply {
          onCreate(savedInstanceState)
          onSaveInstanceState(savedInstanceState)
          amap =
            map.apply {
              showMapText(false)
              mapType = MAP_TYPE_SATELLITE
//              uiSettings.zoomPosition = AMapOptions.ZOOM_POSITION_RIGHT_CENTER

              addOnMapClickListener { log("clicked: $it") }
            }
        }
      },
      update = { _ -> },
    )

    IconToggleButton(
      enabled = metrics.any { validateGps(it.latitude, it.longitude) },
      checked = estimate,
      onCheckedChange = { checked ->
        estimate = checked
        intersection =
          if (checked && metrics.isNotEmpty()) {
            metrics.map(Metric::polygon)
              .reduce { intersection, polygon ->
                if (intersection.isEmpty()) {
                  intersection
                } else {
                  intersection.intersectionWith(polygon)
                }
              }
          } else {
            null
          }
        ranges =
          if (checked) {
            metrics.filter { validateGps(it.latitude, it.longitude) }.map(Metric::polygon)
          } else {
            listOf()
          }
      },
      modifier = Modifier.offset(706.dp, 40.dp).size(60.dp),
      colors =
        IconButtonDefaults.iconToggleButtonColors(
          contentColor = Color.LightGray,
          checkedContentColor = Color.White,
          checkedContainerColor = Color.LightGray,
        ),
    ) {
      Icon(
        imageVector = FontAwesomeIcons.Solid.VectorSquare,
        "estimate",
        modifier = Modifier.size(32.dp),
      )
    }

    SideEffect {
      amap?.run {
        val added = currentValue - previousValue.toSet()
        var last = lastPosition
        added.filter { validateGps(it.latitude, it.longitude) }
          .sortedBy { it.t }
          .forEach { metric ->
            log("new metric here: position: ${metric.latitude}, ${metric.longitude}, signal: ${metric.signalLevel}")

            // place marker for signal strength
            addMarker(
              MarkerOptions().position(
                LatLng(
                  metric.latitude!!.toDouble(),
                  metric.longitude!!.toDouble(),
                ),
              )
                .alpha(normalizeBeta(metric.signalLevel).measure / 100.0f),
            )

            // draw vehicle trace
            if (last != NAP) {
              addPolyline(
                PolylineOptions().color(colorTrace.toArgb()).setDottedLine(true).add(
                  LatLng(
                    last.latitude.toDouble(),
                    last.longitude.toDouble(),
                  ),
                ).add(
                  LatLng(
                    metric.latitude.toDouble(),
                    metric.longitude.toDouble(),
                  ),
                ),
              )
            }
            last = Position(metric.latitude, metric.longitude)
          }
        lastPosition = last
        previousValue = currentValue

        rangePolygons.forEach {
          it.remove()
          log("removed marker polygon: $it")
        }
        ranges.forEach {
          rangePolygons.add(
            addPolygon(
              PolygonOptions().fillColor(colorRanging.toArgb()).strokeWidth(0.0f)
                .addAll(it),
            ),
          )
          log("added marker polygon: $it")
        }

        intersectionPolygon?.remove()?.also {
          log("removed intersection polygon: $intersectionPolygon")
        }
        intersection?.also {
          intersectionPolygon =
            addPolygon(
              PolygonOptions().fillColor(colorIntersection.toArgb()).strokeWidth(0.0f).addAll(it),
            )
          log("added intersection polygon: $it")
        }
      }
    }
  }
}
