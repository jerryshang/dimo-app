package com.wanontech.dimo

import com.wanontech.dimo.Event.Level
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString
import java.util.concurrent.Executors
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.uuid.Uuid

class EventManager {
  val eventsStream = MutableStateFlow(listOf<Event>())
  private val scope = CoroutineScope(Executors.newSingleThreadExecutor().asCoroutineDispatcher())

  private suspend fun Array<*>.unwrap(): Array<String> =
    map {
      Napier.v("param: $it")
      val para =
        when (it) {
          is String -> it
          is StringResource -> getString(it)
          is Array<*> -> it.unwrap().joinToString()
          else -> it.toString()
        }
      para
    }.toTypedArray()

  // FXIME not working after extracted here
  private suspend fun localize(
    message: StringResource,
    vararg params: Any,
  ): String =
    getString(message, params.unwrap()).also {
      Napier.v("params: $params")
    }

  fun post(
    level: Level = Level.Info,
    message: String,
    detail: String? = null,
    mode: Event.Mode = Event.Mode.Both,
    mergeable: Boolean = false,
  ) = scope.launch {
    eventsStream.value =
      eventsStream.value.plus(
        Event(
          message = message,
          level = level,
          detail = detail,
          mode = mode,
          mergeable = mergeable,
        ),
      )
  }

  fun post(
    level: Level = Level.Info,
    message: StringResource,
    vararg params: Any,
    detail: String? = null,
    mode: Event.Mode = Event.Mode.Both,
    mergeable: Boolean = false,
  ) = scope.launch {
    val msg =
      getString(
        message,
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
    post(level, msg, detail, mode, mergeable)
  }

  fun notify(
    level: Level = Level.Info,
    message: String,
    mergeable: Boolean = false,
  ) = scope.launch {
    post(
      level = level,
      message = message,
      mode = Event.Mode.Transient,
      mergeable = mergeable,
    )
  }

  /**
   * toaster only
   */
  fun notify(
    level: Level = Level.Info,
    message: StringResource,
    vararg params: Any,
    mergeable: Boolean = false,
  ) = scope.launch {
    val localized =
      getString(
        message,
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
    notify(level = level, message = localized, mergeable = mergeable)
  }

  fun log(
    message: String,
    level: Level = Level.Debug,
  ) = scope.launch {
    post(message = message, mode = Event.Mode.Silent, level = level)
  }

  /**
   * log only
   */
  fun log(
    level: Level = Level.Debug,
    message: StringResource,
    vararg params: Any,
  ) = scope.launch {
    val localized =
      getString(
        message,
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
    log(localized, level = level)
  }

  /**
   * error, message for toast, all for log
   */
  fun error(
    message: StringResource,
    vararg params: Any,
    detail: String? = null,
  ) = scope.launch {
    post(
      level = Level.Error,
      message = message,
      params = params,
      detail = detail,
      mergeable = true,
    )
  }

  fun markRead(id: Uuid) {
    eventsStream.value =
      eventsStream.value.map { if (it.id == id) it.copy(state = Event.State.Read) else it }
  }

  fun reset() {
    eventsStream.value = listOf()
  }
}

fun List<Event>.append(event: Event): List<Event> = this + event

@OptIn(ExperimentalTime::class)
val List<Event>.merged: List<Event>
  get() {
    if (isEmpty()) return emptyList()

    val result = mutableListOf<Event>()
    var merged: Event? = null

    for (event in this) {
      if (merged == null) {
        merged = event.copy()
      } else if (merged.mergeable &&
        event.mergeable &&
        event.message == merged.message &&
        event.t - merged.t <= 1.seconds
      ) {
        merged =
          merged.copy(
            id = event.id,
            occurs = merged.occurs + 1,
          )
      } else {
        result.add(merged)
        merged = event.copy()
      }
    }

    merged?.let { result.add(it) }

    return result
  }
