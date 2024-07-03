package com.wanontech.dimo.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.benasher44.uuid.Uuid
import com.benasher44.uuid.uuidFrom
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MetricSummary
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.domain.TargetSummary
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString10
import com.wanontech.helper.dummyUuid
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant

class TargetRepository(
  val db: Database,
) {
  fun createOrUpdateTarget(target: Target) =
    db.targetQueries.upsert(
      id = target.id.toString(),
      ein = target.ein,
      note = target.note ?: "",
      active = if (target.active) 1 else 0,
      source = target.source.name,
    )

  fun removeTargets(vararg ids: String) = db.targetQueries.delete(ids.toList())

  fun removeTargetByEin(ein: String) = db.targetQueries.deleteByEin(ein)

  fun summaryTargetWithMissions(
    missionIds: List<Uuid>,
    coroutineScope: CoroutineScope,
  ): Flow<List<TargetSummary>> =
    db.targetQueries
      .summarizeTargetsByMissions(missionIds.map { it.toString() })
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { rows ->
        rows
          .map { r ->
            Target(
              id = Uuid.fromString(r.t_id),
              ein = r.t_ein,
              note = r.t_note,
              active = r.t_active != 0L,
              source = Target.TargetSource.of(r.t_source),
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
                    si = r.si?.toInt() ?: -1,
                    vehicleExt = r.vehicle_ext,
                    deviceExt = r.device_ext,
                    moduleExt = r.module_ext,
                  )
                } ?: Metric.None
              )
          }.groupBy({ it.first }, { it.second })
          .map { (target, metrics) ->
            TargetSummary(
              target = target,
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
                          lastSi = if (acc.lastT > metric.t) acc.lastSi else metric.si,
                          avgSi = ((acc.avgSi.positiveOrZero() + metric.si.positiveOrZero()) / 2).positiveOrMinusOne(),
                        )
                      }
                    }
                  },
            )
          }
      }

  private fun Int.positiveOrZero() = if (this >= 0) this else 0

  private fun Int.positiveOrMinusOne() = if (this > 0) this else -1
}
