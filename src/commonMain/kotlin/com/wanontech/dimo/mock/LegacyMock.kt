package com.wanontech.dimo.mock

import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.BoardConfig
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.MountableType
import com.wanontech.helper.MockType
import com.wanontech.helper.mockBoardFlow
import com.wanontech.helper.mockDeviceFlow
import com.wanontech.helper.mockJobs
import com.wanontech.helper.mockLocationFlow
import com.wanontech.helper.runMockUeCaptureFlow
import com.wanontech.helper.runMockUeDetectionFlow
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LegacyMock(
  val prefsStream: StateFlow<UserPreferences>,
  val _boardConfigStream: StateFlow<BoardConfig>,
  val _boardStream: MutableStateFlow<Board>,
  val db: Database,
  val _locationStream: MutableStateFlow<Location>,
  val _deviceStream: MutableStateFlow<Device>,
  val missionStream: StateFlow<Mission>,
  val metricStream: MutableStateFlow<Metric>,
) {
  val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

  fun stop() {
    mockJobs.values.forEach(Job::cancel)
    mockJobs.clear()
    _boardStream.value = Board.BoardDummy
  }

  fun start(tag: String) {
    val cfg = _boardConfigStream.value
    when (val type = cfg.mountableType) {
      MountableType.Tdd, MountableType.Fdd -> {
        if (mockJobs[MockType.MODULE_ALPHA] == null) {
          mockJobs[MockType.MODULE_ALPHA] =
            scope.launch {
              Napier.v("switched to mock job alpha")
              mockBoardFlow(type)
                .collect { module -> _boardStream.emit(module) }
            }
        }
        if (mockJobs[MockType.MODULE_BETA] != null) {
          mockJobs[MockType.MODULE_BETA]!!.cancel()
          mockJobs.remove(MockType.MODULE_BETA)
        }
      }

      MountableType.Beta -> {
        Napier.v("mock job beta: ${mockJobs[MockType.MODULE_BETA]?.key}")
        if (mockJobs[MockType.MODULE_BETA] == null) {
          mockJobs[MockType.MODULE_BETA] =
            scope.launch {
              Napier.v("switched to mock job beta")
              mockBoardFlow(type)
                .collect { module -> _boardStream.emit(module) }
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
        scope.launch {
          mockLocationFlow(prefsStream.value.map.lastLocation)
            .collect { loc ->
              _locationStream.emit(loc)
            }
        }
    }

    if (mockJobs[MockType.UE_DETECTION] == null) {
      mockJobs[MockType.UE_DETECTION] =
        scope.launch {
          runMockUeDetectionFlow(db, _locationStream, missionStream, metricStream)
        }
    }

    if (mockJobs[MockType.UE_CAPTURE] == null) {
      mockJobs[MockType.UE_CAPTURE] =
        scope.launch {
          runMockUeCaptureFlow(db, _locationStream, missionStream)
        }
    }

    if (mockJobs[MockType.DEVICE] == null) {
      mockJobs[MockType.DEVICE] =
        scope.launch {
          mockDeviceFlow()
            .collect {
//              Napier.v("mock device for $tag")
              _deviceStream.emit(it)
            }
        }
    }
  }
}
