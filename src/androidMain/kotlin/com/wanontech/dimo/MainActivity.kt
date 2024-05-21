package com.wanontech.dimo

import android.Manifest
import android.annotation.SuppressLint
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.location.LocationListenerCompat
import androidx.lifecycle.lifecycleScope
import com.amap.api.maps.MapsInitializer
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.ui.App
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.time.DurationUnit
import kotlin.time.toDuration

class MainActivity : ComponentActivity() {
  @SuppressLint("MissingPermission")
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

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
//          permissions.getOrDefault(Manifest.permission.ACCESS_FINE_LOCATION, false) -> {}

        permissions.getOrDefault(Manifest.permission.ACCESS_COARSE_LOCATION, false) -> {
          val start = Clock.System.now()
          app.viewModel.postString("Waiting location from gps provider")
          listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER).forEach {
            if (lm.isProviderEnabled(it)) {
              lm.requestLocationUpdates(
                it,
                100,
                0.0f,
                object : LocationListenerCompat {
                  override fun onLocationChanged(location: android.location.Location) {
                    app.viewModel.postString(
                      "Finally got location from gps provider, " +
                        "after ${Clock.System.now().epochSeconds - start.epochSeconds} seconds",
                    )
                    if (!located.get() && Clock.System.now() - start <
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
              app.viewModel.postString("Cannot get location from gps, init map with default location instead")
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
          app.viewModel.postString("Location permission not granted, init map with default location instead")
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
//        Manifest.permission.ACCESS_FINE_LOCATION,
        Manifest.permission.ACCESS_COARSE_LOCATION,
      ),
    )

    setContent {
      App((application as DimoApp).viewModel, {}, savedInstanceState)
    }
  }
}
