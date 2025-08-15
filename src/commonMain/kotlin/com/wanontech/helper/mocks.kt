@file:Suppress("ktlint:standard:filename")

package com.wanontech.helper

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.jsonSerde
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlin.random.Random
import kotlin.time.Clock.System.now
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.ExperimentalTime

// for test purpose
// there are 3 active in subject table
// but 2 in mock here
val subjectEins =
  listOf(
    "460005784602157", // wanon
    "460000060783501", // jerry-5616
  )

@OptIn(ExperimentalTime::class)
suspend fun runMockUeDetectionFlow(
  db: Database,
  locationStream: StateFlow<Location>,
  missionStream: StateFlow<Mission>,
  metricStream: MutableStateFlow<Metric>,
) = coroutineScope {
  runTicker(100.milliseconds) {
    if (Random.nextBoolean()) {
      val ein = subjectEins.random()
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
            ssi = (Random.nextFloat() * 60.0f + 40.0f) / 100f,
            deviceId = dummyDeviceId,
            boardExt =
              jsonSerde.encodeToString(
                ModuleExt(
                  type = MountableType.Mock,
                  earfcn = 1650,
                ),
              ),
          )
        db.metricQueries.insert(metric.saveable())
        metricStream.value = metric
//        Napier.d("olch: ${metric.olch}")
      }
    }
  }
}

@OptIn(ExperimentalTime::class)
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
        ssi = 0.0f,
        deviceId = dummyDeviceId,
      )
//    log("mocks.runIdentifyingFlow", "$metric")
    db.metricQueries.insert(metric.saveable())
    delay(Random.nextLong(50, 100))
  }
}
