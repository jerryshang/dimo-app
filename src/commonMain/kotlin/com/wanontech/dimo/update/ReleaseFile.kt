package com.wanontech.dimo.update

import kotlinx.serialization.Serializable
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

@Serializable
data class ReleaseFile
  @OptIn(ExperimentalTime::class)
  constructor(
    val name: String,
    val size: Long,
    val url: String,
    val modTime: Instant,
    val mode: Int,
    val isDir: Boolean,
    val isSymlink: Boolean,
  )
