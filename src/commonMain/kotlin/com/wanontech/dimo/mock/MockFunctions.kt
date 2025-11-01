package com.wanontech.dimo.mock

import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.Event
import com.wanontech.dimo.board.BoardAdaptor
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.vehicle.clearPayloadListeners
import com.wanontech.dimo.vehicle.reListenOn
import com.wanontech.helper.ObjectHolder
import io.github.aakira.napier.Napier
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

suspend fun mock(viewModel: AppViewModel) =
  coroutineScope {
    val simulatorHolder = ObjectHolder<Simulator>()
    launch {
      viewModel.onMockModeChanged(simulatorHolder)
    }
    launch {
      viewModel.onAdaptorChanged(simulatorHolder)
    }
    launch {
      viewModel.onBoardTypeChanged(simulatorHolder)
    }
  }

suspend fun AppViewModel.onMockModeChanged(simulatorHolder: ObjectHolder<Simulator>) =
  coroutineScope {
    boardConfigStream.map { it.mockMode }.distinctUntilChanged().collect {
      eventManager.post(Event.Level.Debug, "mock mode: $it")
      Napier.v("mock mode: $it")
      var simulator by simulatorHolder
      val cfg = boardConfigStream.value
      when (it) {
        MockMode.Disabled -> {
          simulator?.stop()
          simulator = null

          if (cfg.adaptor is BoardAdaptor.Dji) {
            println("mock.disabled -> listen on dji")
            reListenOn(cfg.adaptor.payloadPosition)
          }
        }

        MockMode.Demonstration -> {
          simulator?.stop()
          simulator = null

          if (cfg.adaptor is BoardAdaptor.Dji) {
            clearPayloadListeners()
          }
        }

        MockMode.Goldfinger -> {
          simulator?.stop()
          simulator = null

          if (cfg.adaptor is BoardAdaptor.Dji) {
            println("mock.goldfinger -> listen on dji")
            reListenOn(cfg.adaptor.payloadPosition)
          }
        }
      }
      simulator = simulatorFor(cfg.mockMode, cfg.mountableType, legacyMock)
    }
  }

suspend fun AppViewModel.onAdaptorChanged(simulatorHolder: ObjectHolder<Simulator>) =
  coroutineScope {
    boardConfigStream.map { it.adaptor }.distinctUntilChanged().collect {
      eventManager.post(Event.Level.Debug, "adaptor mode: $it")
      Napier.v("adaptor: $it")
      var simulator by simulatorHolder
      when (it) {
        BoardAdaptor.Mock -> {
          val cfg = boardConfigStream.value
          simulator?.stop()
          simulator = null

          simulator = simulatorFor(cfg.mockMode, cfg.mountableType, legacyMock)
        }

        is BoardAdaptor.Dji -> {
          val cfg = boardConfigStream.value
          if (cfg.mockMode != MockMode.Demonstration) {
            println("!mock.demo -> listen on dji")
            reListenOn(it.payloadPosition)
          }
        }

        else -> {
        }
      }
    }
  }

suspend fun AppViewModel.onBoardTypeChanged(simulatorHolder: ObjectHolder<Simulator>) =
  coroutineScope {
    boardConfigStream.map { it.mountableType }.distinctUntilChanged().collect {
      var simulator by simulatorHolder
      if (boardConfigStream.value.mockMode != MockMode.Disabled) {
        Napier.v("board type: $it")
        eventManager.post(Event.Level.Debug, "mock board type: $it")

        val cfg = boardConfigStream.value
        simulator?.stop()
        simulator = simulatorFor(cfg.mockMode, cfg.mountableType, legacyMock)
      }
    }
  }

fun simulatorFor(
  mockMode: MockMode,
  mockType: MountableType,
  fallback: LegacyMock,
): Simulator =
  when (mockMode) {
    MockMode.Disabled -> {
      NilSimulator
    }

    MockMode.Demonstration -> {
      when (mockType) {
        MountableType.Fdd ->
          AlphaDemonstrator(
            MountableType.Fdd,
            legacyMock = fallback,
          )

        MountableType.Tdd ->
          AlphaDemonstrator(
            MountableType.Tdd,
            legacyMock = fallback,
          )

        MountableType.Beta -> BetaDemonstrator(legacyMock = fallback)
        MountableType.Gamma -> GammaDemonstrator(legacyMock = fallback)
        MountableType.Alpha -> NilSimulator
        else -> NilSimulator
      }.apply { start() }
    }

    MockMode.Goldfinger -> {
      when (mockType) {
        MountableType.Fdd -> AlphaGoldfinger(MountableType.Fdd)
        MountableType.Tdd -> AlphaGoldfinger(MountableType.Tdd)
        MountableType.Beta -> BetaGoldfinger
        MountableType.Gamma -> NilSimulator
        MountableType.Alpha -> NilSimulator
        else -> NilSimulator
      }.apply { start() }
    }
  }
