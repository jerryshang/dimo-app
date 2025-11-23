package com.wanontech.dimo.update

data class ReleaseState(
  val available: List<UpdateInfo> = emptyList(),
  val selected: UpdateInfo? = null,
  val progress: ReleaseProgress = ReleaseProgress.Idle,
) {
  companion object {
    val Dummy = ReleaseState()
  }
}
