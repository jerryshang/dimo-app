package com.wanontech.dimo

import com.google.openlocationcode.OpenLocationCode
import org.junit.Test
import kotlin.test.assertEquals

class CoordinatesTest {
  @Test
  fun testInvalidOLC_shouldOK() {
    assertEquals("22222222+22", OpenLocationCode.encode(Double.NaN, Double.NaN))
    println(OpenLocationCode.decode("22222222+22"))
  }
}
