package com.wanontech.dimo

import android.content.Context
import android.os.Process
import com.wanontech.dimo.domain.Location
import org.koin.core.context.GlobalContext
import kotlin.time.ExperimentalTime

actual fun shutdown() {
  val ctx: Context = GlobalContext.get().get()
  CoreService.stop(ctx)
  Process.killProcess(Process.myPid())
}

@OptIn(ExperimentalTime::class)
actual val defaults: FlavoredDefaults =
  object : FlavoredDefaults {
    override val appTitle: String?
      get() = BuildConfig.APP_TITLE.ifBlank { null }
    override val featEngineering: Boolean
      get() = BuildConfig.FEAT_ENGINEERING
    override val featExperimental: Boolean
      get() = BuildConfig.FEAT_EXPERIMENTAL

    override val cloudData: CloudConfig
      get() =
        CloudConfig(
          featEnabled = BuildConfig.FEAT_CLOUD_DATA,
          endpoint = BuildConfig.CLOUD_DATA_ENDPOINT,
          credential = BuildConfig.CLOUD_DATA_CREDENTIAL,
          subject = BuildConfig.CLOUD_DATA_SUBJECT.ifBlank { null },
        )

    override val cloudCtrl: CloudConfig
      get() =
        CloudConfig(
          featEnabled = BuildConfig.FEAT_CLOUD_CTRL,
          endpoint = BuildConfig.CLOUD_CTRL_ENDPOINT,
          credential = BuildConfig.CLOUD_CTRL_CREDENTIAL,
          subject = BuildConfig.CLOUD_CTRL_SUBJECT.ifBlank { null },
        )

    override val updater: CloudConfig
      get() =
        CloudConfig(
          featEnabled = BuildConfig.FEAT_UPDATER,
          endpoint = BuildConfig.UPDATER_ENDPOINT,
          credential = BuildConfig.UPDATER_CREDENTIAL.ifBlank { null },
          subject = BuildConfig.UPDATER_SUBJECT.ifBlank { null },
          product = BuildConfig.UPDATER_PRODUCT.ifBlank { null },
          module = BuildConfig.UPDATER_MODULE.ifBlank { null },
        )

    override val defaultCenter: Location
      get() = Location(latitude = BuildConfig.HOME_LATITUDE, longitude = BuildConfig.HOME_LONGITUDE)

    override val tileSizeMeters: Double
      get() = BuildConfig.TILE_SIZE_METERS.toDouble()
  }

actual fun readJsonFile(fileName: String): String {
  val ctx: Context = GlobalContext.get().get()

  // Get resource ID by name dynamically
  val resourceId = ctx.resources.getIdentifier(fileName, "raw", ctx.packageName)
  if (resourceId == 0) {
    throw IllegalArgumentException("Raw resource not found: $fileName")
  }

  return ctx.resources
    .openRawResource(resourceId)
    .bufferedReader()
    .use { it.readText() }
}

actual fun currentVersionCode(): Long = BuildConfig.VERSION_CODE.toLong()
