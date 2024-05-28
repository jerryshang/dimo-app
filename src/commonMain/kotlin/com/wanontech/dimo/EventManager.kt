package com.wanontech.dimo

import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.ResourceFormatted
import dev.icerock.moko.resources.desc.StringDesc
import kotlinx.coroutines.flow.MutableStateFlow

class EventManager(private val localizer: Localizer) {
  val eventsStream = MutableStateFlow(listOf<Event>())

  fun post(
    res: StringResource,
    vararg params: Any,
  ) {
    val msg =
      localizer.of(
        StringDesc.ResourceFormatted(
          res,
          params.map {
            when (it) {
              is String -> it
              is StringResource -> localizer.of(StringDesc.ResourceFormatted(it))
              else -> it.toString()
            }
          },
        ),
      )
    eventsStream.value += listOf(Event(msg))
  }

  fun post(msg: String) {
    eventsStream.value += listOf(Event(msg))
  }
}
