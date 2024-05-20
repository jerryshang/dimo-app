package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid
import com.wanontech.helper.dummyUuid
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

data class Mission(val id: Uuid, val t: Instant = Clock.System.now()) {
  companion object {
    val None = Mission(dummyUuid)
    val NoneId = "00000000-0000-0000-0000-000000000000"
  }
}
