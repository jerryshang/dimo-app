package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid

data class Target(
  val id: Uuid,
  val ein: String,
  val type: String,
  val note: String?,
  val applied: Boolean,
  val source: TargetSource,
) {
  enum class TargetSource {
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
      fun of(code: String) = entries.firstOrNull { it.name == code } ?: Unknown
    }
  }

  companion object
}
