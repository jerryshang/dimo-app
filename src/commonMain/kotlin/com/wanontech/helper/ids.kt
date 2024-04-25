package com.wanontech.helper

import com.benasher44.uuid.uuidOf
import kotlinx.datetime.Clock
import ulid.ULID

fun id() = uuidOf(ULID.nextULID(Clock.System.now().toEpochMilliseconds()).toBytes())
