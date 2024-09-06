package com.wanontech.dimo.mock

import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.ModuleConfig
import com.wanontech.dimo.module.ModuleProvider
import com.wanontech.dimo.module.type
import com.wanontech.helper.MockType
import com.wanontech.helper.mockDeviceFlow
import com.wanontech.helper.mockJobs
import com.wanontech.helper.mockLocationFlow
import com.wanontech.helper.mockModuleFlow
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
  val _moduleConfigStream: StateFlow<ModuleConfig>,
  val _moduleStream: MutableStateFlow<Module>,
  val db: Database,
  val _locationStream: MutableStateFlow<Location>,
  val _deviceStream: MutableStateFlow<Device>,
  val missionStream: StateFlow<Mission>,
) {
  val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

  fun stop() {
    mockJobs.values.forEach(Job::cancel)
    mockJobs.clear()
    _moduleStream.value = Module.ModuleDummy
  }

  fun start(tag: String) {
    val cfg = _moduleConfigStream.value
    when (val type = cfg.type) {
      ModuleProvider.Tdd, ModuleProvider.Fdd -> {
        Napier.v("job alpha: ${mockJobs[MockType.MODULE_ALPHA]?.key}")
        if (mockJobs[MockType.MODULE_ALPHA] == null) {
          mockJobs[MockType.MODULE_ALPHA] =
            scope.launch {
              Napier.v("switched to mock job alpha")
              mockModuleFlow(type.type)
                .collect { module -> _moduleStream.emit(module) }
            }
        }
        if (mockJobs[MockType.MODULE_BETA] != null) {
          mockJobs[MockType.MODULE_BETA]!!.cancel()
          mockJobs.remove(MockType.MODULE_BETA)
        }
      }

      ModuleProvider.Beta -> {
        Napier.v("mock job beta: ${mockJobs[MockType.MODULE_BETA]?.key}")
        if (mockJobs[MockType.MODULE_BETA] == null) {
          mockJobs[MockType.MODULE_BETA] =
            scope.launch {
              Napier.v("switched to mock job beta")
              mockModuleFlow(type.type)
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
        scope.launch {
          mockLocationFlow()
            .collect { loc ->
              _locationStream.emit(loc)
            }
        }
    }

    if (mockJobs[MockType.UE_DETECTION] == null) {
      mockJobs[MockType.UE_DETECTION] =
        scope.launch {
          runMockUeDetectionFlow(db, _locationStream, missionStream)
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
