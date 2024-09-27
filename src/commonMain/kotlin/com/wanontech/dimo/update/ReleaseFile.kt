package com.wanontech.dimo.update

import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
data class ReleaseFile(
  val name: String,
  val size: Long,
  val url: String,
  val modTime: Instant,
  val mode: Int,
  val isDir: Boolean,
  val isSymlink: Boolean,
)
