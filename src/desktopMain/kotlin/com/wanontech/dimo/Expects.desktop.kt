package com.wanontech.dimo

import com.wanontech.dimo.cloud.defaultCloudApi
import com.wanontech.dimo.cloud.defaultCloudToken
import kotlin.system.exitProcess

actual fun shutdown() {
  exitProcess(0)
}

actual val defaults: FlavoredDefaults =
  object : FlavoredDefaults {
    override val initialSubjects: List<String>
      get() = listOf()
    override val cloudApi: String
      get() = defaultCloudApi
    override val cloudToken: String
      get() = defaultCloudToken
  }
