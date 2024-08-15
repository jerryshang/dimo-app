package com.wanontech.dimo

import android.content.Context
import android.os.Process
import org.koin.core.context.GlobalContext

actual fun shutdown() {
  val ctx: Context = GlobalContext.get().get()
  CoreService.stop(ctx)
  Process.killProcess(Process.myPid())
}

actual val defaults: FlavoredDefaults =
  object : FlavoredDefaults {
    override val appTitle: String?
      get() = if (BuildConfig.APP_TITLE.isBlank()) null else BuildConfig.APP_TITLE
    override val initialSubjects: List<String>
      get() = if (BuildConfig.SUBJECTS.isNotBlank()) BuildConfig.SUBJECTS.split(",") else listOf()
    override val cloudApi: String
      get() = BuildConfig.CLOUD_API
    override val cloudToken: String
      get() = BuildConfig.CLOUD_TOKEN
  }
