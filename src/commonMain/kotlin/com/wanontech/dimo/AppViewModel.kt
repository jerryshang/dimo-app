package com.wanontech.dimo

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.helper.EIN_DUMMY
import com.wanontech.helper.MockType
import com.wanontech.helper.locationFlow
import com.wanontech.helper.log
import com.wanontech.helper.mockJobs
import com.wanontech.helper.runCapturingUeFlow
import com.wanontech.helper.runTrackingUeFlow
import com.wanontech.helper.tickerFlow
import dev.icerock.moko.resources.StringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
  private val db: Database,
  private val em: EventManager,
  private val _outStream: MutableSharedFlow<MessageContent>,
  private val _deviceStream: MutableStateFlow<Device>,
  private val _moduleStream: MutableStateFlow<Module>,
  private val _einStream: MutableStateFlow<Ein>,
  private val _modalStateStream: MutableStateFlow<ModalState> = MutableStateFlow(ModalState.None),
  val prefsStream: StateFlow<UserPreferences>,
  private val prefsRepo: UserPreferencesRepository,
  private val _locationStream: MutableStateFlow<Location>,
  private val _terminalLocationStream: MutableStateFlow<Location>,
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
) : ViewModel() {
  fun updateUserPrefs(prefs: UserPreferences) = viewModelScope.launch { prefsRepo.updateMockPrefs(prefs) }

  val locationStream: StateFlow<Location> get() = _locationStream

  fun updateLocation(location: Location) = viewModelScope.launch { _locationStream.emit(location) }

  val movementStream: Flow<Pair<Location, Location>> =
    locationStream.scan(Pair(Location.None, Location.None)) { prev, curr ->
      Pair(
        prev.second,
        curr,
      )
    }

  val terminalLocationStream: StateFlow<Location> get() = _terminalLocationStream

  fun updateTerminalLocation(location: Location) = viewModelScope.launch { _terminalLocationStream.emit(location) }

  val deviceStream: StateFlow<Device> get() = _deviceStream

  fun updateDevice(state: Device) =
    viewModelScope.launch {
      _deviceStream.emit(state)
    }

  val moduleStream: StateFlow<Module> get() = _moduleStream

  fun updateModule(module: Module) =
    viewModelScope.launch {
      _moduleStream.emit(module)
    }

  // blacklist for tracking
  val einStream: StateFlow<Ein> get() = _einStream

  fun updateEin(
    ein: String,
    measure: Int = -1,
  ) = viewModelScope.launch {
    _einStream.emit(Ein(ein, measure))
  }

  val targetStream: Flow<List<Target>> =
    db.targetQueries.selectAll()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { list -> list.map { Target.from(it) } }

  val latestEinTrackingMetricStream: Flow<Metric> =
    einStream.flatMapLatest { ein ->
      db.metricQueries.selectLastTrackingByEin(ein.ein, Mission.NoneId)
        .asFlow()
        .mapToOneOrNull(Dispatchers.IO)
        .map { it?.let { Metric.from(it) } ?: Metric.None.copy(ein = ein.ein) }
    }

  val einAreaSummariesStream: Flow<List<AreaSummary>> =
    einStream.flatMapLatest {
      db.metricQueries.summarizeEinTrackingByArea(it.ein, Mission.NoneId) { olc, si ->
        AreaSummary(olc, si?.toInt() ?: 0)
      }.asFlow().mapToList(Dispatchers.IO)
    }

  val trackingSummariesStream: Flow<List<EinSummary>> =
    db.metricQueries.summarizeTrackingByMission(Mission.NoneId)
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { list ->
        list.map {
          EinSummary(
            ein = it.ein,
            lastLocation =
              Location(
                t = Instant.fromEpochMilliseconds(it.t),
                latitude = it.latitude?.toFloat() ?: Float.NaN,
                longitude = it.longitude?.toFloat() ?: Float.NaN,
                altitude = it.altitude?.toFloat() ?: Float.NaN,
              ),
            avgSi = it.avg_si?.toInt() ?: -1,
            total = it.total.toInt(),
          )
        }
      }

  val capturingSummariesStream: Flow<List<EinSummary>> =
    db.metricQueries.summarizeCapturingByMission(Mission.NoneId)
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { list ->
        list.map {
          EinSummary(
            ein = it.ein,
            lastLocation =
              Location(
                t = Instant.fromEpochMilliseconds(it.t),
                latitude = it.latitude?.toFloat() ?: Float.NaN,
                longitude = it.longitude?.toFloat() ?: Float.NaN,
                altitude = it.altitude?.toFloat() ?: Float.NaN,
              ),
            avgSi = it.avg_si.toInt(),
            total = it.total.toInt(),
          )
        }
      }.scan(listOf()) { p, c ->
        val result = p.filter { o -> c.any { n -> o.ein == n.ein } }.toMutableList()
        result.indices.forEach { i ->
          c.firstOrNull { it.ein == result[i].ein }?.let { result[i] = it }
        }
        result += (c - result.toSet())
        result.toList()
      }

  private val _eventsStream: MutableStateFlow<List<Event>> = em.eventsStream

  val eventsStream: StateFlow<List<Event>> get() = _eventsStream

  fun postEvent(res: StringResource) {
    em.post(res)
  }

  fun postString(msg: String) {
    em.post(msg)
  }

  val modalStateStream: StateFlow<ModalState> get() = _modalStateStream

  fun updateModalState(state: ModalState) =
    viewModelScope.launch {
      _modalStateStream.emit(state)
    }

  val metricsStream: Flow<List<Metric>> =
    db.metricQueries.selectAll().asFlow().mapToList(Dispatchers.IO)
      .map { it.map { r -> Metric.from(r) } }

  fun resetMetrics() =
    viewModelScope.launch {
      updateLocation(Location.None)
      db.metricQueries.deleteAll()
    }

  fun enqueueOutStream(msg: MessageContent) =
    viewModelScope.launch {
      _outStream.emit(msg)
    }

  init {
    viewModelScope.launch(Dispatchers.Default) {
      tickerFlow().collect {
        if (Clock.System.now() - _moduleStream.value.lastSeen > 5.seconds) {
          _moduleStream.emit(_moduleStream.value.deactive())
        }
      }
    }

    viewModelScope.launch(Dispatchers.Default) {
      prefsStream.mapLatest { it.mock }.collect {
        log("AppViewModel.init", "mock: ${it.enabled}")
        if (it.enabled) {
          _einStream.value = Ein(EIN_DUMMY)
          mockJobs[MockType.VEHICLE] =
            launch {
              locationFlow()
                .collect { loc ->
                  _locationStream.emit(loc)
                }
            }
          mockJobs[MockType.UE_TRACKING] =
            launch {
              runTrackingUeFlow(db, locationStream, einStream)
            }
          mockJobs[MockType.UE_CAPTURING] =
            launch {
              runCapturingUeFlow(db, locationStream)
            }
        } else {
          mockJobs.values.forEach(Job::cancel)
          _einStream.value = Ein.None
        }
      }
    }
  }
}
