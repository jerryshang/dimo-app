package com.wanontech.dimo.update

data class ReleaseState(
  val file: ReleaseFile?,
  val progress: ReleaseProgress,
) {
  companion object {
    val Dummy = ReleaseState(null, ReleaseProgress.None)
  }
}
