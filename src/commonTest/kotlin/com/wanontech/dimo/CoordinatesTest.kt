package com.wanontech.dimo

import com.google.openlocationcode.OpenLocationCode
import org.junit.Test
import kotlin.test.assertEquals

class CoordinatesTest {
  @Test
  fun encodeToOpenLocationCode() {
    val code =
      OpenLocationCode.encode(
        DEFAULT_LATITUDE.toDouble(),
        DEFAULT_LONGITUDE.toDouble(),
        11,
      )
    assertEquals("7PMM47Q7+55P", code, "default location")
  }

  @Test
  fun testInvalidOLC_shouldOK() {
    assertEquals("22222222+22", OpenLocationCode.encode(Double.NaN, Double.NaN))
    println(OpenLocationCode.decode("22222222+22"))
  }
}
