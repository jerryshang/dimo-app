package com.wanontech.dimo

import com.wanontech.dimo.cloud.DEF_CLOUD_TOKEN
import kotlin.system.exitProcess

actual fun shutdown() {
  exitProcess(0)
}

actual val defaults: FlavoredDefaults =
  object : FlavoredDefaults {
    override val appTitle: String?
      get() = null
    override val featEngineering: Boolean
      get() = true
    override val initialSubjects: List<String>
      get() = listOf()
    override val cloudApi: String
      get() = "http://localhost:8080/api"
    override val cloudToken: String
      get() = DEF_CLOUD_TOKEN
    override val syncConfig: String
      get() = "{}"
    override val copyright: String
      get() = "©2024, Wanontech LLC. All rights reserved."
  }
