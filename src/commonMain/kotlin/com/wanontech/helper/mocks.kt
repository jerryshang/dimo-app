@file:Suppress("ktlint:standard:filename")

package com.wanontech.helper

import com.wanontech.dimo.DEFAULT_LATITUDE
import com.wanontech.dimo.DEFAULT_LONGITUDE
import com.wanontech.dimo.domain.Location
import kotlinx.coroutines.Job
import kotlinx.datetime.Clock
import kotlinx.datetime.Clock.System.now
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.DurationUnit

val mockJobs: MutableMap<MockType, Job> = mutableMapOf()

enum class MockType {
  DEVICE,
  VEHICLE,
  MODULES,
  USER_EQUIPMENT,
  VEHICLE_LOC,
}

@Suppress("ktlint:standard:property-naming")
// 10 m/s
const val speed = 10

// half min, then 5 secs
var steps = Pair(3, 2)

// init angle
var angle = Random.nextDouble(-PI, PI)

var ticks = 0
var turns = 0

data class MockState(val angle: Double, val ticks: Int, val turns: Int, val speed: Double = 10.0) {
  companion object {
    val Init = MockState(Random.nextDouble(-PI, PI), 0, 0, 10.0)
  }
}

fun nextLocation(
  current: Location,
  period: Duration,
): Location {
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

  log("mocks.nextLocation", "$nextLocation")
  return nextLocation
}

fun locationFlow() =
  tickerGenFlow(
    Location(
      t = Clock.System.now(),
      latitude = DEFAULT_LATITUDE,
      longitude = DEFAULT_LONGITUDE,
      altitude = Float.NaN,
    ),
    ::nextLocation,
    Duration.parseIsoString("PT3S"),
  )
