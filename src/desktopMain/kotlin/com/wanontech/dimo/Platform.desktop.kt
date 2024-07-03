package com.wanontech.dimo

actual class Platform actual constructor() {
  actual val name: String
    get() = System.getProperty("os.name") + System.getProperty("os.version")
}
