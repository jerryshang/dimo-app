package com.wanontech.dimo

import com.benasher44.uuid.Uuid
import com.wanontech.dimo.Event.Level
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.time.Duration.Companion.seconds

class EventManager {
  val eventsStream = MutableStateFlow(listOf<Event>())
  private val scope = CoroutineScope(Executors.newSingleThreadExecutor().asCoroutineDispatcher())

  fun post(
    level: Level = Level.Info,
    res: StringResource,
    vararg params: Any,
  ) = scope.launch {
    val msg =
      getString(
        res,
        *(
          params
            .map {
              val para =
                when (it) {
                  is String -> it
                  is StringResource -> getString(it)
                  else -> it.toString()
                }
              para
            }.toTypedArray()
        ),
      )
    post(level, msg)
//    eventsStream.value = eventsStream.value.append(Event(message = msg, type = type))
  }

  fun post(
    level: Level = Level.Info,
    msg: String,
  ) = scope.launch {
    eventsStream.value = eventsStream.value.append(Event(message = msg, level = level))
  }

  fun read(id: Uuid) {
    eventsStream.value = eventsStream.value.map { if (it.id == id) it.copy(state = Event.State.Read) else it }
  }

  fun success(
    res: StringResource,
    vararg params: Any,
  ) = post(Level.Success, res, params)

  fun info(
    res: StringResource,
    vararg params: Any,
  ) = post(Level.Info, res, params)

  fun warning(
    res: StringResource,
    vararg params: Any,
  ) = post(Level.Warning, res, params)

  fun failed(
    res: StringResource,
    vararg params: Any,
  ) = post(Level.Failed, res, params)

  fun reset() {
    eventsStream.value = listOf()
  }
}

fun List<Event>.append(event: Event): List<Event> {
  val idxSplit = max(0, size - 5)
  val leftPart = this.take(idxSplit)
  val rightPart = this.takeLast(size - idxSplit)
  val idxSame =
    rightPart.indexOfLast { event.message == it.message && event.t.minus(it.t) < 3.seconds }
  return leftPart +
    if (idxSame > -1) {
      rightPart
        .mapIndexed { idx, evt ->
          if (idx == idxSame) {
            evt.copy(t = event.t, repeats = evt.repeats + 1)
          } else {
            evt
          }
        }.sortedBy { it.t }
    } else {
      rightPart + listOf(event)
    }
}
