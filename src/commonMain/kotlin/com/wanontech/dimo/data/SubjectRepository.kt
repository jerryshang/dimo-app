package com.wanontech.dimo.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.benasher44.uuid.Uuid
import com.benasher44.uuid.uuidFrom
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MetricSummary
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.helper.dummyDeviceId
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString10
import com.wanontech.helper.dummySsi
import com.wanontech.helper.dummyUuid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant

class SubjectRepository(
  val db: Database,
) {
  fun allSubjects() =
    db.subjectQueries
      .selectAll()
      .executeAsList()
      .map { Subject.from(it) }

  fun createOrUpdateSubject(subject: Subject) =
    db.subjectQueries.upsert(
      id = subject.id.toString(),
      ein = subject.ein,
      note = subject.note ?: "",
      active = if (subject.active) 1 else 0,
      source = subject.source.name,
    )

  fun removeSubjects(vararg ids: String) = db.subjectQueries.delete(ids.toList())

  fun summarySubjectWithMissions(missionIds: List<Uuid>): Flow<List<SubjectSummary>> =
    db.subjectQueries
      .summarizeSubjectsByMissions(missionIds.map { it.toString() })
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { rows ->
        rows
          .map { r ->
            Subject(
              id = Uuid.fromString(r.t_id),
              ein = r.t_ein,
              note = r.t_note,
              active = r.t_active != 0L,
              source = Subject.Source.of(r.t_source),
            ) to
              (
                r.id?.let { id ->
                  Metric(
                    id = uuidFrom(id),
                    missionId = r.mission_id?.let { uuidFrom(it) } ?: dummyUuid,
                    t = r.t?.let { Instant.fromEpochMilliseconds(it) } ?: Instant.DISTANT_PAST,
                    ein = r.ein ?: dummyEin,
                    latitude = r.latitude?.toFloat() ?: Float.NaN,
                    longitude = r.longitude?.toFloat() ?: Float.NaN,
                    altitude = r.altitude?.toFloat() ?: Float.NaN,
                    olc = r.olc ?: dummyOlcString10,
                    ssi = r.ssi?.toFloat() ?: dummySsi,
                    deviceId = r.device_id ?: dummyDeviceId,
                    vehicleExt = r.vehicle_ext,
                    deviceExt = r.device_ext,
                    boardExt = r.board_ext,
                  )
                } ?: Metric.None
              )
          }.groupBy({ it.first }, { it.second })
          .map { (subject, metrics) ->
            SubjectSummary(
              subject = subject,
              summaries =
                metrics
                  .groupBy { it.missionId }
                  .mapValues { (_, value) ->
                    value.fold(MetricSummary.None) { acc, metric ->
                      if (metric == Metric.None) {
                        acc
                      } else {
                        acc.copy(
                          total = acc.total + 1,
                          lastT = if (acc.lastT > metric.t) acc.lastT else metric.t,
                          lastSsi = if (acc.lastT > metric.t) acc.lastSsi else metric.ssi,
                          avgSsi = ((acc.avgSsi.positiveOrZero() + metric.ssi.positiveOrZero()) / 2).positiveOrMinusOne(),
                        )
                      }
                    }
                  },
            )
          }
      }

  private fun Float.positiveOrZero() = if (this >= 0) this else 0.0f

  private fun Float.positiveOrMinusOne() = if (this > 0) this else dummySsi
}
