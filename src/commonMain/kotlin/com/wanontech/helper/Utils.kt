package com.wanontech.helper

import com.benasher44.uuid.Uuid
import com.benasher44.uuid.bytes
import com.benasher44.uuid.uuidOf
import kotlinx.datetime.Clock
import ulid.ULID

fun id(epoch: Long = Clock.System.now().toEpochMilliseconds()) = uuidOf(ULID.nextULID(epoch).toBytes())

fun Uuid.epoch() = ULID.fromBytes(bytes).timestamp

val dummyUuid = Uuid.fromString(dummyUuidString)
val omniUuid = Uuid.fromString(omniUuidString)
