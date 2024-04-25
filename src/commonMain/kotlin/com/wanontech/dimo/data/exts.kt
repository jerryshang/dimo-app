package com.wanontech.dimo.data

import com.benasher44.uuid.uuidFrom
import kotlinx.datetime.Instant
import com.wanontech.dimo.data.Metric as MetricResult
import com.wanontech.dimo.data.Target as TargetResult
import com.wanontech.dimo.domain.Metric as MetricDomain
import com.wanontech.dimo.domain.Target as TargetDomain

fun MetricDomain.Companion.from(r: MetricResult) =
  MetricDomain(
    uuidFrom(r.id),
    Instant.fromEpochMilliseconds(r.t),
    r.ein,
    r.signal_level?.toInt(),
    r.latitude?.toFloat(),
    r.longitude?.toFloat(),
    r.altitude?.toFloat(),
    r.module_id,
    r.rf_level?.toInt(),
    r.vehicle_ext,
    r.module_ext,
  )

fun MetricDomain.saveable() =
  MetricResult(
    this.id.toString(),
    this.t.toEpochMilliseconds(),
    this.ein,
    signalLevel?.toLong(),
    latitude?.toDouble(),
    longitude?.toDouble(),
    altitude?.toDouble(),
    moduleId,
    rfLevel?.toLong(),
    vehicleExt,
    moduleExt,
  )

fun TargetDomain.Companion.from(r: TargetResult) =
  TargetDomain(
    uuidFrom(r.id),
    r.ein,
    r.type,
    r.note,
  )

fun TargetDomain.saveable() =
  TargetResult(
    this.id.toString(),
    this.ein,
    this.type,
    this.note,
  )
