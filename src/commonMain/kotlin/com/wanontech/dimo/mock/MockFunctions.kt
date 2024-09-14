package com.wanontech.dimo.mock

import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.module.BoardAdaptor
import com.wanontech.dimo.module.BoardType
import com.wanontech.dimo.module.MockMode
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
      Napier.v("mock mode: $it")
      var simulator by simulatorHolder
      val cfg = boardConfigStream.value
      when (it) {
        MockMode.Disabled -> {
          simulator?.stop()
          simulator = null

          if (cfg.adaptor is BoardAdaptor.Dji) {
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
            reListenOn(cfg.adaptor.payloadPosition)
          }
        }
      }
      simulator = simulatorFor(cfg.mockMode, cfg.boardType, legacyMock)
    }
  }

suspend fun AppViewModel.onAdaptorChanged(simulatorHolder: ObjectHolder<Simulator>) =
  coroutineScope {
    boardConfigStream.map { it.adaptor }.distinctUntilChanged().collect {
      Napier.v("adaptor: $it")
      var simulator by simulatorHolder
      when (it) {
        BoardAdaptor.Mock -> {
          val cfg = boardConfigStream.value
          simulator?.stop()
          simulator = null

          simulator = simulatorFor(cfg.mockMode, cfg.boardType, legacyMock)
        }

        is BoardAdaptor.Dji -> {
          val cfg = boardConfigStream.value
          if (cfg.mockMode != MockMode.Demonstration) {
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
    boardConfigStream.map { it.boardType }.distinctUntilChanged().collect {
      Napier.v("board type: $it")
      var simulator by simulatorHolder
      if (boardConfigStream.value.mockMode != MockMode.Disabled) {
        val cfg = boardConfigStream.value
        simulator?.stop()
        simulator = simulatorFor(cfg.mockMode, cfg.boardType, legacyMock)
      }
    }
  }

fun simulatorFor(
  mockMode: MockMode,
  mockType: BoardType,
  fallback: LegacyMock,
): Simulator =
  when (mockMode) {
    MockMode.Disabled -> {
      NilSimulator
    }

    MockMode.Demonstration -> {
      when (mockType) {
        BoardType.Fdd ->
          AlphaDemonstrator(
            BoardType.Fdd,
            legacyMock = fallback,
          )

        BoardType.Tdd ->
          AlphaDemonstrator(
            BoardType.Tdd,
            legacyMock = fallback,
          )

        BoardType.Beta -> BetaDemonstrator(legacyMock = fallback)
        BoardType.Alpha -> NilSimulator
        BoardType.Unspecified -> NilSimulator
      }.apply { start() }
    }

    MockMode.Goldfinger -> {
      when (mockType) {
        BoardType.Fdd -> AlphaGoldfinger(BoardType.Fdd)
        BoardType.Tdd -> AlphaGoldfinger(BoardType.Tdd)
        BoardType.Beta -> BetaGoldfinger
        BoardType.Alpha -> NilSimulator
        BoardType.Unspecified -> NilSimulator
      }.apply { start() }
    }
  }
