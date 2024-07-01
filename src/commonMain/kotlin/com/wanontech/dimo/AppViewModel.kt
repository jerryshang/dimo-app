package com.wanontech.dimo

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.benasher44.uuid.Uuid
import com.wanontech.dimo.Event.Type
import com.wanontech.dimo.cloud.handleUpload
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.from
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.AreaSummary
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.alpha.updateAlphaTargets
import com.wanontech.dimo.module.beta.handlePolling
import com.wanontech.dimo.module.beta.next
import com.wanontech.dimo.module.beta.updateBetaTargets
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_cleared_targets
import com.wanontech.dimo.resources.event_pushed_targets
import com.wanontech.helper.MockType
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString10
import com.wanontech.helper.dummySignalLevel
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import com.wanontech.helper.log
import com.wanontech.helper.mockDeviceFlow
import com.wanontech.helper.mockJobs
import com.wanontech.helper.mockLocationFlow
import com.wanontech.helper.mockModuleFlow
import com.wanontech.helper.runMockUeCaptureFlow
import com.wanontech.helper.runMockUeDetectionFlow
import com.wanontech.helper.tickerFlow
import fmtHex
import hexToBytes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.jetbrains.compose.resources.StringResource
import java.util.UUID
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class AppViewModel(
  val db: Database,
  val em: EventManager,
  private val _outStream: MutableSharedFlow<MessageContent>,
  private val rawOutStream: MutableSharedFlow<ByteArray>,
  private val _deviceStream: MutableStateFlow<Device>,
  private val _moduleStream: MutableStateFlow<Module>,
  private val _modalStateStream: MutableStateFlow<ModalState> = MutableStateFlow(ModalState.None),
  val prefsStream: StateFlow<UserPreferences>,
  private val prefsRepo: UserPreferencesRepository,
  private val _locationStream: MutableStateFlow<Location>,
  private val _terminalLocationStream: MutableStateFlow<Location>,
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  val missionStream: MutableStateFlow<Mission>,
) : ViewModel() {
  private val _focusedEinStream = MutableStateFlow(dummyEin)
  val focusedEinStream: StateFlow<String> get() = _focusedEinStream

  fun updateFocusedEin(ein: String) =
    viewModelScope.launch {
      _focusedEinStream.emit(ein)
    }

  private val _pollingStateStream: MutableStateFlow<PollingState> =
    MutableStateFlow(PollingState.None)
  val pollingStateStream: StateFlow<PollingState> get() = _pollingStateStream

  fun updatePollingState(status: PollingState.PollingStatus) =
    viewModelScope.launch {
      _pollingStateStream.value.let {
        _pollingStateStream.emit(it.next(status))
      }
    }

  fun updateUserPrefs(prefs: UserPreferences) = viewModelScope.launch { prefsRepo.updatePrefs(prefs) }

  private val locationStream: StateFlow<Location> get() = _locationStream

  private fun updateLocation(location: Location) = viewModelScope.launch { _locationStream.emit(location) }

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

  val activeSummariesStream: Flow<Map<String, List<AreaSummary>>> =
    missionStream.flatMapLatest {
      db.metricQueries
        .summarizeActiveDetectionsByMission(it.id.toString()) { ein: String, olc: String?, si: Double? ->
          Pair(
            ein,
            AreaSummary(
              olc = olc ?: dummyOlcString10,
              ein = ein,
              si = si?.toInt() ?: -1,
              cnt = -1,
            ),
          )
        }.asFlow()
        .mapToList(Dispatchers.IO)
        .map { list ->
          list.groupBy({ it.first }) { it.second }
        }
    }

  val detectionsStream: Flow<List<Metric>> =
    missionStream.flatMapLatest {
      db.metricQueries
        .lastActiveDetectionsByMission(it.id.toString())
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { list ->
          list.map { r ->
            Metric(
              id = r.id?.let { UUID.fromString(it) } ?: dummyUuid,
              missionId = r.mission_id?.let { UUID.fromString(it) } ?: dummyUuid,
              t = r.t?.let { Instant.fromEpochMilliseconds(it) } ?: Instant.DISTANT_PAST,
              latitude = r.latitude?.toFloat() ?: Float.NaN,
              longitude = r.longitude?.toFloat() ?: Float.NaN,
              altitude = r.altitude?.toFloat() ?: Float.NaN,
              olc = r.olc ?: dummyOlcString10,
              ein = r.t_ein,
              si = r.si?.toInt() ?: -1,
              vehicleExt = r.vehicle_ext,
              deviceExt = r.device_ext,
              moduleExt = r.module_ext,
            )
          }
        }
    }

  val activeDetectionsStream: Flow<List<Target>> =
    missionStream.flatMapLatest { mission ->
      db.targetQueries
        .lastActiveDetectionsByMission(mission.id.toString())
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { list ->
          list.map { r ->
            Target(
              id = Uuid.fromString(r.t_id),
              ein = r.t_ein,
              note = r.t_note,
              active = r.t_active != 0L,
              source = Target.TargetSource.of(r.t_source),
              lastMetric =
                Metric(
                  id = r.id?.let { UUID.fromString(it) } ?: dummyUuid,
                  missionId = r.mission_id?.let { UUID.fromString(it) } ?: dummyUuid,
                  t = r.t?.let { Instant.fromEpochMilliseconds(it) } ?: Instant.DISTANT_PAST,
                  latitude = r.latitude?.toFloat() ?: Float.NaN,
                  longitude = r.longitude?.toFloat() ?: Float.NaN,
                  altitude = r.altitude?.toFloat() ?: Float.NaN,
                  olc = r.olc ?: dummyOlcString10,
                  ein = r.ein ?: r.t_ein,
                  si = r.si?.toInt() ?: dummySignalLevel,
                  vehicleExt = r.vehicle_ext,
                  deviceExt = r.device_ext,
                  moduleExt = r.module_ext,
                ),
            )
          }
        }
    }

  val newDetectionStream: MutableSharedFlow<Boolean> = MutableSharedFlow()

  val capturesStream: Flow<List<EinSummary>> =
    missionStream.flatMapLatest {
      db.metricQueries
        .summarizeCapturesByMission(it.id.toString())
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
        }
        // 🤔 looks like not needed anymore!!! summarized already in the sql statement.
        .scan(listOf()) { p, c ->
          val result = p.filter { o -> c.any { n -> o.ein == n.ein } }.toMutableList()
          result.indices.forEach { i ->
            c.firstOrNull { it.ein == result[i].ein }?.let { result[i] = it }
          }
          result += (c - result.toSet())
          result.toList()
        }
    }

  private val _eventsStream: MutableStateFlow<List<Event>> = em.eventsStream

  val eventsStream: StateFlow<List<Event>> get() = _eventsStream

  fun postString(
    type: Type = Type.Info,
    msg: String,
  ) = em.post(type, msg)

  fun postEvent(
    type: Type = Type.Info,
    res: StringResource,
    vararg params: Any,
  ) = em.post(type, res, params)

  fun resetEvents() = run { _eventsStream.value = listOf() }

  val modalStateStream: StateFlow<ModalState> get() = _modalStateStream

  fun updateModalState(state: ModalState) =
    viewModelScope.launch {
//      log("vm.updateModalState", "$state")
      _modalStateStream.emit(state)
    }

  val metricsStream: Flow<List<Metric>> =
    db.metricQueries
      .selectAll()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { it.map { r -> Metric.from(r) } }

  fun resetMetrics() =
    viewModelScope.launch {
      updateLocation(Location.None)
      db.metricQueries.deleteAll()
    }

  fun enqueueOutStream(msg: MessageContent) =
    viewModelScope.launch {
//      log("AppViewModel.enqueue", "$msg")
      _outStream.emit(msg)
    }

  fun enqueueRawOutStream(msg: String) =
    viewModelScope.launch {
      val bytes = msg.hexToBytes()
      log("AppViewModel.enqRaw", " msg: $msg")
      log("AppViewModel.enqRaw", "bytes: ${bytes.fmtHex()}")
      rawOutStream.emit(msg.hexToBytes())
    }

  val targetsStream: Flow<List<Target>> =
    db.targetQueries
      .selectAll()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { list ->
//        log("vm.targetsStream", "$list")
        list.map { Target.from(it) }
      }

  fun saveTarget(target: Target) =
    viewModelScope.launch {
//      log("vm.saveTarget", "$target")
      db.targetQueries.upsert(
        id = target.id.toString(),
        ein = target.ein,
        note = target.note ?: "",
        active = if (target.active) 1 else 0,
        source = target.source.name,
      )
    }

  fun deleteTarget(target: Target) = db.targetQueries.delete(setOf(target.id.toString()))

  fun deactivateTargets() = db.targetQueries.deactivateAll()

  fun newMission() =
    viewModelScope.launch {
      val mission = Mission(id())
      db.missionQueries.insert(mission.saveable())
      prefsRepo.updateLastMissionId(mission.id)
      missionStream.emit(mission)
    }

  fun deleteMission(id: Uuid) = db.missionQueries.delete(id.toString())

  fun missionMetrics(id: Uuid) =
    db.metricQueries
      .selectByMission(id.toString())
      .executeAsList()
      .map(Metric::from)

  init {
    // create or load mission
    viewModelScope.launch(Dispatchers.Default) {
      prefsStream.firstOrNull { !it.dummy }?.let {
        val dataPrefs = it.data
        if (dataPrefs.autoMission) {
          newMission()
        } else {
          val mission =
            db.missionQueries
              .selectOne(dataPrefs.lastMissionId.toString())
              .executeAsOneOrNull()
              ?.let(Mission::from) ?: Mission(dummyUuid)

          missionStream.emit(mission)
        }
      }
    }

    // module timeout checker
    viewModelScope.launch(Dispatchers.Default) {
      tickerFlow().collect {
        if (Clock.System.now() - _moduleStream.value.lastSeen > 7.seconds) {
          _moduleStream.emit(_moduleStream.value.deactivate())
          moduleSettingStates[ModuleSettingKey.BetaCellCfg]?.let {
            moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.Obsoleted
          }
        }
      }
    }

    viewModelScope.launch {
      activeDetectionsStream
        .scan(listOf<Target>()) { prev, curr ->
          newDetectionStream.emit(
            curr.none { new ->
              prev.any { old ->
                old.ein == new.ein &&
                  old.lastMetric.id == new.lastMetric.id
              }
            },
          )
          curr
        }.collect {}
    }

    viewModelScope.launch {
      handlePolling(
        pollingStateStream = pollingStateStream,
        updatePollingState = ::updatePollingState,
        prefsStream = prefsStream,
        moduleStream = moduleStream,
        updateModule = ::updateModule,
        enqueue = ::enqueueOutStream,
        postEvent = em::post,
      )
    }

    viewModelScope.launch {
      handleUpload(prefsStream = prefsStream, db = db, postEvent = em::post)
    }

    // mocks
    viewModelScope.launch(Dispatchers.Default) {
      prefsStream
        .mapLatest { it.internal.mockModuleType }
        .collect {
          if (it == ModuleType.Unspecified) {
            mockJobs.values.forEach(Job::cancel)
            mockJobs.clear()
            _moduleStream.emit(Module.ModuleDummy)
          } else {
            when (it) {
              ModuleType.ALPHA -> {
                log("AppViewModel.init", "job alpha: ${mockJobs[MockType.MODULE_ALPHA]}")
                if (mockJobs[MockType.MODULE_ALPHA] == null) {
                  mockJobs[MockType.MODULE_ALPHA] =
                    launch {
                      log("AppViewModel.init", "switched to alpha")
                      mockModuleFlow(it)
                        .collect { module -> _moduleStream.emit(module) }
                    }
                }
                if (mockJobs[MockType.MODULE_BETA] != null) {
                  mockJobs[MockType.MODULE_BETA]!!.cancel()
                  mockJobs.remove(MockType.MODULE_BETA)
                }
              }

              ModuleType.BETA -> {
                log("AppViewModel.init", "job beta: ${mockJobs[MockType.MODULE_BETA]}")
                if (mockJobs[MockType.MODULE_BETA] == null) {
                  mockJobs[MockType.MODULE_BETA] =
                    launch {
                      log("AppViewModel.init", "switched to beta")
                      mockModuleFlow(it)
                        .collect { module -> _moduleStream.emit(module) }
                    }
                }
                if (mockJobs[MockType.MODULE_ALPHA] != null) {
                  mockJobs[MockType.MODULE_ALPHA]!!.cancel()
                  mockJobs.remove(MockType.MODULE_ALPHA)
                }
              }

              else -> {
              }
            }

            if (mockJobs[MockType.VEHICLE] == null) {
              mockJobs[MockType.VEHICLE] =
                launch {
                  mockLocationFlow()
                    .collect { loc ->
                      _locationStream.emit(loc)
                    }
                }
            }

            if (mockJobs[MockType.UE_DETECTION] == null) {
              mockJobs[MockType.UE_DETECTION] =
                launch {
                  runMockUeDetectionFlow(db, locationStream, missionStream)
                }
            }

            if (mockJobs[MockType.UE_CAPTURE] == null) {
              mockJobs[MockType.UE_CAPTURE] =
                launch {
                  runMockUeCaptureFlow(db, locationStream, missionStream)
                }
            }

            if (mockJobs[MockType.DEVICE] == null) {
              mockJobs[MockType.DEVICE] =
                launch {
                  mockDeviceFlow()
                    .collect { _deviceStream.emit(it) }
                }
            }
          }
        }
    }
  }

  fun deliverTargets(targets: List<Target> = listOf()) =
    viewModelScope.launch {
      val module = _moduleStream.value
      if (module.active) {
        when (module) {
          is Module.ModuleBeta -> {
            updateBetaTargets(targets, ::enqueueOutStream)
          }

          is Module.ModuleAlpha -> {
            updateAlphaTargets(targets, module.funcPara, ::enqueueOutStream)
          }

          else -> {
          }
        }

        if (targets.isEmpty()) {
          em.post(Type.Info, Res.string.event_cleared_targets)
        } else {
          em.post(Type.Info, Res.string.event_pushed_targets)
        }
      }
    }
}
