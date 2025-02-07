package com.wanontech.dimo.domain

import com.wanontech.helper.id
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable
import kotlin.uuid.Uuid

@Serializable
data class Subject
  constructor(
    @Contextual
    val id: Uuid,
    val ein: String,
    val note: String?,
    val active: Boolean = false,
    val source: Source = Source.Unknown,
  ) {
    enum class Source {
      /**
       * local added
       */
      Local,

      /**
       * synchronized from admin platform
       */
      Cloud,

      Unknown,
      ;

      companion object {
        fun of(code: String?) =
          entries.firstOrNull { it.name.uppercase() == code?.uppercase() }
            ?: Unknown
      }
    }

    companion object {
      fun template() = Subject(id(), "", "", false, Source.Local)
    }
  }
