package com.wanontech.dimo

import com.wanontech.helper.epoch
import com.wanontech.helper.id
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

class IdTest {
  @OptIn(ExperimentalTime::class)
  @Test
  fun decodeTimestamp_fromUuid_shouldOk() {
    val now = Clock.System.now().toEpochMilliseconds()
    val decoded = id(now).epoch()
    assertEquals(now, decoded)
  }
}
