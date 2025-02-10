package com.wanontech.helper

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.domain.Location
import org.junit.jupiter.api.Test

class GridHelperTest {
  @Test
  fun testSizeOfOlcSquare() {
    val olc = OpenLocationCode("7PMM8F3V+P6C")
    val olcRight = OpenLocationCode("7PMM8F3V+P6F")
    val olcTop = OpenLocationCode("7PMM8F3V+P6J")
    val olcBottom = OpenLocationCode("7PMM8F3V+P66")

    println(
      "square, height: ${
        Location.distanceInMeters(
          Location(olc.decode().northLatitude, olc.decode().westLongitude),
          Location(olc.decode().southLatitude, olc.decode().westLongitude),
        )
      }, width: ${
        Location.distanceInMeters(
          Location(olc.decode().northLatitude, olc.decode().westLongitude),
          Location(olc.decode().northLatitude, olc.decode().eastLongitude),
        )
      }",
    )
    println(
      "2 squares, height: ${
        Location.distanceInMeters(
          Location(olcTop.decode().northLatitude, olc.decode().westLongitude),
          Location(olcBottom.decode().southLatitude, olc.decode().westLongitude),
        )
      }, width: ${
        Location.distanceInMeters(
          Location(olc.decode().northLatitude, olc.decode().westLongitude),
          Location(olc.decode().northLatitude, olcRight.decode().eastLongitude),
        )
      }",
    )
  }
}
