package com.wanontech.dimo.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.benasher44.uuid.Uuid
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.TargetRepository
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MetricWithTargetSummary
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.domain.TargetSummary
import com.wanontech.helper.dummyEin
import com.wanontech.helper.id
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant

class HistoryViewModel(
  private val db: Database,
  private val targetRepo: TargetRepository,
  val missionStream: MutableStateFlow<Mission>,
) : ViewModel() {
  // should empty when leave, and init with mission when enter
  private val _criteriaStream = MutableStateFlow(MetricCriteria(listOf()))
  val criteriaStream: StateFlow<MetricCriteria> = _criteriaStream.asStateFlow()

  private val _currentEinStream = MutableStateFlow(dummyEin)
  val currentEinStream: StateFlow<String> = _currentEinStream

  fun updateCriteria(filter: MetricCriteria) =
    viewModelScope.launch {
      _criteriaStream.emit(filter)
    }

  fun updateCurrentEin(ein: String) =
    viewModelScope.launch {
      _currentEinStream.emit(ein)
    }

  fun saveTarget(target: Target) =
    viewModelScope.launch(Dispatchers.IO) {
      targetRepo.createOrUpdateTarget(target)
    }

  fun saveTarget(ein: String) =
    viewModelScope.launch(Dispatchers.IO) {
      targetRepo.createOrUpdateTarget(
        Target(
          id = id(),
          ein = ein,
          note = ein.takeLast(4),
          active = false,
          source = Target.TargetSource.Local,
        ),
      )
    }

  fun removeTarget(ein: String) =
    viewModelScope.launch {
      targetRepo.removeTargetByEin(ein)
    }

  fun removeTarget(target: Target) =
    viewModelScope.launch {
      targetRepo.removeTargets(target.id.toString())
    }

  fun vacuum() =
    viewModelScope.launch(Dispatchers.IO) {
      db.functionalQueries.vacuumDataExceptTarget()
    }

  val allMetrics: Flow<List<Metric>> =
    db.metricQueries
      .selectAllMetricWithTarget()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { rows ->
        rows
          .map { row ->
            Metric(
              id = Uuid.fromString(row.id),
              missionId = Uuid.fromString(row.mission_id),
              t = Instant.fromEpochMilliseconds(row.t),
              latitude = row.latitude?.toFloat() ?: Float.NaN,
              longitude = row.longitude?.toFloat() ?: Float.NaN,
              altitude = row.altitude?.toFloat() ?: Float.NaN,
              olc = row.olc,
              ein = row.ein,
              si = row.si.toInt(),
              target =
                row.id_?.let {
                  Target(
                    id = Uuid.fromString(it),
                    ein = row.ein,
                    note = row.note,
                    active = row.active != 0L,
                    source = Target.TargetSource.of(row.source),
                  )
                },
            )
          }
      }

  private fun List<Metric>.summary() =
    fold(listOf<MetricWithTargetSummary>()) { acc, metric ->
      if (acc.any { it.ein == metric.ein }) {
        acc.map {
          if (it.ein == metric.ein) {
            it.copy(records = it.records + metric)
          } else {
            it
          }
        }
      } else {
        acc +
          MetricWithTargetSummary(
            ein = metric.ein,
            target = metric.target,
            records = listOf(metric),
          )
      }
    }.sortedBy { it.records.minOf(Metric::t) }

  val metricSummariesStreamOfCurrent: Flow<List<MetricWithTargetSummary>> =
    allMetrics
      .combine(missionStream) { metrics, currentMission ->
        metrics
          .filter { it.missionId == currentMission.id }
      }.map { it.summary() }

  val metricSummariesStreamByCriteria: Flow<List<MetricWithTargetSummary>> =
    allMetrics
      .combine(criteriaStream) { metrics, criteria ->
        metrics
          .filter { criteria.missionIds.isEmpty() || it.missionId in criteria.missionIds }
      }.map { it.summary() }

  @OptIn(ExperimentalCoroutinesApi::class)
  val targetSummariesStreamByCurrent: Flow<List<TargetSummary>> =
    missionStream.flatMapConcat { currentMission ->
      targetRepo.summaryTargetWithMissions(listOf(currentMission.id), viewModelScope)
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  val targetSummariesStreamByFilter: Flow<List<TargetSummary>> =
    criteriaStream.flatMapLatest { dataFilter ->
      targetRepo.summaryTargetWithMissions(dataFilter.missionIds, viewModelScope)
    }

  val missionSummariesStream: StateFlow<List<MissionSummary>> =
    db.missionQueries
      .selectAllSummaries()
      .asFlow()
      .mapToList(viewModelScope.coroutineContext)
      .map { rows ->
        rows
          .map { row ->
            MissionSummary(
              id = Uuid.fromString(row.id),
              t = Instant.fromEpochMilliseconds(row.t),
              tMin = Instant.fromEpochMilliseconds(row.t_min),
              tMax = Instant.fromEpochMilliseconds(row.t_max),
              total = row.total,
            )
          }.filter { it.total > 0 }
      }.stateIn(viewModelScope, SharingStarted.Eagerly, listOf())
}
