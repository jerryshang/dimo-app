package com.wanontech.dimo.data

import com.benasher44.uuid.uuidFrom
import kotlinx.datetime.Instant
import com.wanontech.dimo.data.Metric as MetricResult
import com.wanontech.dimo.data.Target as TargetResult
import com.wanontech.dimo.domain.Metric as MetricDomain
import com.wanontech.dimo.domain.Target as TargetDomain

fun MetricDomain.Companion.from(r: MetricResult) =
  MetricDomain(
    id = uuidFrom(r.id),
    t = Instant.fromEpochMilliseconds(r.t),
    ein = r.ein,
    latitude = r.latitude?.toFloat(),
    longitude = r.longitude?.toFloat(),
    altitude = r.altitude?.toFloat(),
    moduleId = r.module_id,
    signalLevel = r.signal_level?.toInt(),
    rfLevel = r.rf_level?.toInt(),
    vehicleExt = r.vehicle_ext,
    moduleExt = r.module_ext,
  )

fun MetricDomain.saveable() =
  MetricResult(
    id = id.toString(),
    t = t.toEpochMilliseconds(),
    ein = ein,
    latitude = latitude?.toDouble(),
    longitude = longitude?.toDouble(),
    altitude = altitude?.toDouble(),
    module_id = moduleId,
    signal_level = signalLevel?.toLong(),
    rf_level = rfLevel?.toLong(),
    vehicle_ext = vehicleExt,
    module_ext = moduleExt,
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
