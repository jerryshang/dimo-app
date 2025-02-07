package com.wanontech.helper

import kotlinx.datetime.Clock
import ulid.ULID
import kotlin.uuid.Uuid

fun id(epoch: Long = Clock.System.now().toEpochMilliseconds()) = kotlin.uuid.Uuid.fromByteArray(ULID.nextULID(epoch).toBytes())

fun Uuid.epoch() = ULID.fromBytes(toByteArray()).timestamp

val dummyUuid = Uuid.parse(dummyUuidString)

val omniUuid = Uuid.parse(omniUuidString)
