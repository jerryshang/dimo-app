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
    type: Type = Type.Info,
    res: StringResource,
    vararg params: Any,
  ) = CoroutineScope(Dispatchers.Default).launch {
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
    eventsStream.value += listOf(Event(msg, type = type))
  }

  fun post(
    type: Type = Type.Info,
    msg: String,
  ) {
    eventsStream.value += listOf(Event(msg, type = type))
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
