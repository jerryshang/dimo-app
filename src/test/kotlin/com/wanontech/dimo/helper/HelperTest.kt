package com.wanontech.dimo.helper

import com.benasher44.uuid.Uuid
import com.benasher44.uuid.bytes
import com.wanontech.helper.id
import kotlinx.datetime.Clock
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import ulid.ULID

class HelperTest {
  @Test
  fun testId() {
    val uuidString = "0191fd78-5dcc-fb31-3b78-94af4a92af18"
    println(ULID.fromBytes(Uuid.fromString(uuidString).bytes).timestamp)

    // uuid from ulid is not a v4 uuid
    assertThrows<java.lang.UnsupportedOperationException> {
      val now = Clock.System.now()
      val id = id(now.toEpochMilliseconds())
      id.timestamp()
    }
  }
}
