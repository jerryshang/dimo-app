package com.wanontech.dimo

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals

class ObstructionTest {
  //  @Test
  @OptIn(ExperimentalCoroutinesApi::class)
  fun testNextMode(): Unit =
    runTest {
      val flow = flow { nextMode(MutableStateFlow(false)) }

      val values = mutableListOf<Obstruction>()

      val job =
        launch {
          flow.take(10).collect {
            println("Emitted: ${it.name} at virtual time: ${currentTime}ms")
            values.add(it)
          }
        }

      advanceTimeBy(30_000L)

      job.join()

      assertEquals(Obstruction.None, values[0])
    }
}
