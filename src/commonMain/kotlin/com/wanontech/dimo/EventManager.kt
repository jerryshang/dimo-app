package com.wanontech.dimo

import com.wanontech.dimo.Event.Type
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.getString

class EventManager {
  val eventsStream = MutableStateFlow(listOf<Event>())

  fun post(
    res: StringResource,
    vararg params: Any,
    type: Type = Type.Info,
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
    eventsStream.value += listOf(Event(msg, type = type))
  }

  fun post(
    msg: String,
    type: Type = Type.Info,
  ) {
    eventsStream.value += listOf(Event(msg, type = type))
  }

  fun success(
    res: StringResource,
    vararg params: Any,
  ) = post(res, params, Type.Success)

  fun info(
    res: StringResource,
    vararg params: Any,
  ) = post(res, params, Type.Info)

  fun warning(
    res: StringResource,
    vararg params: Any,
  ) = post(res, params, Type.Warning)

  fun failed(
    res: StringResource,
    vararg params: Any,
  ) = post(res, params, Type.Failed)
}
