package com.wanontech.dimo

import android.content.Context
import android.os.Process
import com.wanontech.dimo.domain.Position
import org.koin.core.context.GlobalContext

actual fun shutdown() {
  val ctx: Context = GlobalContext.get().get()
  CoreService.stop(ctx)
  Process.killProcess(Process.myPid())
}

actual val defaults: FlavoredDefaults =
  object : FlavoredDefaults {
    override val appTitle: String?
      get() = BuildConfig.APP_TITLE.ifBlank { null }
    override val featEngineering: Boolean
      get() = BuildConfig.FEAT_ENGINEERING
    override val cloudUrl: String
      get() = BuildConfig.CLOUD_URL
    override val cloudToken: String
      get() = BuildConfig.CLOUD_TOKEN
    override val syncConfig: String
      get() = "{}"
    override val limitedEnabled: Boolean
      get() = BuildConfig.LIMITED_ENABLED
    override val releaseServer: String
      get() = BuildConfig.RELEASE_SERVER
    override val releaseToken: String
      get() = BuildConfig.RELEASE_TOKEN
    override val defaultCenter: Position
      get() = Position(BuildConfig.CENTER_LAT, BuildConfig.CENTER_LNG)
  }

actual fun readJsonFile(fileName: String): String {
  val ctx: Context = GlobalContext.get().get()

  return ctx.resources
    .openRawResource(R.raw.preset)
    .bufferedReader()
    .use { it.readText() }
}
