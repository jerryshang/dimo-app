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
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_location_failed
import com.wanontech.dimo.resources.event_location_permission_not_granted
import com.wanontech.dimo.resources.event_location_waiting
import com.wanontech.dimo.ui.App
import com.wanontech.dimo.ui.home.MapViewModel
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString8
import com.wanontech.helper.id
import com.wanontech.helper.omniUuid
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.DurationUnit
import kotlin.time.toDuration

class MainActivity : ComponentActivity() {
  @SuppressLint("MissingPermission")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val vibrator =
      if (Build.VERSION.SDK_INT >= 31) {
        (getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
      } else {
        getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
      }

    // amap
    MapsInitializer.updatePrivacyShow(applicationContext, true, true)
    MapsInitializer.updatePrivacyAgree(applicationContext, true)

    val app = applicationContext as DimoApp
    val located = AtomicBoolean(false)

    val lm = applicationContext.getSystemService(LOCATION_SERVICE) as LocationManager
    registerForActivityResult(
      ActivityResultContracts.RequestMultiplePermissions(),
    ) { permissions ->
      when {
        permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) &&
          permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
          val start = Clock.System.now()
          app.viewModel.postEvent(res = Res.string.event_location_waiting)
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
                      app.viewModel.updateTerminalLocation(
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
              app.viewModel.postEvent(res = Res.string.event_location_failed)
              app.viewModel.updateTerminalLocation(
                Location(
                  t = Clock.System.now(),
                  latitude = DEFAULT_LATITUDE,
                  longitude = DEFAULT_LONGITUDE,
                  altitude = Float.NaN,
                ),
              )
            }
          }
        }

        else -> {
          app.viewModel.postEvent(res = Res.string.event_location_permission_not_granted)
          app.viewModel.updateTerminalLocation(
            Location(
              t = Clock.System.now(),
              latitude = DEFAULT_LATITUDE,
              longitude = DEFAULT_LONGITUDE,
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
      app.viewModel.prefsStream
        .map {
          it.general.enableVibration
        }.combine(app.viewModel.newDetectionStream) { enabled, _ ->
          if (enabled) {
            if (Build.VERSION.SDK_INT >= 26) {
              vibrator.vibrate(VibrationEffect.createOneShot(vibrateMillis, DEFAULT_AMPLITUDE))
            } else {
              vibrator.vibrate(vibrateMillis)
            }
          }
        }.collect { }
    }

    lifecycleScope.launch {
      if (BuildConfig.CUSTOMER == "wanon") {
        val expireTime = resources.getInteger(R.integer.expired_time)
        while (System.currentTimeMillis() > expireTime * 1000) {
          app.viewModel.db.metricQueries.insert(
            Metric(
              id = id(),
              missionId = omniUuid,
              t = Clock.System.now(),
              latitude = Float.NaN,
              longitude = Float.NaN,
              altitude = Float.NaN,
              olc = dummyOlcString8,
              ein = dummyEin,
              si = 0,
            ).saveable(),
          )
          delay(50)
        }
      }
    }

    setContent {
      App(
        vm = app.viewModel,
        mapViewModel =
          MapViewModel(
            db = app.viewModel.db,
            missionStream = app.viewModel.missionStream,
            focusedEinStream = app.viewModel.focusedEinStream,
            locationStream = app.viewModel.locationStream,
          ),
        updateModuleType = {},
      )
    }
  }
}
