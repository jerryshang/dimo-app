package com.wanontech.dimo.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.createMission
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.EinSummaryWithNote
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.helper.dummyEin
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

class HistoryViewModel(
  private val db: Database,
  val missionStream: MutableStateFlow<Mission>,
) : ViewModel() {
  // should empty when leave, and init with mission when enter
  @OptIn(ExperimentalTime::class)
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

  @OptIn(ExperimentalTime::class)
  fun vacuum() =
    viewModelScope.launch(Dispatchers.IO) {
      db.functionalQueries.vacuumDataExceptSubjects()
      val id = createMission(db, missionStream)
      _criteriaStream.value = MetricCriteria(listOf(id))
    }

  @OptIn(ExperimentalCoroutinesApi::class)
  val metricsStreamByCriteria: Flow<List<Metric>> =
    criteriaStream.map { it.missionIds }.flatMapLatest { missionIds ->
      db.metricQueries
        .selectMetricsByMission(missionIds.isEmpty(), missionIds.map { it.toString() })
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { rows ->
          rows.map { row -> Metric.from(row) }
        }
    }

  @OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
  val einSummaries: Flow<List<EinSummaryWithNote>> =
    criteriaStream.map { it.missionIds }.flatMapLatest { missionIds ->
      db.metricQueries
        .summaryEinWithNote(missionIds.isEmpty(), missionIds.map { it.toString() })
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { rows ->
          rows.map { row ->
            EinSummaryWithNote(
              ein = row.ein,
              note = row.note,
              lastSeen =
                row.last_seen?.let { Instant.fromEpochMilliseconds(it) }
                  ?: Instant.DISTANT_PAST,
              total = row.total,
            )
          }
        }
    }

  @OptIn(ExperimentalTime::class)
  val missionSummariesStream: StateFlow<List<MissionSummary>> =
    db.missionQueries
      .summarizeByMission()
      .asFlow()
      .mapToList(viewModelScope.coroutineContext)
      .map { rows ->
        rows
          .map { row ->
            MissionSummary(
              id = Uuid.parse(row.id),
              t = Instant.fromEpochMilliseconds(row.t),
              tMin = Instant.fromEpochMilliseconds(row.t_min),
              tMax = Instant.fromEpochMilliseconds(row.t_max),
              total = row.total,
            )
          }.filter { it.total > 0 }
      }.stateIn(viewModelScope, SharingStarted.Eagerly, listOf())
}
