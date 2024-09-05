package com.wanontech.dimo

import com.wanontech.dimo.Event.Type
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
    type: Type = Type.Info,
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
    post(type, msg)
//    eventsStream.value = eventsStream.value.append(Event(message = msg, type = type))
  }

  fun post(
    type: Type = Type.Info,
    msg: String,
  ) = scope.launch {
    eventsStream.value = eventsStream.value.append(Event(message = msg, type = type))
  }

  fun success(
    res: StringResource,
    vararg params: Any,
  ) = post(Type.Success, res, params)

  fun info(
    res: StringResource,
    vararg params: Any,
  ) = post(Type.Info, res, params)

  fun warning(
    res: StringResource,
    vararg params: Any,
  ) = post(Type.Warning, res, params)

  fun failed(
    res: StringResource,
    vararg params: Any,
  ) = post(Type.Failed, res, params)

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
