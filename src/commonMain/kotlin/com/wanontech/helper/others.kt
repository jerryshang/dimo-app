@file:Suppress("ktlint:standard:filename")

package com.wanontech.helper

import com.benasher44.uuid.Uuid
import com.google.openlocationcode.OpenLocationCode

val dummyUuid = Uuid.fromString(dummyUuidString)
val omniUuid = Uuid.fromString(omniUuidString)
val dummyOlc10 = OpenLocationCode.decode(dummyOlcString10)
