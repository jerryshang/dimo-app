package com.wanontech.dimo.domain

data class Ein(
  /**
   * equipment identity number
   */
  val ein: String,
  /**
   * signal measure
   */
  val measure: Int = -1,
) {
  companion object {
    val None = Ein("", -1)
  }
}
