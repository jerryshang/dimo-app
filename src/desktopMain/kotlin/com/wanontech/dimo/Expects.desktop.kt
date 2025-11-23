package com.wanontech.dimo

import com.wanontech.dimo.domain.Location
import kotlin.system.exitProcess

// inited in server/src/main/resources/db/migration/V24.6.0__authn_tables.sql
const val DEF_CLOUD_TOKEN = "tFklHeiEpJLN4Aob"

actual fun shutdown() {
  exitProcess(0)
}

actual val defaults: FlavoredDefaults =
  object : FlavoredDefaults {
    override val appTitle: String?
      get() = null
    override val featEngineering: Boolean
      get() = true
    override val featExperimental: Boolean
      get() = true

    override val cloudData: CloudConfig
      get() =
        CloudConfig(
          featEnabled = true,
          endpoint = "http://localhost:8080/api/cloud/metrics",
          credential = DEF_CLOUD_TOKEN,
          subject = null,
        )

    override val cloudCtrl: CloudConfig
      get() =
        CloudConfig(
          featEnabled = false,
          endpoint = "http://localhost:8080/api",
          credential = DEF_CLOUD_TOKEN,
          subject = null,
        )

    override val updater: CloudConfig
      get() =
        CloudConfig(
          featEnabled = false,
          endpoint = "",
          credential = null,
          subject = null,
        )

    override val defaultCenter: Location
      get() = Location.None
    override val tileSizeMeters: Double
      get() = 10.0
  }

actual fun readJsonFile(fileName: String): String {
  val classLoader = Thread.currentThread().contextClassLoader
  val inputStream = classLoader?.getResourceAsStream("$fileName.json")
  return inputStream?.bufferedReader()?.use { it.readText() } ?: throw IllegalArgumentException("File not found: $fileName")
}

actual fun currentVersionCode(): Long = 0L
