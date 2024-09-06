package com.wanontech.dimo.data

import com.benasher44.uuid.uuidFrom
import kotlinx.datetime.Instant
import com.wanontech.dimo.data.Metric as MetricRecord
import com.wanontech.dimo.data.Mission as MissionRecord
import com.wanontech.dimo.data.Subject as SubjectRecord
import com.wanontech.dimo.data.SyncLog as SyncLogRecord
import com.wanontech.dimo.domain.Metric as MetricDomain
import com.wanontech.dimo.domain.Mission as MissionDomain
import com.wanontech.dimo.domain.Subject as SubjectDomain
import com.wanontech.dimo.domain.SyncLog as SyncLogDomain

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
    ssi = r.ssi?.toFloat() ?: Float.NaN,
    vehicleExt = r.vehicle_ext,
    deviceExt = r.device_ext,
    moduleExt = r.module_ext,
  )

fun MetricDomain.saveable() =
  MetricRecord(
    id = id.toString(),
    t = t.toEpochMilliseconds(),
    mission_id = missionId.toString(),
    segment_id = segmentId.toString(),
    segment_state = segmentState.name,
    ein = ein,
    latitude = latitude.toDouble(),
    longitude = longitude.toDouble(),
    altitude = altitude.toDouble(),
    olc = olc,
    ssi = ssi.toDouble(),
    device_id = deviceId,
    vehicle_ext = vehicleExt,
    device_ext = deviceExt,
    module_ext = moduleExt,
  )

fun SubjectDomain.Companion.from(r: SubjectRecord) =
  SubjectDomain(
    id = uuidFrom(r.id),
    ein = r.ein,
    note = r.note,
    active = r.active > 0,
    source = SubjectDomain.Source.of(r.source),
  )

fun SubjectDomain.saveable() =
  SubjectRecord(
    id = this.id.toString(),
    ein = this.ein,
    note = this.note,
    active = if (this.active) 1 else 0,
    source = this.source.name,
  )

fun MissionDomain.Companion.from(r: MissionRecord) =
  MissionDomain(
    id = uuidFrom(r.id),
    t = Instant.fromEpochMilliseconds(r.t),
  )

fun MissionDomain.saveable() =
  MissionRecord(
    id = id.toString(),
    t = t.toEpochMilliseconds(),
  )

fun SyncLogDomain.Companion.from(r: SyncLogRecord) =
  SyncLogDomain(
    id = uuidFrom(r.id),
    metricId = uuidFrom(r.metric_id),
    dest = r.dest,
    state = SyncLogDomain.SyncState.valueOf(r.state),
    t = Instant.fromEpochMilliseconds(r.t),
  )

fun SyncLogDomain.saveable() =
  SyncLogRecord(
    id = id.toString(),
    metric_id = metricId.toString(),
    dest = dest,
    state = state.name,
    t = t.toEpochMilliseconds(),
  )
