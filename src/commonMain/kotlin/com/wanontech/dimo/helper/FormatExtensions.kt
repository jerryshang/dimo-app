@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.helper

import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

fun position(
  latitude: Float?,
  longitude: Float?,
  altitude: Float?,
): String {
  if (latitude == null || longitude == null) return ""
  val alt = altitude?.let { ", %.2f".format(it) } ?: ""
  return "${latitude.fmtGps()}, ${longitude.fmtGps()}$alt"
}

fun Float.fmtToDDM(): String {
  if (this == 0.0f) return "0°0'"
  val neg = this < 0
  val v = abs(this)
  val degrees = floor(v).toInt()
  val minutes = "%.6f".format((v - degrees) * 60)
  return "${if (neg) "-" else ""}$degrees°$minutes'"
}

fun Float.fmtToDMS(): String {
  if (this == 0.0f) return "0°0'0\""
  val neg = this < 0
  val v = abs(this)
  val degrees = floor(v).toInt()
  val minutes = floor((v - degrees) * 60).toInt()
  val seconds = "%.4f".format(((v - degrees) * 60 - minutes) * 60)
  return "${if (neg) "-" else ""}$degrees°$minutes'$seconds\""
}

fun Float.fmtGps(fmt: CoordinateFormat = CoordinateFormat.DD): String =
  when (fmt) {
    CoordinateFormat.DD -> "%.6f".format(this)
    CoordinateFormat.DDM -> fmtToDDM()
    CoordinateFormat.DMS -> fmtToDMS()
  }

// ref: https://www.pgc.umn.edu/apps/convert/
enum class CoordinateFormat(
  val fmt: String,
) {
  /**
   * Decimal Degrees
   */
  DD("DD.DDDDDD"),

  /**
   * Degrees Decimal Minutes
   */
  DDM("DD°MM.MMM'"),

  /**
   * Degrees Minutes Seconds
   */
  DMS("DD°MM'SS.SSS"),
}

fun String.fmtImsi() = if (length != 15) this else "${substring(0..4)} ${substring(5..9)} ${substring(10..14)}"

fun Int.positiveOrEmpty() = if (this > 0) toString() else ""

fun Float.positiveOrEmpty() = if (this > 0.0f) roundToInt().toString() else ""

fun Int.gtZeroOrEmpty() = if (this >= 0.0f) toString() else ""

fun Float.gtZeroOrEmpty() =
  if (this.isNaN()) {
    ""
  } else if (this >= 0.0f) {
    roundToInt().toString()
  } else {
    ""
  }
