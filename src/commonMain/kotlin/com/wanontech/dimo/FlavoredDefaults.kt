package com.wanontech.dimo

import com.wanontech.dimo.domain.Position

interface FlavoredDefaults {
  val appTitle: String?
  val featEngineering: Boolean
  val cloudUrl: String
  val cloudToken: String
  val syncConfig: String
  val limitedEnabled: Boolean
  val releaseServer: String
  val releaseToken: String
  val defaultCenter: Position
}
