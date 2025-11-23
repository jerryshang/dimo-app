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
import com.wanontech.dimo.ui.map.GridMode
import com.wanontech.dimo.update.DefaultUpdateRepository
import com.wanontech.dimo.update.UpdateRepository
import com.wanontech.helper.dummyEin
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

actual fun appModules(): List<Module> =
  listOf(
    databaseModule,
    globals,
  )

val globals =
  module {
    single(named("supScope")) { CoroutineScope(Dispatchers.IO + SupervisorJob()) }

    // Input message flow with buffer to handle backpressure
    single(named("in")) { 
      MutableSharedFlow<MessageContent>(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
      ) 
    }
    // Output message flow with buffer to handle backpressure
    single<MutableSharedFlow<MessageContent>>(named("out")) { 
      MutableSharedFlow(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
      ) 
    }
    // Raw output byte flow with buffer to handle backpressure
    single<MutableSharedFlow<ByteArray>>(named("rawOut")) { 
      MutableSharedFlow(
        replay = 0,
        extraBufferCapacity = 64,
        onBufferOverflow = kotlinx.coroutines.channels.BufferOverflow.DROP_OLDEST
      ) 
    }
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

    single { UserPreferencesRepository(createDataStore()) }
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

    single(named("extraStateStream")) { MutableStateFlow(ExtraServiceState(relay = false)) }
  }

val databaseModule =
  module {
    single { createDatabase(DriverFactory()) }
  }
