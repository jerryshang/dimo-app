package com.wanontech.dimo

import com.wanontech.dimo.cloud.DEF_CLOUD_TOKEN
import com.wanontech.dimo.domain.Location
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

    override val cloudData: CloudConfig
      get() =
        CloudConfig(
          enabled = true,
          endpoint = "http://localhost:8080/api",
          credential = DEF_CLOUD_TOKEN,
          subject = null,
        )

    override val cloudCtrl: CloudConfig
      get() =
        CloudConfig(
          enabled = true,
          endpoint = "http://localhost:8080/api",
          credential = DEF_CLOUD_TOKEN,
          subject = null,
        )

    override val updater: CloudConfig
      get() =
        CloudConfig(
          enabled = false,
          endpoint = "",
          credential = null,
          subject = null,
        )

    override val defaultCenter: Location
      get() = Location.None
  }

actual fun readJsonFile(fileName: String): String {
  val classLoader = Thread.currentThread().contextClassLoader
  val inputStream = classLoader?.getResourceAsStream("$fileName.json")
  return inputStream?.bufferedReader()?.use { it.readText() } ?: throw IllegalArgumentException("File not found: $fileName")
}
