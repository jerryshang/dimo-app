@file:Suppress("ktlint:standard:filename")

package com.wanontech.helper

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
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

// const val EIN_DUMMY = "460001234567890"

// for test purpose
// there are 3 active in target table
// but 2 in mock here
val targetEins =
  listOf(
    "460005784602157", // wanon
    "460000060783501", // jerry-5616
  )

suspend fun runMockUeDetectionFlow(
  db: Database,
  locationStream: StateFlow<Location>,
  missionStream: StateFlow<Mission>,
) = coroutineScope {
  runTicker(250.milliseconds) {
    if (Random.nextBoolean()) {
      val ein = targetEins.random()
      launch {
        val location = locationStream.value
        val mission = missionStream.value
        val metric =
          Metric(
            id = id(),
            missionId = mission.id,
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

suspend fun runMockUeCaptureFlow(
  db: Database,
  locationStream: StateFlow<Location>,
  missionStream: StateFlow<Mission>,
) = coroutineScope {
  while (true) {
    val location = locationStream.value
    val mission = missionStream.value
    val metric =
      Metric(
        id = id(),
        missionId = mission.id,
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
