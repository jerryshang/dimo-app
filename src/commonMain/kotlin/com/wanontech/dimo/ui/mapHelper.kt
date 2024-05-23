@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.ui

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.helper.dummyEin

const val MAX_RADIUS = 3

// ref: https://github.com/bocops/open-geotiling
val deltas = doubleArrayOf(20.0, 1.0, 0.05, 0.0025, 0.000125)

fun Int.siToP(): Double =
  when (this) {
    in 1..40 -> 0.1
    in 41..70 -> 0.3
    in 71..90 -> 0.9
    in 91..Int.MAX_VALUE -> 1.0
    else -> 0.0
  }

fun Int.rToP(): Double =
  when (this) {
    0 -> 1.0
    in 1..3 -> 0.9
    in 4..9 -> 0.3
    in 10..15 -> 0.1
    else -> 0.0
  }

fun OpenLocationCode.CodeArea.move(
  x: Int,
  y: Int,
): String =
  OpenLocationCode.encode(
    centerLatitude + y * deltas[length / 2 - 1],
    centerLongitude + x * deltas[length / 2 - 1],
  )

val movements =
  listOf(
    Pair(0, -1), // top right -> bottom right
    Pair(-1, 0), // bottom right -> bottom left
    Pair(0, 1), // bottom left -> top left
    Pair(1, 0), // top left -> top right
  )

fun AreaSummary.surroundings(r: Int = 1): List<AreaSummary> {
  if (r < 1) return listOf()
  val around = mutableListOf<AreaSummary>()
  // move to top right first
  var point = OpenLocationCode.decode(olc).move(r, r)
  movements.forEach {
    val (x, y) = it
    (0..<(r * 2)).forEach { _ ->
      point = OpenLocationCode.decode(point).move(x, y)
      around.add(AreaSummary(olc = point, ein = ein, si = -1, cnt = 0, p = si.siToP() * r.rToP()))
    }
  }
  return around.toList()
}

fun List<AreaSummary>.predictions(): List<AreaSummary> =
  map { center ->
    listOf(center.copy(p = center.si.siToP())) +
      (0..MAX_RADIUS).map { center.surroundings(it) }.flatten()
  }.flatten().groupBy { it.olc }.mapValues { entry ->
    AreaSummary(
      olc = entry.key,
      ein = dummyEin,
      si = -1,
      cnt = 0,
      p = entry.value.map { it.p }.average(),
    )
  }
    .values
    .toList()
