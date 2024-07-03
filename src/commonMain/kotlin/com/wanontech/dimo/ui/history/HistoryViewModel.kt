package com.wanontech.dimo.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.benasher44.uuid.Uuid
import com.wanontech.dimo.Platform
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.TargetRepository
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MetricWithTargetSummary
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.domain.TargetSummary
import com.wanontech.helper.dummyEin
import com.wanontech.helper.id
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.datetime.Instant
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class HistoryViewModel(
  private val db: Database,
  private val targetRepo: TargetRepository,
  val missionStream: MutableStateFlow<Mission>,
) : ViewModel(),
  KoinComponent {
  private val platform: Platform by inject()
  val platformName = platform.name

  // should empty when leave, and init with mission when enter
  private val _dataFilterStream = MutableStateFlow(HistoryDataFilter(listOf()))
  val dataFilterStream: StateFlow<HistoryDataFilter> = _dataFilterStream.asStateFlow()

  private val _currentEinStream = MutableStateFlow(dummyEin)
  val currentEinStream: StateFlow<String> = _currentEinStream

  fun updateDataFilter(filter: HistoryDataFilter) =
    viewModelScope.launch {
      _dataFilterStream.emit(filter)
    }

  fun updateCurrentEin(ein: String) =
    viewModelScope.launch {
      _currentEinStream.emit(ein)
    }

  fun saveTarget(target: Target) =
    viewModelScope.launch {
      targetRepo.createOrUpdateTarget(target)
    }

  fun saveTarget(ein: String) =
    viewModelScope.launch {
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
    viewModelScope.launch {
      db.functionalQueries.vacuumDataExceptTarget()
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  val metricSummariesStreamByCurrent: Flow<List<MetricWithTargetSummary>> =
    missionStream.flatMapLatest { currentMission ->
      fetchByMissions(listOf(currentMission.id.toString()))
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  val metricSummariesStreamByFilter: Flow<List<MetricWithTargetSummary>> =
    dataFilterStream.flatMapLatest { dataFilter ->
      fetchByMissions(dataFilter.missionIds)
    }

  private fun fetchByMissions(missionIds: List<String>): Flow<List<MetricWithTargetSummary>> =
    db.metricQueries
      .selectMetricWithTargetByMissions(missionIds)
      .asFlow()
      .mapToList(viewModelScope.coroutineContext)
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
          }.fold(listOf()) { acc, metric ->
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
          }
      }

  @OptIn(ExperimentalCoroutinesApi::class)
  val targetSummariesStreamByCurrent: Flow<List<TargetSummary>> =
    missionStream.flatMapConcat { currentMission ->
      targetRepo.summaryTargetWithMissions(listOf(currentMission.id.toString()), viewModelScope)
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  val targetSummariesStreamByFilter: Flow<List<TargetSummary>> =
    dataFilterStream.flatMapLatest { dataFilter ->
      targetRepo.summaryTargetWithMissions(dataFilter.missionIds, viewModelScope)
    }
}
