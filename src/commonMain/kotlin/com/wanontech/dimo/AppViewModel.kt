package com.wanontech.dimo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOne
import com.wanontech.dimo.Event.Level
import com.wanontech.dimo.board.BoardAdaptor
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.board.PollingState
import com.wanontech.dimo.board.alpha.updateAlphaSubjects
import com.wanontech.dimo.board.beta.handlePolling
import com.wanontech.dimo.board.beta.next
import com.wanontech.dimo.board.beta.updateBetaSubjects
import com.wanontech.dimo.cloud.handleUpload
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.createMission
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.BoardGamma
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MetricSummary
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.geo.TileStateManager
import com.wanontech.dimo.mock.LegacyMock
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_cleared_subjects
import com.wanontech.dimo.resources.event_pushed_subjects
import com.wanontech.dimo.resources.event_updater_none
import com.wanontech.dimo.ui.CloudState
import com.wanontech.dimo.ui.UiState
import com.wanontech.dimo.ui.map.GridMode
import com.wanontech.dimo.update.ReleaseProgress
import com.wanontech.dimo.update.ReleaseState
import com.wanontech.dimo.update.UpdateInfo
import com.wanontech.dimo.update.UpdateRepository
import com.wanontech.helper.dummyEin
import com.wanontech.helper.log
import com.wanontech.helper.tickerFlow
import hexToBytes
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds
import kotlin.time.ExperimentalTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

@OptIn(ExperimentalCoroutinesApi::class, ExperimentalTime::class)
class AppViewModel :
  ViewModel(),
  KoinComponent {
  val db: Database by inject()
  private val outStream: MutableSharedFlow<MessageContent> by inject(named("out"))
  private val rawOutStream: MutableSharedFlow<ByteArray> by inject(named("board"))
  private val _deviceStream: MutableStateFlow<Device> by inject(named("device"))
  private val _boardStream: MutableStateFlow<Board> by inject(named("board"))
  val boardConfigStream: MutableStateFlow<BoardConfig> by inject(named("boardConfig"))
  val prefsStream: StateFlow<UserPreferences> by inject(named("prefs"))
  private val prefsRepo by inject<UserPreferencesRepository>()
  private val _locationStream: MutableStateFlow<Location> by inject(named("location"))
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState> by inject()
  val missionStream: MutableStateFlow<Mission> by inject(named("mission"))
  private val metricStream: MutableStateFlow<Metric> by inject(named("metric"))

  val gridModeStream: MutableStateFlow<GridMode> by inject(named("gridMode"))

  fun updateGridMode(mode: GridMode) =
    viewModelScope.launch {
      gridModeStream.value = mode
    }

  private val _focusedEinStream = MutableStateFlow(dummyEin)
  val focusedEinStream: StateFlow<String> get() = _focusedEinStream

  fun updateFocusedEin(ein: String) =
    viewModelScope.launch {
      _focusedEinStream.emit(ein)
    }

  val tileStateManager =
    TileStateManager(
      metricFlow =
        focusedEinStream.flatMapLatest { ein ->
          metricStream.filter { it.ein == ein && it.ssi > 0 }
        },
      missionFlow = missionStream,
      sizeMeters = defaults.tileSizeMeters,
      scope = viewModelScope,
    )

  val eventManager by inject<EventManager>()
  private val updateRepository by inject<UpdateRepository>()

  private val _uiStateStream = MutableStateFlow(UiState.Default)
  val uiStateStream: StateFlow<UiState> get() = _uiStateStream

  fun updateUiState(mode: UiState.Mode) =
    viewModelScope.launch {
      _uiStateStream.emit(uiStateStream.value.update(mode))
    }

  private val _cloudStateStream = MutableStateFlow(CloudState.Default)
  val cloudStateStream: StateFlow<CloudState> get() = _cloudStateStream

  fun updateCloudState(state: CloudState) =
    viewModelScope.launch {
      _cloudStateStream.emit(state)
    }

  init {
    viewModelScope.launch {
      prefsStream
        .map { it.cloudData.enabled }
        .collect {
          updateCloudState(CloudState.Default.copy(enabled = it))
        }
    }
  }

  private val _releaseStateStream = MutableStateFlow(ReleaseState.Dummy)
  val releaseStateStream: StateFlow<ReleaseState> = _releaseStateStream

  fun updateReleaseState(file: UpdateInfo?) =
    viewModelScope.launch {
      _releaseStateStream.emit(
        _releaseStateStream.value.copy(
          selected = file,
          progress = ReleaseProgress.Idle,
        ),
      )
    }

  fun updateReleaseState(progress: ReleaseProgress) =
    viewModelScope.launch {
      _releaseStateStream.emit(_releaseStateStream.value.copy(progress = progress))
    }

  fun updateReleaseState(release: ReleaseState) =
    viewModelScope.launch {
      _releaseStateStream.emit(release)
    }

  init {
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      refreshAvailableUpdates(userRequested = false)
    }
  }

  fun checkForUpdates() {
    viewModelScope.launch(Dispatchers.IO) {
      refreshAvailableUpdates(userRequested = true)
    }
  }

  private suspend fun refreshAvailableUpdates(userRequested: Boolean) {
    if (!defaults.updater.featEnabled) {
      Napier.v("updater disabled, skip userRequested=$userRequested")
      return
    }
    try {
      val releases =
        updateRepository
          .listUpdates()
          .sortedByDescending { it.versionCode }

      if (releases.isEmpty()) {
        Napier.v("updater: no releases available")
        eventManager.post(Level.Info, Res.string.event_updater_none)
        updateReleaseState(ReleaseState.Dummy)
        return
      }

      val currentCode = currentVersionCode()
      val newerReleases = releases.filter { it.versionCode > currentCode }

      Napier.v("current build code: $currentCode, candidates=${releases.map { it.versionName }}")

      if (newerReleases.isEmpty()) {
        Napier.v("updater: running the newest build")
        updateReleaseState(ReleaseState.Dummy)
        if (userRequested) {
          eventManager.post(Level.Info, Res.string.event_updater_none)
        }
        return
      }

      updateReleaseState(
        ReleaseState(
          available = newerReleases,
          selected = newerReleases.firstOrNull(),
          progress = ReleaseProgress.Idle,
        ),
      )
    } catch (e: Exception) {
      eventManager.log(
        level = Level.Error,
        message = "updater error, ${e.message ?: e::class.simpleName}",
      )
      if (userRequested) {
        eventManager.post(
          level = Level.Error,
          message = "Failed to check OTA updates: ${e.message ?: e::class.simpleName}",
        )
      }
      Napier.e("updater error", e)
    }
  }

  val deviceStream: StateFlow<Device> get() = _deviceStream

  init {
    // Device state checker - checks if device should be marked as inactive
    viewModelScope.launch(Dispatchers.Default) {
      tickerFlow().collect {
        val device = _deviceStream.value
        if (device.lastSeen < Clock.System.now() - 3.seconds &&
          device.state == Device.DeviceState.Active
        ) {
          _deviceStream.value = device.copy(state = Device.DeviceState.Inactive)
        }
      }
    }

    viewModelScope.launch {
      _deviceStream
        .map { it.state }
        .distinctUntilChanged()
        .collect {
          if (it == Device.DeviceState.Active) {
            eventManager.post(Level.Info, "Device is now active.", mode = Event.Mode.Both)
          } else {
            eventManager.post(Level.Info, "Device is now inactive.", mode = Event.Mode.Both)
          }
        }
    }
    viewModelScope.launch {
      _deviceStream
        .map { it.lastSeen }
        .distinctUntilChanged()
        .collect {
//          eventManager.log("Device last seen at: ${it.ts}.")
        }
    }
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

  val boardStream: StateFlow<Board> get() = _boardStream

  val legacyMock =
    LegacyMock(
      prefsStream = prefsStream,
      _boardConfigStream = boardConfigStream,
      _boardStream = _boardStream,
      db = db,
      _locationStream = _locationStream,
      _deviceStream = _deviceStream,
      missionStream = missionStream,
      metricStream = metricStream,
    )

  fun updateBoard(board: Board) =
    viewModelScope.launch {
      _boardStream.emit(board)
    }

  val subjectSummariesStream: Flow<List<SubjectSummary>> =
    missionStream.flatMapLatest { mission ->
      db.subjectQueries
        .activeSubjectsOfMission(mission.id.toString()) { id, ein, note, ssi, hits, lastSeen, ext ->
          SubjectSummary(
            subject = Subject(id = Uuid.parse(id), ein = ein, note = note, active = true),
            summaries =
              mapOf(
                mission.id to
                  MetricSummary(
                    total = hits.toInt(),
                    lastT = Instant.fromEpochMilliseconds(lastSeen),
                    lastSsi = ssi?.toFloat() ?: Float.NaN,
                    avgSsi = Float.NaN,
                    lastBoardExt = ext,
                  ),
              ),
          )
        }.asFlow()
        .mapToList(Dispatchers.IO)
    }

  val beingDetectedStream: SharedFlow<Instant> =
    subjectSummariesStream
      .map { subjectSummaries ->
        subjectSummaries.associate {
          it.subject.ein to (
            it.summaries.values
              .firstOrNull()
              ?.lastT ?: Instant.DISTANT_PAST
          )
        }
      }.distinctUntilChanged()
      .map { Clock.System.now() }
      .stateIn(viewModelScope, SharingStarted.Eagerly, Instant.DISTANT_PAST)

  @Suppress("ktlint:standard:backing-property-naming")
  val einSummariesStream: Flow<List<EinSummary>> =
    missionStream
      .flatMapLatest { mission ->
        Napier.i("last mission: ${mission.id}")
        db.metricQueries
          .summarizeCapturesByMission(mission.id.toString())
          .asFlow()
          .mapToList(Dispatchers.IO)
          .mapLatest { list ->
            list
              .map {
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
//        .scan(listOf()) { p, c ->
//          val result = p.filter { o -> c.any { n -> o.ein == n.ein } }.toMutableList()
//          result.indices.forEach { i ->
//            c.firstOrNull { it.ein == result[i].ein }?.let { result[i] = it }
//          }
//          result += (c - result.toSet())
//          result.toList()
//        }
      }.distinctUntilChanged()

  val einCountsStream: Flow<EinCount> =
    db.metricQueries
      .countCapturesByLastMission()
      .asFlow()
      .mapToOne(Dispatchers.IO)
      .map { EinCount(it.total, it.cnt) }

  private val _eventsStream: MutableStateFlow<List<Event>> = eventManager.eventsStream
  val eventsStream: StateFlow<List<Event>> get() = _eventsStream

  val metricsStream: Flow<List<Metric>> =
    db.metricQueries
      .selectAll()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { it.map { r -> Metric.from(r) } }

  fun enqueueOutStream(msg: MessageContent) =
    viewModelScope.launch {
      outStream.emit(msg)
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

  fun deactivateSubjects() = db.subjectQueries.deactivateAll()

  fun activateSubject(id: Uuid) = db.subjectQueries.activate(id.toString())

  fun deactivateSubject(id: Uuid) = db.subjectQueries.deactivate(id.toString())

  fun newMission() = viewModelScope.launch { createMission(db, missionStream) }

  fun deleteMission(id: Uuid) = db.missionQueries.delete(id.toString())

  // Cache for mission metrics to avoid repeated database queries
  private val missionMetricsCache = mutableMapOf<Uuid, Pair<List<Metric>, Instant>>()
  private val missionMetricsCacheExpiry = 30.seconds // Cache expiry time

  fun missionMetrics(id: Uuid): List<Metric> {
    // Check if we have a valid cached result
    val cachedResult = missionMetricsCache[id]
    if (cachedResult != null) {
      val (metrics, timestamp) = cachedResult
      // Use cache if it's not expired
      if (Clock.System.now() - timestamp < missionMetricsCacheExpiry) {
        return metrics
      }
    }

    // Cache miss or expired, query the database
    val metrics =
      db.metricQueries
        .selectByMission(id.toString())
        .executeAsList()
        .map(Metric::from)

    // Update the cache with the new result and current timestamp
    missionMetricsCache[id] = Pair(metrics, Clock.System.now())

    // Clean up old cache entries to prevent memory leaks
    if (missionMetricsCache.size > 10) { // Limit cache size
      missionMetricsCache.entries
        .sortedBy { it.value.second } // Sort by timestamp (oldest first)
        .take(missionMetricsCache.size - 10) // Take oldest entries to remove
        .forEach { missionMetricsCache.remove(it.key) }
    }

    return metrics
  }

  fun vacuum() =
    viewModelScope.launch(Dispatchers.IO) {
      db.functionalQueries.vacuumDataExceptSubjects()
      createMission(db, missionStream)
    }

  val missionMetricsStream: Flow<List<Metric>> =
    missionStream.flatMapLatest {
      db.metricQueries
        .selectMetricsByMission(false, listOf(it.id.toString()))
        .asFlow()
        .mapToList(Dispatchers.IO)
        .map { rows ->
          rows.map { row -> Metric.from(row) }
        }
    }

  init {
    viewModelScope.launch(Dispatchers.IO) {
      // init mission, only when app first loaded
      prefsStream.firstOrNull { !it.dummy }?.let {
        createMission(db, missionStream)
      }
    }

    // board timeout checker
    viewModelScope.launch(Dispatchers.Default) {
      tickerFlow().collect {
        val inactive =
          if (_boardStream.value is BoardGamma) {
            Clock.System.now() - _boardStream.value.lastSeen > prefsStream.value.gammaPrefs.boardTimeout.seconds
          } else {
            Clock.System.now() - _boardStream.value.lastSeen > 7.seconds
          }

        if (inactive) {
          _boardStream.emit(_boardStream.value.deactivate())
          moduleSettingStates[ModuleSettingKey.BetaCellCfg]?.let {
            moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.Obsoleted
          }
        }
      }
    }

    viewModelScope.launch(Dispatchers.IO) {
      handlePolling(
        pollingStateStream = pollingStateStream,
        updatePollingState = ::updatePollingState,
        prefsStream = prefsStream,
        boardStream = boardStream,
        updateModule = ::updateBoard,
        enqueue = ::enqueueOutStream,
        postEvent = eventManager::post,
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      handleUpload(
        deviceStream = deviceStream,
        prefsStream = prefsStream,
        db = db,
        eventManager = eventManager,
//        postEvent = {
//          level,
//          res,
//          params,
//          detail,
//          ->
//          eventManager.post(
//            level = level,
//            message = res,
//            params = params,
//            detail = detail,
//            mergeable = true,
//          )
//        },
        updatePushState = { updateCloudState(cloudStateStream.value.copy(pushState = it)) },
      )
    }

    viewModelScope.launch {
      prefsStream.mapLatest { it.ui.language }.collect {
      }
    }

    // engineering
    // propagate to board config
    viewModelScope.launch {
      prefsStream
        .map { it.engineering.mockBoardType }
        .distinctUntilChanged()
        .collect {
          val cfg = boardConfigStream.value
          boardConfigStream.emit(cfg.copy(mountableType = it))
        }
    }
    // update payload position
    viewModelScope.launch {
      prefsStream
        .map { it.board.payloadPosition }
        .collect {
          val cfg = boardConfigStream.value
          if (cfg.adaptor is BoardAdaptor.Dji) {
            boardConfigStream.emit(cfg.copy(adaptor = cfg.adaptor.copy(payloadPosition = it)))
          }
        }
    }
    // propagate to disable mock in board config
    viewModelScope.launch {
      prefsStream
        .map { it.engineering.engineeringEnabled }
        .collect {
          if (!it) {
            boardConfigStream.emit(boardConfigStream.value.copy(mockMode = MockMode.Disabled))
          }
        }
    }
  }

  val activeSubjects =
    db.subjectQueries
      .selectAllActive()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { row -> row.map { Subject.from(it) } }
      .distinctUntilChanged()

  init {
    viewModelScope.launch {
      activeSubjects
        .combine(boardStream.distinctUntilChangedBy { it.active }) { subjects, board ->
          if (board.active) {
            var updated = false
            when (board) {
              is Board.BoardBeta -> {
                updateBetaSubjects(subjects, ::enqueueOutStream)
                updated = true
              }

              is Board.BoardAlpha -> {
                updateAlphaSubjects(subjects, board.funcPara, ::enqueueOutStream)
                updated = true
              }

              is BoardGamma -> log("GammaMessageProcessor handles this")

              else -> {
              }
            }
            if (updated) {
              if (subjects.isEmpty()) {
                eventManager.post(Level.Info, Res.string.event_cleared_subjects)
              } else {
                eventManager.post(Level.Info, Res.string.event_pushed_subjects)
              }
            }
          }
        }.collect()
    }
  }
}
