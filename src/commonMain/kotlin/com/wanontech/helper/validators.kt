package com.wanontech.helper

fun validateGps(
  latitude: Float?,
  longitude: Float?,
): Boolean = (latitude != null && !latitude.isNaN() && latitude != 0.0f) && (longitude != null && !longitude.isNaN() && longitude != 0.0f)

fun validateAlt(altitude: Float): Boolean = altitude.isNaN()
