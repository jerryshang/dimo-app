package com.wanontech.dimo.helper

import com.wanontech.helper.epoch
import com.wanontech.helper.id
import org.junit.jupiter.api.assertThrows
import ulid.ULID
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.Uuid

class HelperTest {
//  @Test
  @OptIn(ExperimentalTime::class)
  fun testId() {
    val uuidString = "0191fd78-5dcc-fb31-3b78-94af4a92af18"
    println(ULID.fromBytes(Uuid.parse(uuidString).toByteArray()).timestamp)

    // uuid from ulid is not a v4 uuid
    assertThrows<java.lang.UnsupportedOperationException> {
      val now = Clock.System.now()
      val id = id(now.toEpochMilliseconds())
      id.epoch()
    }
  }
}
