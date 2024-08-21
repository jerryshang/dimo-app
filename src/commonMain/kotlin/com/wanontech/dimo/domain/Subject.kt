package com.wanontech.dimo.domain

import androidx.compose.ui.text.intl.Locale
import androidx.compose.ui.text.toUpperCase
import com.benasher44.uuid.Uuid
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import kotlinx.serialization.Contextual
import kotlinx.serialization.Serializable

@Serializable
data class Subject(
  @Contextual
  val id: Uuid,
  val ein: String,
  val note: String?,
  val active: Boolean,
  val source: Source,
  val lastMetric: Metric = Metric.None,
) {
  enum class Source {
    /**
     * local added
     */
    Local,

    /**
     * synchronized from admin platform
     */
    Managed,

    /**
     * reserved: read from another devices
     */
    Shared,
    Unknown,
    ;

    companion object {
      fun of(code: String?) =
        entries.firstOrNull { it.name.toUpperCase(Locale.current) == code?.toUpperCase(Locale.current) }
          ?: Unknown
    }
  }

  companion object {
    val dummy = Subject(dummyUuid, dummyEin, "dummy", false, Source.Local)

    fun template() = Subject(id(), "", "", false, Source.Local)
  }
}
