package com.wanontech.dimo.ui

import kotlin.time.ExperimentalTime
import kotlin.time.Instant

data class CloudState(
  val enabled: Boolean,
  val pushState: PushState,
) {
  companion object {
    val Default = CloudState(enabled = false, pushState = PushState.Idle)
  }
}

sealed interface PushState {
  data object Offline : PushState

  data object Idle : PushState

  data class Uploading
    @OptIn(ExperimentalTime::class)
    constructor(
      val t: Instant,
    ) : PushState

  data class Error(
    val code: Int = 0,
  ) : PushState
}
