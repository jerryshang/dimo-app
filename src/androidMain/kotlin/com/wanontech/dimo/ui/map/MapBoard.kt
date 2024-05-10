package com.wanontech.dimo.ui.map

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.amap.api.maps.AMap
import com.amap.api.maps.AMap.CancelableCallback
import com.amap.api.maps.AMap.MAP_TYPE_SATELLITE
import com.amap.api.maps.AMapOptions
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.MapView
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.Polygon
import com.amap.api.maps.model.PolygonOptions
import com.amap.api.maps.model.Polyline
import com.amap.api.maps.model.PolylineOptions
import com.benasher44.uuid.Uuid
import com.wanontech.dimo.DEFAULT_LATITUDE
import com.wanontech.dimo.DEFAULT_LONGITUDE
import com.wanontech.dimo.R
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Position
import com.wanontech.dimo.domain.Position.Companion.NAP
import com.wanontech.dimo.helper.intersectionWith
import com.wanontech.dimo.helper.polygon
import com.wanontech.dimo.module.SignalHelper.normalizeBeta
import com.wanontech.helper.log
import compose.icons.TablerIcons
import compose.icons.tablericons.Frame
import compose.icons.tablericons.Hexagon
import compose.icons.tablericons.Sum
import compose.icons.tablericons.Wifi

@Suppress("RememberReturnType")
@Composable
fun MapBoard(
  metrics: List<Metric>,
  movement: Pair<Location, Location>,
  terminalLocation: Location,
  einAreaSummaries: List<AreaSummary>,
  modifier: Modifier = Modifier,
  savedState: Bundle?,
) {
  var viewMode by remember { mutableStateOf(TrackingViewMode.PointSignal) }

  // TODO Error: remember calls must not return Unit [RememberReturnType from androidx.compose.runtime]
  var previousValue by remember { mutableStateOf(metrics) }
  val currentValue by rememberUpdatedState(metrics)

  var amap by remember { mutableStateOf(null as AMap?) }
  var terminalMarker by remember { mutableStateOf(null as Marker?) }

  var lastPosition by remember {
    mutableStateOf(
      if (movement.second == Location.None) {
        log("Map.recompose", "position: default")
        Position(latitude = DEFAULT_LATITUDE, longitude = DEFAULT_LONGITUDE)
      } else {
        log("Map.recompose", "position: ${movement.second}")
        Position(latitude = movement.second.latitude, longitude = movement.second.longitude)
      },
    )
  }

  // for estimate button
  var estimate by remember { mutableStateOf(false) }
  var intersection by remember { mutableStateOf(null as List<LatLng>?) }
  var intersectionPolygon by remember { mutableStateOf(null as Polygon?) }
  var ranges by remember { mutableStateOf<List<List<LatLng>>>(listOf()) }
  val rangePolygons = remember { mutableStateListOf<Polygon>() }

  val markers = remember { mutableStateMapOf<Uuid, Marker>() }
  val lines = remember { mutableStateMapOf<Uuid, Polyline>() }

  Box(modifier = modifier) {
    val savedInstanceState = remember { savedState ?: Bundle() }

    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { context ->
        MapView(
          context,
          AMapOptions().apply { camera(defaultCameraPosition) },
        ).apply {
          onCreate(savedInstanceState)
          onSaveInstanceState(savedInstanceState)
          amap =
            map.apply {
              showMapText(true)
              mapType = MAP_TYPE_SATELLITE
            }
        }
      },
      update = { _ -> },
    )

    Column(
      modifier =
        Modifier
          .align(Alignment.TopEnd)
          .offset(x = (-8).dp, y = 8.dp)
          .background(Color.LightGray, RoundedCornerShape(2.dp)),
    ) {
      IconToggleButton(
        checked = viewMode == TrackingViewMode.PointSignal,
        onCheckedChange = {
          viewMode = if (it) TrackingViewMode.PointSignal else TrackingViewMode.Unspecified
        },
      ) {
        Icon(
          imageVector = TablerIcons.Frame,
          contentDescription = null,
          modifier = Modifier.size(32.dp),
        )
      }
      IconToggleButton(
        checked = viewMode == TrackingViewMode.TileSignal,
        onCheckedChange = {
          viewMode = if (it) TrackingViewMode.TileSignal else TrackingViewMode.Unspecified
        },
      ) {
        Icon(
          imageVector = TablerIcons.Wifi,
          contentDescription = null,
          modifier = Modifier.size(32.dp),
        )
      }
      IconToggleButton(
        checked = viewMode == TrackingViewMode.TilePrediction,
        onCheckedChange = {
          viewMode = if (it) TrackingViewMode.TilePrediction else TrackingViewMode.Unspecified
        },
      ) {
        Icon(
          imageVector = TablerIcons.Sum,
          contentDescription = null,
          modifier = Modifier.size(32.dp),
        )
      }
    }

    IconToggleButton(
      enabled = metrics.any { it.hasLocation() },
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
            metrics.filter { it.hasLocation() }.map(Metric::polygon)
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
        imageVector = TablerIcons.Hexagon,
        "estimate",
        modifier = Modifier.size(32.dp),
      )
    }

    var prevTerminalLoc by remember { mutableStateOf(terminalLocation) }
    val center by rememberUpdatedState(terminalLocation)

    val ctx = LocalContext.current

    LaunchedEffect(terminalLocation) {
//      log("Map.recompose", "old: $prevTerminalLoc, new: $center")
      if (prevTerminalLoc == Location.None && center != Location.None) {
        amap?.run {
          animateCamera(
            CameraUpdateFactory
              .newLatLngZoom(terminalLocation.toLatLng(), defaultZoom),
            500L,
            object : CancelableCallback {
              override fun onFinish() {
              }

              override fun onCancel() {
              }
            },
          )

          // mark terminal
          terminalMarker =
            addMarker(
              MarkerOptions()
                .position(center.toLatLng())
                .icon(R.drawable.tabler_device_mobile_rotated.toBitmapDescriptor(ctx)),
            )
        }
        prevTerminalLoc = terminalLocation
      }
    }

    SideEffect {
      amap?.run {
        val added = currentValue - previousValue.toSet()
        val removed = previousValue - currentValue.toSet()

        var last = lastPosition
        added.filter { it.hasLocation() }
          .sortedBy { it.t }
          .forEach { metric ->
//            log("new metric here: position: ${metric.latitude}, ${metric.longitude}, signal: ${metric.si}")

            // place marker for signal strength
            markers[metric.id] =
              addMarker(
                MarkerOptions().position(metric.toLatLng())
                  .icon(R.drawable.tabler_broadcast.toBitmapDescriptor(ctx))
                  .alpha(normalizeBeta(metric.si).measure / 100.0f),
              )

            // draw vehicle trace
            if (last != NAP) {
              lines[metric.id] =
                addPolyline(
                  PolylineOptions().color(colorTrace.toArgb()).setDottedLine(true)
                    .add(last.toLatLng())
                    .add(metric.toLatLng()),
                )
            }
            last = metric.toPosition()
          }
        lastPosition = last
        previousValue = currentValue

        removed.forEach {
          markers[it.id]?.remove()
          lines[it.id]?.remove()
        }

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
