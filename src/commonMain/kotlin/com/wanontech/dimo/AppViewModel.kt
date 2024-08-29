package com.wanontech.dimo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.module.ModuleAdaptor
import com.wanontech.dimo.module.ModuleConfig
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.alpha.updateAlphaSubjects
import com.wanontech.dimo.module.beta.handlePolling
import com.wanontech.dimo.module.beta.next
import com.wanontech.dimo.module.beta.updateBetaSubjects
import com.wanontech.dimo.module.type
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_cleared_subjects
import com.wanontech.dimo.resources.event_pushed_subjects
import com.wanontech.helper.MockType
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString10
import com.wanontech.helper.dummySsi
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import com.wanontech.helper.mockDeviceFlow
import com.wanontech.helper.mockJobs
import com.wanontech.helper.mockLocationFlow
import com.wanontech.helper.mockModuleFlow
import com.wanontech.helper.runMockUeCaptureFlow
import com.wanontech.helper.runMockUeDetectionFlow
import com.wanontech.helper.tickerFlow
import hexToBytes
import io.github.aakira.napier.Napier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.jetbrains.compose.resources.StringResource
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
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
) : ViewModel(),
  KoinComponent {
  private val platform: Platform by inject()
  val platformName = platform.name

  val moduleConfigStream = MutableStateFlow(ModuleConfig.Default)
  val moduleConfigShiftStream =
    moduleConfigStream
      .combine(
        prefsStream
          .map { it.module.payloadPosition }
          .distinctUntilChanged(),
      ) { moduleConfig, payloadPosition ->
        moduleConfig.copy(
          adaptor =
            when (val adaptor = moduleConfig.adaptor) {
              is ModuleAdaptor.Dji -> ModuleAdaptor.Dji(payloadPosition)
              else -> adaptor
            },
        )
      }.scan(
        StateShift(ModuleConfig.Default, ModuleConfig.Default),
      ) { shift, current -> StateShift(shift.current, current) }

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

  fun updatePrefs(prefs: UserPreferences) = viewModelScope.launch { prefsRepo.updatePrefs(prefs) }

  val locationStream: StateFlow<Location> get() = _locationStream

  val terminalLocationStream: StateFlow<Location> get() = _terminalLocationStream

  fun updateTerminalLocation(location: Location) = viewModelScope.launch { _terminalLocationStream.emit(location) }

  val deviceStream: StateFlow<Device> get() = _deviceStream

  val moduleStream: StateFlow<Module> get() = _moduleStream

  fun updateModule(module: Module) =
    viewModelScope.launch {
      _moduleStream.emit(module)
    }

  val activeSummariesStream: Flow<Map<String, List<AreaSummary>>> =
    missionStream.flatMapLatest {
      db.metricQueries
        .summarizeActiveDetectionsByMission(it.id.toString()) { ein: String, olc: String?, ssi: Double? ->
          Pair(
            ein,
            AreaSummary(
              olc = olc ?: dummyOlcString10,
              ein = ein,
              ssi = ssi?.toFloat() ?: dummySsi,
              total = -1,
            ),
          )
        }.asFlow()
        .mapToList(Dispatchers.IO)
        .map { list ->
          list.groupBy({ it.first }) { it.second }
        }
    }

  val activeDetectionsStream: Flow<List<Subject>> =
    missionStream.flatMapLatest { mission ->
      db.subjectQueries
        .lastActiveDetectionsByMission(mission.id.toString())
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { list ->
          list.map { r ->
            Subject(
              id = Uuid.fromString(r.t_id),
              ein = r.t_ein,
              note = r.t_note,
              active = r.t_active != 0L,
              source = Subject.Source.of(r.t_source),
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
                  ssi = r.ssi?.toFloat() ?: dummySsi,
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
    missionStream.flatMapLatest { mission ->
      db.metricQueries
        .summarizeCapturesByMission(mission.id.toString())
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
              avgSsi = it.avg_ssi.toFloat(),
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

  val modalStateStream: StateFlow<ModalState> get() = _modalStateStream

  fun updateModalState(state: ModalState) =
    viewModelScope.launch {
      _modalStateStream.emit(state)
    }

  val metricsStream: Flow<List<Metric>> =
    db.metricQueries
      .selectAll()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { it.map { r -> Metric.from(r) } }

  fun enqueueOutStream(msg: MessageContent) =
    viewModelScope.launch {
      _outStream.emit(msg)
    }

  fun enqueueRawOutStream(msg: String) =
    viewModelScope.launch {
      rawOutStream.emit(msg.hexToBytes())
    }

  val subjectsStream: Flow<List<Subject>> =
    db.subjectQueries
      .selectAll()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { list ->
        list.map { Subject.from(it) }
      }

  fun saveSubject(subject: Subject) =
    viewModelScope.launch {
      db.subjectQueries.upsert(
        id = subject.id.toString(),
        ein = subject.ein,
        note = subject.note ?: "",
        active = if (subject.active) 1 else 0,
        source = subject.source.name,
      )
    }

  fun deleteSubject(subject: Subject) = db.subjectQueries.delete(setOf(subject.id.toString()))

  fun deactivateSubjects() = db.subjectQueries.deactivateAll()

  fun newMission() =
    viewModelScope.launch {
      val mission = Mission(id())
      db.missionQueries.insert(mission.saveable())
      missionStream.emit(mission)
    }

  fun deleteMission(id: Uuid) = db.missionQueries.delete(id.toString())

  fun missionMetrics(id: Uuid) =
    db.metricQueries
      .selectByMission(id.toString())
      .executeAsList()
      .map(Metric::from)

  init {
    viewModelScope.launch(Dispatchers.IO) {
      // init mission, only when app first loaded
      prefsStream.firstOrNull { !it.dummy }?.let {
        val mission = Mission(id())
        db.missionQueries.insert(mission.saveable())
        missionStream.emit(mission)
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

    viewModelScope.launch(Dispatchers.IO) {
      activeDetectionsStream
        .scan(listOf<Subject>()) { prev, curr ->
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

    viewModelScope.launch(Dispatchers.IO) {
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

    viewModelScope.launch(Dispatchers.IO) {
      handleUpload(prefsStream = prefsStream, db = db, postEvent = em::post)
    }

    viewModelScope.launch {
      prefsStream.mapLatest { it.ui.language }.collect {
      }
    }

    // mocks
    viewModelScope.launch(Dispatchers.Default) {
      prefsStream
        .map { it.engineering.engineeringEnabled }
        .distinctUntilChanged()
        .combine(moduleConfigStream) { ee, moduleConfig -> Pair(ee, moduleConfig) }
        .collect {
          if (!it.first || it.second.adaptor != ModuleAdaptor.Mock) {
            mockJobs.values.forEach(Job::cancel)
            mockJobs.clear()
            _moduleStream.emit(Module.ModuleDummy)
          } else {
            when (val type = it.second.mode.type) {
              ModuleType.ALPHA -> {
                Napier.v("job alpha: ${mockJobs[MockType.MODULE_ALPHA]?.key}")
                if (mockJobs[MockType.MODULE_ALPHA] == null) {
                  mockJobs[MockType.MODULE_ALPHA] =
                    launch {
                      Napier.v("switched to mock job alpha")
                      mockModuleFlow(type)
                        .collect { module -> _moduleStream.emit(module) }
                    }
                }
                if (mockJobs[MockType.MODULE_BETA] != null) {
                  mockJobs[MockType.MODULE_BETA]!!.cancel()
                  mockJobs.remove(MockType.MODULE_BETA)
                }
              }

              ModuleType.BETA -> {
                Napier.v("mock job beta: ${mockJobs[MockType.MODULE_BETA]?.key}")
                if (mockJobs[MockType.MODULE_BETA] == null) {
                  mockJobs[MockType.MODULE_BETA] =
                    launch {
                      Napier.v("switched to mock job beta")
                      mockModuleFlow(type)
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

  fun deliverSubjects(subjects: List<Subject> = listOf()) =
    viewModelScope.launch(Dispatchers.Default) {
      val module = _moduleStream.value
      if (module.active) {
        when (module) {
          is Module.ModuleBeta -> {
            updateBetaSubjects(subjects, ::enqueueOutStream)
          }

          is Module.ModuleAlpha -> {
            updateAlphaSubjects(subjects, module.funcPara, ::enqueueOutStream)
          }

          else -> {
          }
        }

        if (subjects.isEmpty()) {
          em.post(Type.Info, Res.string.event_cleared_subjects)
        } else {
          em.post(Type.Info, Res.string.event_pushed_subjects)
        }
      }
    }

  val limitedEnabledStream = MutableStateFlow(defaults.limitedEnabled)
  val omStream =
    flow { nextMode(limitedEnabledStream) }
      .stateIn(viewModelScope, SharingStarted.Eagerly, Obstruction.None)
}
