package com.wanontech.dimo

import android.content.Context
import android.os.Process
import org.koin.core.context.GlobalContext

actual fun shutdown() {
  val ctx: Context = GlobalContext.get().get()
  CoreService.stop(ctx)
  Process.killProcess(Process.myPid())
}
