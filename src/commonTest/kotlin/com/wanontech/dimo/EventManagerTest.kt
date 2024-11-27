package com.wanontech.dimo

import com.wanontech.helper.id
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class EventManagerTest {
  @Test
  fun mergeEvents_lessThanFive_shouldOk() {
    val events = listOf(Event("msg2", mergeable = true), Event(message = "msg1", mergeable = true))
    val event = Event("msg1", mergeable = true)

    val all = events.append(event).merged
    assertEquals(2, all.size)
    assertEquals("msg1", all[1].message)
    assertEquals(2, all[1].occurs)
  }

  @Test
  fun appendEvents_theSameBeforeFive_shouldOk() {
    val events = listOf(Event("msg1"), Event("msg2"), Event("msg3"), Event("msg4"), Event("msg5"), Event("msg6"))
    val event = Event("msg1")

    val all = events.append(event)
    assertEquals(7, all.size)
    assertEquals("msg1", all[6].message)
    assertEquals(1, all[6].occurs)
  }

  @Test
  fun appendEvents_inPast_shouldOk() {
    val events =
      listOf(
        Event("msg1", id = id(1723639269951)),
        Event("msg2", id = id(1723639284576)),
      )
    val event = Event("msg1")

    val all = events.append(event)
    assertEquals(3, all.size)
    assertEquals("msg1", all[2].message)
    assertEquals(1, all[2].occurs)
  }
}
