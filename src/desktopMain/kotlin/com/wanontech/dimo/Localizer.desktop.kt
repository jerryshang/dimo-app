package com.wanontech.dimo

import dev.icerock.moko.resources.desc.StringDesc

actual class Localizer {
  actual fun of(sd: StringDesc): String = sd.localized()
}
