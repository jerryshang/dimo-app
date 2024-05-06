package com.wanontech.dimo

import com.google.openlocationcode.OpenLocationCode
import org.junit.Test
import kotlin.test.assertEquals

class CoordinatesTest {
  @Test
  fun encodeToOpenLocationCode() {
    val code =
      OpenLocationCode.encode(
        HOME_LATITUDE.toDouble(),
        HOME_LONGITUDE.toDouble(),
        11,
      )
    assertEquals("7PMM37P4+VR7", code, "home")
  }
}
