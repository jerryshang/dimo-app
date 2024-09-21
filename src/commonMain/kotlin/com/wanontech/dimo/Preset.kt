package com.wanontech.dimo

import com.wanontech.dimo.domain.Subject
import kotlinx.serialization.Serializable

@Serializable
data class Preset(
  val subjects: List<Subject>,
)
