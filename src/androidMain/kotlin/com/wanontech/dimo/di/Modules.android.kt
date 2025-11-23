package com.wanontech.dimo.di

import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.UserPreferencesRepository
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.board.ExtraServiceState
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.board.gamma.GammaMessageProcessor
import com.wanontech.dimo.createDataStore
import com.wanontech.dimo.data.DriverFactory
import com.wanontech.dimo.data.createDatabase
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.recombine2
import com.wanontech.dimo.ui.map.GridMode
import com.wanontech.dimo.update.DefaultUpdateRepository
import com.wanontech.dimo.update.UpdateRepository
import com.wanontech.dimo.vehicle.DjiCallback
import com.wanontech.dimo.vehicle.DjiDataListener
import com.wanontech.dimo.vehicle.MessageHandler
import com.wanontech.helper.dummyEin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual fun appModules() =
  listOf(
    databaseModule,
    globals,
  ) + payloadModule

val globals =
  module {
    single(named("supScope")) { CoroutineScope(Dispatchers.IO + SupervisorJob()) }

    single(named("in")) { MutableSharedFlow<PackedMessage>() }
    single(named("combinedIn")) {
      get<MutableSharedFlow<PackedMessage>>(named("in"))
        .distinctUntilChanged { old, new -> old.raw.contentEquals(new.raw) }
        .recombine2()
        .shareIn(
          get<CoroutineScope>(named("supScope")),
          started = SharingStarted.Eagerly,
          replay = 0,
        )
    }
    // out
    single<MutableSharedFlow<MessageContent>>(named("out")) { MutableSharedFlow() }
    // rawOut
    single<MutableSharedFlow<ByteArray>>(named("rawOut")) { MutableSharedFlow() }
    // device
    single(named("device")) { MutableStateFlow(Device.None) }
    // board
    single(named("board")) { MutableStateFlow(Board.BoardDummy) }
    // boardConfig
    single(named("boardConfig")) { MutableStateFlow(BoardConfig.default) }
    // location
    single(named("location")) { MutableStateFlow(Location.None) }
    // mission
    single(named("mission")) { MutableStateFlow(Mission.None) }
    // moduleSettingStates
    single { mutableMapOf<ModuleSettingKey, ModuleSettingState>() }

    // for data viz
    single(named("metric")) { MutableStateFlow(Metric.None) }

    single(named("gridMode")) { MutableStateFlow(GridMode.Unspecified) }
    single(named("focusedEin")) { MutableStateFlow(dummyEin) }

    single { UserPreferencesRepository(createDataStore(androidContext())) }
    single(named("prefs")) {
      get<UserPreferencesRepository>().prefsStream.stateIn(
        scope = get<CoroutineScope>(named("supScope")),
        started = SharingStarted.Eagerly,
        initialValue = UserPreferences.None,
      )
    }

    singleOf(::EventManager)
    single<UpdateRepository> { DefaultUpdateRepository() }
    single { AppViewModel() }

    single(named("subjects")) {
      get<AppViewModel>().subjectsStream.stateIn(
        scope = get<CoroutineScope>(named("supScope")),
        started = SharingStarted.Eagerly,
        initialValue = listOf(),
      )
    }

    single(named("activeEins")) {
      get<AppViewModel>()
        .subjectsStream
        .map { subject ->
          subject.filter { it.active }.map { it.ein }
        }.distinctUntilChanged()
        .stateIn(
          scope = get<CoroutineScope>(named("supScope")),
          started = SharingStarted.Eagerly,
          initialValue = listOf(),
        )
    }

    single(named("gammaProcessor")) {
      GammaMessageProcessor()
    }

    single { MessageHandler() }

    single(named("extraStateStream")) { MutableStateFlow(ExtraServiceState(relay = false)) }
  }

val payloadModule =
  module {
    single { DjiDataListener }
    single { DjiCallback() }
  }

val databaseModule =
  module {
    single { createDatabase(DriverFactory(androidContext())) }
  }
