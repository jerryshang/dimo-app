@file:Suppress("ktlint:standard:filename")

package com.wanontech.helper

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.module.alpha.ModuleExt
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock.System.now
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random
import kotlin.random.nextInt
import kotlin.time.Duration.Companion.milliseconds

const val EIN_DUMMY = "460001234567890"

suspend fun runTrackingUeFlow(
  db: Database,
  locationStream: StateFlow<Location>,
  einStream: StateFlow<Ein>,
) = coroutineScope {
  runTicker(250.milliseconds) {
    val ein = einStream.value.ein
    if (Random.nextBoolean() && ein != "") {
      launch {
        val location = locationStream.value
        val metric =
          Metric(
            id = id(),
            t = now(),
            latitude = location.latitude,
            longitude = location.longitude,
            altitude = location.altitude,
            olc =
              OpenLocationCode.encode(
                location.latitude.toDouble(),
                location.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ein = ein,
            si = Random.nextInt(60..100),
            moduleExt = Json.encodeToString(ModuleExt(earfcn = 1650)),
          )
        db.metricQueries.insert(metric.saveable())
      }
    }
  }
}

suspend fun runCapturingUeFlow(
  db: Database,
  locationStream: StateFlow<Location>,
) = coroutineScope {
  while (true) {
    val location = locationStream.value
    val metric =
      Metric(
        id = id(),
        t = now(),
        latitude = location.latitude,
        longitude = location.longitude,
        altitude = location.altitude,
        olc =
          OpenLocationCode.encode(
            location.latitude.toDouble(),
            location.longitude.toDouble(),
            OLC_DIGITS,
          ),
        ein = eins.random(),
        si = 0,
      )
//    log("mocks.runIdentifyingFlow", "$metric")
    db.metricQueries.insert(metric.saveable())
    delay(Random.nextLong(300, 1500))
  }
}
