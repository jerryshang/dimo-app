package com.wanontech.dimo

import kotlin.system.exitProcess

actual fun shutdown() {
  exitProcess(0)
}
