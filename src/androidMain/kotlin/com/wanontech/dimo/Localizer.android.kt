package com.wanontech.dimo

import android.content.Context
import dev.icerock.moko.resources.desc.StringDesc

actual class Localizer(private val context: Context) {
  actual fun of(sd: StringDesc): String = sd.toString(context)
}
