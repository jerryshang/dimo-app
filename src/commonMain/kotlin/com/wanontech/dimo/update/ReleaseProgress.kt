package com.wanontech.dimo.update

sealed interface ReleaseProgress {
  data object Idle : ReleaseProgress

  data object Ready : ReleaseProgress

  data class Downloading(
    val fraction: Float,
  ) : ReleaseProgress

  data object Downloaded : ReleaseProgress

  data object Done : ReleaseProgress

  data class Failed(
    val message: String? = null,
  ) : ReleaseProgress
}
