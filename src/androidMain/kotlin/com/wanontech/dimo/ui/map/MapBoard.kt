package com.wanontech.dimo.ui.map

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconToggleButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.Marker
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.Polygon
import com.amap.api.maps.model.PolygonOptions
import com.amap.api.maps.model.Polyline
import com.amap.api.maps.model.PolylineOptions
import com.amap.api.maps.model.Text
import com.amap.api.maps.model.TextOptions
import com.wanontech.dimo.R
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.module.VehicleExt
import com.wanontech.dimo.ui.predictions
import com.wanontech.dimo.ui.theme.colorMapIconBackground
import com.wanontech.dimo.ui.theme.colorMapLine
import com.wanontech.dimo.ui.theme.colorMapText
import com.wanontech.dimo.ui.theme.colorMapTextBackground
import com.wanontech.dimo.ui.theme.colorMapTileBackground
import com.wanontech.dimo.ui.theme.colorMapTileBorder
import com.wanontech.dimo.ui.toAlpha
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString8
import compose.icons.TablerIcons
import compose.icons.tablericons.BoxMargin
import compose.icons.tablericons.BoxPadding
import compose.icons.tablericons.LiveView

@Suppress("RememberReturnType")
@Composable
fun MapBoard(
  movement: Pair<Location, Location>,
  terminalLocation: Location,
  activeSummaries: Map<String, List<AreaSummary>>,
  focusedEin: String,
  prefs: UserPreferences,
  modifier: Modifier = Modifier,
  savedState: Bundle?,
) {
  val ctx = LocalContext.current
  var viewMode by remember { mutableStateOf(MapViewMode.Unspecified) }
  val summaries =
    if (viewMode == MapViewMode.TilePrediction) {
      activeSummaries.mapValues { it.value.predictions() }
    } else {
      activeSummaries
    }
  var amap by remember { mutableStateOf(null as AMap?) }

  Box(modifier = modifier) {
    val savedInstanceState = remember { savedState ?: Bundle() }

    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { context ->
        MapView(
          context,
          AMapOptions().apply {
            camera(defaultCameraPosition)
            scaleControlsEnabled(true)
            zoomControlsEnabled(false)
            compassEnabled(true)
          },
        ).apply {
          onCreate(savedInstanceState)
          onSaveInstanceState(savedInstanceState)
          amap =
            map.apply {
              mapType = MAP_TYPE_SATELLITE
              showMapText(true)
            }
        }
      },
      update = { _ -> },
    )

    if (focusedEin != dummyEin) {
      Column(
        modifier =
          Modifier
            .align(Alignment.TopEnd)
            .offset(x = (-8).dp, y = 8.dp)
            .background(colorMapIconBackground, RoundedCornerShape(2.dp)),
        verticalArrangement = Arrangement.Top,
      ) {
        IconToggleButton(
          checked = viewMode == MapViewMode.TileSignal,
          onCheckedChange = {
            viewMode = if (it) MapViewMode.TileSignal else MapViewMode.Unspecified
          },
        ) {
          Icon(
            imageVector = TablerIcons.BoxPadding,
            contentDescription = null,
            modifier = Modifier.size(32.dp),
          )
        }
        if (prefs.experimental.enableEstimate) {
          IconToggleButton(
            checked = viewMode == MapViewMode.TilePrediction,
            onCheckedChange = {
              viewMode = if (it) MapViewMode.TilePrediction else MapViewMode.Unspecified
            },
          ) {
            Icon(
              imageVector = TablerIcons.BoxMargin,
              contentDescription = null,
              modifier = Modifier.size(32.dp),
            )
          }
        }
      }
    }

    IconButton(
      onClick = {
        if (movement.second != Location.None) {
          amap?.center(movement.second.toLatLng().asGcj02())
        }
      },
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .offset(x = (-8).dp, y = (-8).dp)
          .background(colorMapIconBackground, RoundedCornerShape(2.dp)),
    ) {
      Icon(
        imageVector = TablerIcons.LiveView,
        contentDescription = null,
        modifier = Modifier.size(32.dp),
      )
    }
  }

  // center and mark terminal, only the first time
  var terminalMarker by remember { mutableStateOf(null as Marker?) }
  var previousTerminalLocation by remember { mutableStateOf(terminalLocation) }
  val currentTerminalLocation by rememberUpdatedState(terminalLocation)

  LaunchedEffect(terminalLocation) {
    if (previousTerminalLocation == Location.None && currentTerminalLocation != Location.None) {
      amap?.run {
        animateCamera(
          CameraUpdateFactory
            .newLatLngZoom(terminalLocation.toLatLng().asGcj02(), defaultZoom),
          500L,
          object : CancelableCallback {
            override fun onFinish() {
            }

            override fun onCancel() {
            }
          },
        )

        terminalMarker =
          addMarker(
            MarkerOptions()
              .position(currentTerminalLocation.toLatLng().asGcj02())
              .icon(R.drawable.tabler_device_tv.toBitmapDescriptor(ctx)),
          )
      }
      previousTerminalLocation = terminalLocation
    }
  }

  var previousEin by remember { mutableStateOf(focusedEin) }
  val currentEin by rememberUpdatedState(focusedEin)

  var previousSummaries by remember { mutableStateOf(summaries) }
  val currentSummaries by rememberUpdatedState(summaries)

  val summaryPolygons = remember { mutableStateMapOf<Pair<String, String>, Polygon>() }
  val summaryTexts = remember { mutableStateMapOf<Pair<String, String>, Text>() }

  LaunchedEffect(currentEin, currentSummaries, viewMode) {
    if (viewMode == MapViewMode.Unspecified) {
      summaryPolygons.values.forEach { it.remove() }
      summaryPolygons.clear()

      summaryTexts.values.forEach { it.remove() }
      summaryTexts.clear()
    } else {
      amap?.run {
        val prev =
          (previousSummaries[previousEin] ?: listOf())
            .associateBy { Pair(it.olc, it.ein) }
            .filterNot { it.key.first.startsWith(dummyOlcString8) }
        val curr =
          (currentSummaries[currentEin] ?: listOf())
            .associateBy { Pair(it.olc, it.ein) }
            .filterNot { it.key.first.startsWith(dummyOlcString8) }

        val updatedIds = prev.keys intersect curr.keys
        val addedIds = curr.keys - prev.keys
        val removedIds = prev.keys - curr.keys

        // added
        (addedIds + (updatedIds.filterNot { it in summaryPolygons.keys })).forEach { olc ->
          curr[olc]?.let {
            summaryPolygons[Pair(it.olc, it.ein)] =
              addPolygon(
                PolygonOptions()
                  .strokeWidth(2.0f)
                  .strokeColor(colorMapTileBorder.toArgb())
                  .fillColor(
                    colorMapTileBackground
                      .copy(
                        alpha = (if (viewMode == MapViewMode.TilePrediction) (it.p * 100).toInt() else it.si).toAlpha(),
                      ).toArgb(),
                  ).addAll(it.olc.toLatLngs().map(LatLng::asGcj02)),
              )
            summaryTexts[Pair(it.olc, it.ein)] =
              addText(
                TextOptions()
                  .text((if (viewMode == MapViewMode.TilePrediction) (it.p * 100).toInt() else it.si).toString())
                  .fontSize(32)
                  .fontColor(colorMapText.toArgb())
                  .backgroundColor(colorMapTextBackground.toArgb())
                  .position(it.olc.toLatLng().asGcj02()),
              )
          }
        }

        // updated
        updatedIds.filter { it in summaryPolygons.keys }.forEach { olc ->
          curr[olc]?.let {
            summaryPolygons[Pair(it.olc, it.ein)]?.run {
              fillColor =
                colorMapTileBackground
                  .copy(
                    alpha = (if (viewMode == MapViewMode.TilePrediction) (it.p * 100).toInt() else it.si).toAlpha(),
                  ).toArgb()
            }
            summaryTexts[Pair(it.olc, it.ein)]?.run {
              text =
                (if (viewMode == MapViewMode.TilePrediction) (it.p * 100).toInt() else it.si).toString()
            }
          }
        }

        // removed
        removedIds.forEach { olc ->
          summaryPolygons.remove(olc)?.remove()
          summaryTexts.remove(olc)?.remove()
        }
      }
    }
    previousEin = currentEin
    previousSummaries = currentSummaries
  }

  var vehicleMarker by remember { mutableStateOf(null as Marker?) }
  val traceLines = remember { mutableStateListOf<Polyline>() }

  LaunchedEffect(movement) {
    amap?.run {
      if (movement.second != Location.None) {
        if (vehicleMarker == null) {
          vehicleMarker =
            addMarker(
              MarkerOptions()
                .icon(
                  BitmapDescriptorFactory.fromView(
                    VehicleView(
                      ctx,
                      VehicleExt(height = movement.second.altitude),
                    ),
                  ),
                ).position(movement.second.toLatLng().asGcj02()),
            )
        } else {
          vehicleMarker!!.setMarkerOptions(
            MarkerOptions()
              .icon(
                BitmapDescriptorFactory.fromView(
                  VehicleView(
                    ctx,
                    VehicleExt(height = movement.second.altitude),
                  ),
                ),
              ).position(movement.second.toLatLng().asGcj02()),
          )
        }
        if (movement.first != Location.None) {
          traceLines.add(
            addPolyline(
              PolylineOptions()
                .color(colorMapLine.toArgb())
                .zIndex(-1.0f)
                .add(movement.first.toLatLng().asGcj02())
                .add(movement.second.toLatLng().asGcj02()),
            ),
          )
        }
      } else {
        vehicleMarker?.run { remove() }
        vehicleMarker = null
        traceLines.forEach { it.remove() }
      }
    }
  }
}

fun AMap.center(loc: LatLng) =
  animateCamera(
    CameraUpdateFactory
      .newLatLng(loc),
    500L,
    object : CancelableCallback {
      override fun onFinish() {
      }

      override fun onCancel() {
      }
    },
  )
