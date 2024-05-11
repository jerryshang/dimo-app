@file:Suppress("ktlint:standard:filename")

package com.wanontech.helper

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.DEFAULT_LATITUDE
import com.wanontech.dimo.DEFAULT_LONGITUDE
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.module.alpha.ModuleExt
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock.System.now
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlin.random.nextInt
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.DurationUnit

val mockJobs: MutableMap<MockType, Job> = mutableMapOf()

enum class MockType {
  DEVICE,
  VEHICLE,
  MODULES,
  UE_TRACKING,
  UE_CAPTURING,
  VEHICLE_LOC,
}

@Suppress("ktlint:standard:property-naming")
const val speed = 1.2

var steps = Pair(5, 3)

// init angle
var angle = Random.nextDouble(-PI, PI)

var ticks = 0
var turns = 0

fun nextLocation(
  current: Location,
  period: Duration,
): Location {
  if (Random.nextBoolean() && Random.nextBoolean()) {
    return current
  }
  if (++ticks == steps.first) {
    ticks = 0
    steps = Pair(steps.second, steps.first)
    angle += PI / 2 * (if (turns++ % 4 < 2) -1 else 1)
  }

  val lastSpeed = speed
  val lastAngle = angle

  val nextVelocity = Pair(lastSpeed * sin(lastAngle), lastSpeed * cos(lastAngle))
  val nextLocation =
    Location(
      t = now(),
      latitude =
        (
          current.latitude + nextVelocity.second / 1000 / 100 * period.toDouble(DurationUnit.SECONDS)
        ).toFloat(),
      longitude =
        (
          current.longitude + nextVelocity.first / 1000 / 111 * period.toDouble(DurationUnit.SECONDS)
        ).toFloat(),
      altitude = current.altitude + (if (Random.nextInt(100) > 95) 0.1f else 0.0f),
    )

  return nextLocation
}

fun locationFlow() =
  tickerGenFlow(
    Location(
      t = now(),
      latitude = DEFAULT_LATITUDE,
      longitude = DEFAULT_LONGITUDE,
      altitude = Float.NaN,
    ),
    ::nextLocation,
    Duration.parseIsoString("PT3S"),
  )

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

val eins =
  listOf(
    "460111234512345",
    "460112222222222",
    "460110987654321",
    "460110987612345",
    "460110987676767",
    "460111111111111",
    "460000000000000",
  )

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
