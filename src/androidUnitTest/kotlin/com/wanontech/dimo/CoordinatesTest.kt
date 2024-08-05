package com.wanontech.dimo

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.ui.map.surroundings
import com.wanontech.helper.dummyEin
import org.junit.jupiter.api.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class CoordinatesTest {
  @Test
  fun testInvalidOLC_shouldOK() {
    assertEquals("22222222+22", OpenLocationCode.encode(Double.NaN, Double.NaN))
    println(OpenLocationCode.decode("22222222+22"))
  }

  @Test
  fun roundTiles_shouldOk() {
    val center = "7PMM47Q7+55"
    val areaSummary = AreaSummary(ein = dummyEin, olc = center)
    assertContentEquals(
      listOf(
        "7PMM47Q7+56",
        "7PMM47Q7+46",
        "7PMM47Q7+45",
        "7PMM47Q7+44",
        "7PMM47Q7+54",
        "7PMM47Q7+64",
        "7PMM47Q7+65",
        "7PMM47Q7+66",
      ),
      areaSummary.surroundings(1).map { it.olc },
      "round 1",
    )
  }

  @Test
  fun roundTiles_withRadius2_shouldOk() {
    val center = "7PMM47Q7+55"
    val areaSummary = AreaSummary(ein = dummyEin, olc = center)
    assertContentEquals(
      listOf(
        "7PMM47Q7+67",
        "7PMM47Q7+57",
        "7PMM47Q7+47",
        "7PMM47Q7+37",
        //
        "7PMM47Q7+36",
        "7PMM47Q7+35",
        "7PMM47Q7+34",
        "7PMM47Q7+33",
        //
        "7PMM47Q7+43",
        "7PMM47Q7+53",
        "7PMM47Q7+63",
        "7PMM47Q7+73",
        //
        "7PMM47Q7+74",
        "7PMM47Q7+75",
        "7PMM47Q7+76",
        "7PMM47Q7+77",
      ),
      areaSummary.surroundings(2).map { it.olc },
      "round 2",
    )
  }
}
