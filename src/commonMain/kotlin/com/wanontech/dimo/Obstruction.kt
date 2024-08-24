package com.wanontech.dimo

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.StateFlow
import kotlin.random.Random
import kotlin.random.nextInt

enum class Obstruction(
  val time: IntRange,
) {
  None(60..120),
  Offline(180..600),
  Omit(300..480),
}

suspend fun FlowCollector<Obstruction>.nextMode(
  limitedEnabledStream: StateFlow<Boolean>,
  current: Obstruction = Obstruction.None,
) {
  delay(Random.nextInt(current.time) * 1000L)
  emit(current)
  val next =
    if (limitedEnabledStream.value) {
      when (current) {
        Obstruction.None ->
          when (Random.nextInt(100)) {
            in 0..60 -> Obstruction.None
            in 61..80 -> Obstruction.Omit
            else -> Obstruction.Offline
          }

        Obstruction.Offline ->
          when (Random.nextInt(100)) {
            in 0..20 -> Obstruction.None
            else -> Obstruction.Omit
          }

        Obstruction.Omit ->
          when (Random.nextInt(100)) {
            in 0..10 -> Obstruction.None
            in 11..80 -> Obstruction.Omit
            else -> Obstruction.Offline
          }
      }
    } else {
      Obstruction.None
    }
  nextMode(limitedEnabledStream, next)
}
