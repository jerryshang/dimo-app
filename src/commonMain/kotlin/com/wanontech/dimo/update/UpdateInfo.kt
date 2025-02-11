package com.wanontech.dimo.update

import kotlinx.serialization.Serializable

@Serializable
data class UpdateInfo(
  val name: String,
  val build: String,
)
