package com.wanontech.dimo

import com.wanontech.dimo.domain.Location

interface FlavoredDefaults {
  /**
   * custom app title for client, or oem
   */
  val appTitle: String?
  val featEngineering: Boolean
  val featExperimental: Boolean

  val cloudData: CloudConfig
  val cloudCtrl: CloudConfig
  val updater: CloudConfig

  val defaultCenter: Location
  val tileSizeMeters: Double
}

data class CloudConfig(
  val featEnabled: Boolean = false,
  val endpoint: String,
  val credential: String? = null,
  val subject: String? = null,
  val product: String? = null,
  val module: String? = null,
)
