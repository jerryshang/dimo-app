package com.wanontech.dimo

import com.wanontech.helper.epoch
import com.wanontech.helper.id
import kotlinx.datetime.Clock
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class IdTest {
  @Test
  fun decodeTimestamp_fromUuid_shouldOk() {
    val now = Clock.System.now().toEpochMilliseconds()
    val decoded = id(now).epoch()
    assertEquals(now, decoded)
  }
}
