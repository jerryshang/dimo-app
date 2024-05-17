@file:Suppress("ktlint:standard:filename")

package com.wanontech.dimo.data

import com.benasher44.uuid.uuidFrom
import com.wanontech.dimo.domain.Target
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
    missionId = uuidFrom(r.mission_id),
    t = Instant.fromEpochMilliseconds(r.t),
    ein = r.ein,
    latitude = r.latitude?.toFloat() ?: Float.NaN,
    longitude = r.longitude?.toFloat() ?: Float.NaN,
    altitude = r.altitude?.toFloat() ?: Float.NaN,
    olc = r.olc,
    si = r.si.toInt(),
    vehicleExt = r.vehicle_ext,
    deviceExt = r.device_ext,
    moduleExt = r.module_ext,
  )

fun MetricDomain.saveable() =
  MetricRecord(
    id = id.toString(),
    mission_id = missionId.toString(),
    t = t.toEpochMilliseconds(),
    ein = ein,
    latitude = latitude.toDouble(),
    longitude = longitude.toDouble(),
    altitude = altitude.toDouble(),
    olc = olc,
    si = si.toLong(),
    vehicle_ext = vehicleExt,
    device_ext = deviceExt,
    module_ext = moduleExt,
  )

fun TargetDomain.Companion.from(r: TargetRecord) =
  TargetDomain(
    id = uuidFrom(r.id),
    ein = r.ein,
    note = r.note,
    applied = r.applied > 0,
    type = r.type,
    source = Target.TargetSource.of(r.source),
  )

fun TargetDomain.saveable() =
  TargetRecord(
    id = this.id.toString(),
    ein = this.ein,
    note = this.note,
    applied = if (this.applied) 1 else 0,
    type = this.type,
    source = this.source.name,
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
