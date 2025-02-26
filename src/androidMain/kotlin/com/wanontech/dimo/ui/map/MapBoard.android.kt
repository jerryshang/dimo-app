package com.wanontech.dimo.ui.map

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import com.amap.api.maps.AMap
import com.amap.api.maps.AMap.CancelableCallback
import com.amap.api.maps.CameraUpdateFactory
import com.amap.api.maps.model.BitmapDescriptorFactory
import com.amap.api.maps.model.LatLng
import com.amap.api.maps.model.MarkerOptions
import com.amap.api.maps.model.PolylineOptions
import com.wanontech.dimo.R
import com.wanontech.dimo.board.VehicleExt
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.colorMapLine
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing

@Suppress("RememberReturnType")
@Composable
actual fun MapBoard(
  vm: MapViewModel,
  modifier: Modifier,
) {
  val ctx = LocalContext.current
  val prefs = LocalPrefs.current

  val amap by vm.amap

  val terminalLocation by vm.terminalLocationStream.collectAsState()
  val movement by vm.movementStream.collectAsState()

  var mapViewSavedState by rememberSaveable { mutableStateOf<Bundle?>(null) }
  val mapView = remember { vm.mapView(ctx, mapViewSavedState) }

  LaunchedEffect(Unit) {
    mapView.onResume()
  }

  DisposableEffect(Unit) {
    onDispose {
      val bundle = Bundle()
      mapView.onSaveInstanceState(bundle)
      mapViewSavedState = bundle

      mapView.onPause()
//      mapView.onDestroy()
    }
  }

  Box(modifier = modifier) {
    AndroidView(
      factory = { mapView },
      update = { _ -> },
      modifier = Modifier.fillMaxSize(),
    )

    Row(
      modifier =
        Modifier
          .align(Alignment.BottomEnd)
          .offset(x = -Spacing.spacing04, y = -Spacing.spacing04)
          .background(MehTheme.colors.layer01OnMap),
      horizontalArrangement = Arrangement.End,
    ) {
      if (!movement.second.altitude.isNaN()) {
        Text(
          text = "%.1f".format(movement.second.altitude),
          style = MehTheme.typography.label02,
          size = ControlSize.Medium,
          modifier = Modifier.padding(horizontal = Spacing.spacing03),
        )
      }
      MonoIconButton(
        onClick = {
          if (movement.second != Location.None) {
            amap?.center(movement.second.toLatLng().asGcj02())
          }
        },
        icon = "map--identify",
        iconSize = IconSize.Expressive,
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )
    }
  }

  // center and mark terminal, only the first time
  var previousTerminalLocation by remember { mutableStateOf(terminalLocation) }
  val currentTerminalLocation by rememberUpdatedState(terminalLocation)

  LaunchedEffect(terminalLocation) {
    if (previousTerminalLocation == Location.None && currentTerminalLocation != Location.None) {
      amap?.run {
        animateCamera(
          CameraUpdateFactory
            .newLatLngZoom(terminalLocation.toLatLng().asGcj02(), prefs.map.zoom),
          500L,
          object : CancelableCallback {
            override fun onFinish() {
            }

            override fun onCancel() {
            }
          },
        )

        vm.terminalMarker.emit(
          addMarker(
            MarkerOptions()
              .position(currentTerminalLocation.toLatLng().asGcj02())
              .icon(R.drawable.remote.toBitmapDescriptor(ctx)),
          ),
        )
      }
      previousTerminalLocation = terminalLocation
    }
  }

  // keep this marker in compose function now
  // the constructor of Marker needs the context which should not be held in ViewModel
  val vehicleMarker by vm.vehicleMarker.collectAsState()
  val traceLines by vm.traceLines.collectAsState()
  LaunchedEffect(movement) {
    amap?.run {
      if (movement.second != Location.None) {
        if (vehicleMarker == null) {
          vm.vehicleMarker.emit(
            addMarker(
              MarkerOptions()
                .icon(
                  BitmapDescriptorFactory.fromView(
                    VehicleView(ctx, VehicleExt(height = movement.second.altitude)),
                  ),
                ).position(movement.second.toLatLng().asGcj02()),
            ),
          )
        } else {
          vehicleMarker!!.setMarkerOptions(
            MarkerOptions()
              .icon(
                BitmapDescriptorFactory.fromView(
                  VehicleView(ctx, VehicleExt(height = movement.second.altitude)),
                ),
              ).position(movement.second.toLatLng().asGcj02()),
          )
        }
        if (movement.first != Location.None) {
          vm.traceLines.emit(
            traceLines +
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
        vm.vehicleMarker.emit(null)
        traceLines.forEach { it.remove() }
      }
    }
  }
}

fun AMap.center(loc: LatLng) =
  animateCamera(
    CameraUpdateFactory.newLatLng(loc),
    500L,
    object : CancelableCallback {
      override fun onFinish() {
      }

      override fun onCancel() {
      }
    },
  )
