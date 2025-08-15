package com.wanontech.helper

import ulid.ULID
import kotlin.time.Clock
import kotlin.time.ExperimentalTime
import kotlin.uuid.Uuid

@OptIn(ExperimentalTime::class)
fun id(epoch: Long = Clock.System.now().toEpochMilliseconds()) = kotlin.uuid.Uuid.fromByteArray(ULID.nextULID(epoch).toBytes())

fun Uuid.epoch() = ULID.fromBytes(toByteArray()).timestamp

val dummyUuid = Uuid.parse(dummyUuidString)

val omniUuid = Uuid.parse(omniUuidString)
