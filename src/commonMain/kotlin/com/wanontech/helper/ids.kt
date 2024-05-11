package com.wanontech.helper

import com.benasher44.uuid.uuidOf
import com.google.openlocationcode.OpenLocationCode
import kotlinx.datetime.Clock
import ulid.ULID

fun id() = uuidOf(ULID.nextULID(Clock.System.now().toEpochMilliseconds()).toBytes())

val Nowhere = OpenLocationCode.decode("99999999+999")
