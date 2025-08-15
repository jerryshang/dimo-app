package com.wanontech.dimo.data

import com.wanontech.dimo.domain.SegmentState
import com.wanontech.dimo.domain.Subject
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid
import com.wanontech.dimo.data.Metric as MetricRecord
import com.wanontech.dimo.data.Mission as MissionRecord
import com.wanontech.dimo.data.Subject as SubjectRecord
import com.wanontech.dimo.data.SyncLog as SyncLogRecord
import com.wanontech.dimo.domain.Metric as MetricDomain
import com.wanontech.dimo.domain.Mission as MissionDomain
import com.wanontech.dimo.domain.Subject as SubjectDomain
import com.wanontech.dimo.domain.SyncLog as SyncLogDomain

@OptIn(ExperimentalTime::class)
fun MetricDomain.Companion.from(r: MetricRecord) =
  MetricDomain(
    id = Uuid.parse(r.id),
    t = Instant.fromEpochMilliseconds(r.t),
    missionId = Uuid.parse(r.mission_id),
    segmentId = Uuid.parse(r.segment_id),
    segmentState = SegmentState.of(r.segment_state),
    latitude = r.latitude?.toFloat() ?: Float.NaN,
    longitude = r.longitude?.toFloat() ?: Float.NaN,
    altitude = r.altitude?.toFloat() ?: Float.NaN,
    olc = r.olc,
    ein = r.ein,
    ssi = r.ssi?.toFloat() ?: Float.NaN,
    deviceId = r.device_id,
    vehicleExt = r.vehicle_ext,
    deviceExt = r.device_ext,
    boardExt = r.board_ext,
  )

@OptIn(ExperimentalTime::class)
fun MetricDomain.saveable() =
  MetricRecord(
    id = id.toString(),
    t = t.toEpochMilliseconds(),
    mission_id = missionId.toString(),
    segment_id = segmentId.toString(),
    segment_state = segmentState.name,
    device_id = deviceId,
    latitude = latitude.toDouble(),
    longitude = longitude.toDouble(),
    altitude = altitude.toDouble(),
    olc = olc,
    ein = ein,
    ssi = ssi.toDouble(),
    vehicle_ext = vehicleExt,
    device_ext = deviceExt,
    board_ext = boardExt,
  )

fun SubjectDomain.Companion.from(r: SubjectRecord) =
  SubjectDomain(
    id = Uuid.parse(r.id),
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

@OptIn(ExperimentalTime::class)
fun MissionDomain.Companion.from(r: MissionRecord) =
  MissionDomain(
    id = Uuid.parse(r.id),
    t = Instant.fromEpochMilliseconds(r.t),
  )

@OptIn(ExperimentalTime::class)
fun MissionDomain.saveable() =
  MissionRecord(
    id = id.toString(),
    t = t.toEpochMilliseconds(),
  )

@OptIn(ExperimentalTime::class)
fun SyncLogDomain.Companion.from(r: SyncLogRecord) =
  SyncLogDomain(
    id = Uuid.parse(r.id),
    metricId = Uuid.parse(r.metric_id),
    dest = r.dest,
    state = SyncLogDomain.SyncState.of(r.state),
    t = Instant.fromEpochMilliseconds(r.t),
  )

@OptIn(ExperimentalTime::class)
fun SyncLogDomain.saveable() =
  SyncLogRecord(
    id = id.toString(),
    metric_id = metricId.toString(),
    dest = dest,
    state = state.name,
    t = t.toEpochMilliseconds(),
  )

@OptIn(ExperimentalTime::class)
fun MetricDomain.Companion.from(row: SelectMetricsByMission) =
  MetricDomain(
    id = Uuid.parse(row.id),
    missionId = Uuid.parse(row.mission_id),
    t = Instant.fromEpochMilliseconds(row.t),
    latitude = row.latitude?.toFloat() ?: Float.NaN,
    longitude = row.longitude?.toFloat() ?: Float.NaN,
    altitude = row.altitude?.toFloat() ?: Float.NaN,
    olc = row.olc,
    ein = row.ein,
    ssi = row.ssi?.toFloat() ?: Float.NaN,
    deviceId = row.device_id,
    subject =
      row.id_?.let {
        Subject(
          id = Uuid.parse(it),
          ein = row.ein,
          note = row.note,
          active = row.active != 0L,
          source = Subject.Source.of(row.source),
        )
      },
    boardExt = row.board_ext,
  )
