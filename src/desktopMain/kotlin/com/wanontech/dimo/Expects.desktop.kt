package com.wanontech.dimo

import com.wanontech.dimo.cloud.DEF_CLOUD_TOKEN
import com.wanontech.dimo.domain.Position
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
    override val cloudUrl: String
      get() = "http://localhost:8080/api"
    override val cloudToken: String
      get() = DEF_CLOUD_TOKEN
    override val syncConfig: String
      get() = "{}"
    override val limitedEnabled: Boolean
      get() = false
    override val releaseServer: String
      get() = ""
    override val releaseToken: String
      get() = ""
    override val defaultCenter: Position
      get() = Position.NAP
  }

actual fun readJsonFile(fileName: String): String {
  val classLoader = Thread.currentThread().contextClassLoader
  val inputStream = classLoader?.getResourceAsStream("$fileName.json")
  return inputStream?.bufferedReader()?.use { it.readText() } ?: throw IllegalArgumentException("File not found: $fileName")
}
