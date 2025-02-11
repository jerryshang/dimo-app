package com.wanontech.dimo.update

data class ReleaseState(
  val file: UpdateInfo?,
  val progress: ReleaseProgress,
) {
  companion object {
    val Dummy = ReleaseState(null, ReleaseProgress.None)
  }
}
