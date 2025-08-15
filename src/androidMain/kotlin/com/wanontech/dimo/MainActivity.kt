package com.wanontech.dimo

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.VibrationEffect.DEFAULT_AMPLITUDE
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.location.LocationListenerCompat
import androidx.lifecycle.lifecycleScope
import com.amap.api.maps.MapsInitializer
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_location_failed
import com.wanontech.dimo.resources.event_location_permission_not_granted
import com.wanontech.dimo.resources.event_location_waiting
import com.wanontech.dimo.ui.App
import com.wanontech.dimo.ui.map.MapViewModel
import io.github.vinceglb.filekit.core.FileKit
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.Clock
import kotlin.time.DurationUnit
import kotlin.time.ExperimentalTime
import kotlin.time.toDuration

class MainActivity :
  ComponentActivity(),
  KoinComponent {
  private val viewModel: AppViewModel by inject()

  @OptIn(ExperimentalTime::class)
  @SuppressLint("MissingPermission")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    FileKit.init(this)

    val vibrator =
      if (Build.VERSION.SDK_INT >= 31) {
        (getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
      } else {
        getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
      }

    // amap
    MapsInitializer.updatePrivacyShow(applicationContext, true, true)
    MapsInitializer.updatePrivacyAgree(applicationContext, true)

    val mapViewModel =
      MapViewModel(
        db = viewModel.db,
        prefsStream = viewModel.prefsStream,
        missionStream = viewModel.missionStream,
        focusedEinStream = viewModel.focusedEinStream,
        locationStream = viewModel.locationStream,
        terminalLocationStream = MutableStateFlow(Location.None),
        vm = viewModel,
      )
    val located = AtomicBoolean(false)

    val lm = applicationContext.getSystemService(LOCATION_SERVICE) as LocationManager
    registerForActivityResult(
      ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
      when {
        permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) &&
          permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
          val start = Clock.System.now()
          viewModel.eventManager.notify(message = Res.string.event_location_waiting)
          listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).forEach {
            if (lm.isProviderEnabled(it)) {
              lm.requestLocationUpdates(
                it,
                100,
                0.0f,
                object : LocationListenerCompat {
                  override fun onLocationChanged(location: android.location.Location) {
                    if (!located.get() &&
                      Clock.System.now() - start <
                      LOCATION_WAIT_SECS.toDuration(DurationUnit.SECONDS)
                    ) {
                      mapViewModel.updateTerminalLocation(
                        Location(
                          t = Clock.System.now(),
                          latitude = location.latitude.toFloat(),
                          longitude = location.longitude.toFloat(),
                          altitude = location.altitude.toFloat(),
                        ),
                      )
                      located.set(true)
                    }
                  }
                },
              )
            }
          }

          lifecycleScope.launch {
            delay(LOCATION_WAIT_SECS.toDuration(DurationUnit.SECONDS))
            if (!located.get()) {
              viewModel.eventManager.notify(message = Res.string.event_location_failed)
              mapViewModel.updateTerminalLocation(
                Location(
                  t = Clock.System.now(),
                  latitude = viewModel.prefsStream.value.map.lastLocation.latitude,
                  longitude = viewModel.prefsStream.value.map.lastLocation.longitude,
                  altitude = Float.NaN,
                ),
              )
            }
          }
        }

        else -> {
          viewModel.eventManager.notify(message = Res.string.event_location_permission_not_granted)
          mapViewModel.updateTerminalLocation(
            Location(
              t = Clock.System.now(),
              latitude = viewModel.prefsStream.value.map.lastLocation.latitude,
              longitude = viewModel.prefsStream.value.map.lastLocation.longitude,
              altitude = Float.NaN,
            ),
          )
          located.set(true)
        }
      }
    }.launch(
      arrayOf(
        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
      ),
    )

    lifecycleScope.launch {
      viewModel.prefsStream
        .map {
          it.function.vibrationEnabled
        }.combine(viewModel.beingDetectedStream) { enabled, _ ->
          if (enabled) {
            if (Build.VERSION.SDK_INT >= 26) {
              vibrator.vibrate(VibrationEffect.createOneShot(vibrateMillis, DEFAULT_AMPLITUDE))
            } else {
              vibrator.vibrate(vibrateMillis)
            }
          }
        }.collect { }
    }

    setContent {
      App(
        vm = viewModel,
        mapViewModel = mapViewModel,
      )
    }
  }
}
