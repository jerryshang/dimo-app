@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.data

import com.benasher44.uuid.uuidFrom
import com.wanontech.helper.id
import kotlinx.datetime.Instant
import com.wanontech.dimo.data.Location as LocationRecord
import com.wanontech.dimo.data.Metric as MetricRecord
import com.wanontech.dimo.data.Target as TargetRecord
import com.wanontech.dimo.domain.Location as LocationDomain
import com.wanontech.dimo.domain.Metric as MetricDomain
import com.wanontech.dimo.domain.Target as TargetDomain

fun MetricDomain.Companion.from(r: MetricRecord) =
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
  MetricRecord(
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

fun TargetDomain.Companion.from(r: TargetRecord) =
  TargetDomain(
    uuidFrom(r.id),
    r.ein,
    r.type,
    r.note,
  )

fun TargetDomain.saveable() =
  TargetRecord(
    this.id.toString(),
    this.ein,
    this.type,
    this.note,
  )

fun LocationDomain.Companion.from(r: LocationRecord) =
  LocationDomain(
    t = Instant.fromEpochMilliseconds(r.t),
    latitude = r.latitude.toFloat(),
    longitude = r.longitude.toFloat(),
    altitude = r.altitude.toFloat(),
  )

fun LocationDomain.saveable() =
  LocationRecord(
    id = id().toString(),
    t = t.toEpochMilliseconds(),
    latitude = latitude.toDouble(),
    longitude = longitude.toDouble(),
    altitude = altitude.toDouble(),
    vehicle_id = "",
    vehicle_ext = null,
  )
