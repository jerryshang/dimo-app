package com.wanontech.dimo

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

class EventManager() {
  val eventsStream = MutableStateFlow(listOf<Event>())

  fun post(
    res: StringResource,
    vararg params: Any,
  ) = CoroutineScope(Dispatchers.Default).launch {
    val msg =
      getString(
        res,
        params.map {
          when (it) {
            is String -> it
            is StringResource -> getString(it)
            else -> it.toString()
          }
        },
      )
    eventsStream.value += listOf(Event(msg))
  }

  fun post(msg: String) {
    eventsStream.value += listOf(Event(msg))
  }
}
