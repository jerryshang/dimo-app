package com.wanontech.dimo

import dev.icerock.moko.resources.desc.StringDesc

expect class Localizer {
  fun of(sd: StringDesc): String
}
