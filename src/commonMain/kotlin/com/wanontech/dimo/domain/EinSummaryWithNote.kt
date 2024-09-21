package com.wanontech.dimo.domain

import kotlinx.datetime.Instant

data class EinSummaryWithNote(
  val ein: String,
  val note: String?,
  val lastSeen: Instant,
  val total: Long = 0,
)
