package com.wanontech.dimo.domain

import com.benasher44.uuid.Uuid

data class Target(
  val id: Uuid,
  val ein: String,
  val type: String,
  val note: String?,
) {
  companion object
}
