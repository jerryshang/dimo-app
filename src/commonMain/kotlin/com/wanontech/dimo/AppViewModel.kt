package com.wanontech.dimo

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.from
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.ui.ModalState
import com.wanontech.helper.tickerFlow
import dev.icerock.moko.resources.StringResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.time.Duration.Companion.seconds

class AppViewModel(
  private val db: Database,
  private val em: EventManager,
  private val _outStream: MutableSharedFlow<MessageContent>,
  private val _deviceStream: MutableStateFlow<Device>,
  private val _moduleStream: MutableStateFlow<Module>,
  private val _einStream: MutableStateFlow<Ein>,
  private val _modalStateStream: MutableStateFlow<ModalState> = MutableStateFlow(ModalState.None),
  val prefsRepo: UserPreferencesRepository,
) : ViewModel() {
  val prefsStream: StateFlow<UserPreferences> =
    prefsRepo.prefsStream.stateIn(
      scope = viewModelScope,
      started = SharingStarted.Eagerly,
      initialValue = UserPreferences.NotReady,
    )

  fun updateMockPrefs(mock: UserPreferences.Mock) = prefsRepo.updateMockPrefs(mock)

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

  val einStream: StateFlow<Ein> get() = _einStream

  fun updateEin(
    ein: String,
    measure: Int = -1,
  ) = viewModelScope.launch {
    _einStream.emit(Ein(ein, measure))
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

  fun clearMetric(): Unit = db.metricQueries.deleteAll()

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
  }
}
