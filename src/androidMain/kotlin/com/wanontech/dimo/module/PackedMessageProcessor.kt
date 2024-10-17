package com.wanontech.dimo.module

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.Obstruction
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.ModuleSettingKey
import com.wanontech.dimo.board.ModuleSettingState
import com.wanontech.dimo.board.alpha.AlphaMessageProcessor
import com.wanontech.dimo.board.beta.BetaMessageProcessor
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.device.DeviceHeartBeat
import com.wanontech.dimo.device.DeviceHeartBeatResponse
import com.wanontech.dimo.device.DeviceInMessageType
import com.wanontech.dimo.device.DeviceLicenseStateRequest
import com.wanontech.dimo.device.DeviceLicenseStateResponse
import com.wanontech.dimo.device.DeviceLicenseUpdateResult
import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_lic_update_failed
import com.wanontech.dimo.resources.event_lic_update_successfully
import com.wanontech.helper.dummySsi
import com.wanontech.helper.id
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

/**
 * after received in dji callback, messages all processed here.
 */
class PackedMessageProcessor(
  private val db: Database,
  private val em: EventManager,
  moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  prefs: StateFlow<UserPreferences>,
  private val inStream: SharedFlow<PackedMessage>,
  private val outStream: MutableSharedFlow<MessageContent>,
  boardStream: MutableStateFlow<Board>,
  private val deviceStream: MutableStateFlow<Device>,
  private val missionStream: StateFlow<Mission>,
  private val locationStream: MutableStateFlow<Location>,
  subjectsStream: StateFlow<List<Subject>>,
  pollingStateStream: StateFlow<PollingState>,
  updatePollingState: (PollingState.PollingStatus) -> Unit,
  omStream: StateFlow<Obstruction> = MutableStateFlow(Obstruction.None),
) {
  private val betaProcessor =
    BetaMessageProcessor(
      db = db,
      em = em,
      prefs = prefs,
      moduleSettingStates = moduleSettingStates,
      outStream = outStream,
      deviceStream = deviceStream,
      boardStream = boardStream,
      missionStream = missionStream,
      subjectsStream = subjectsStream,
      pollingStateStream = pollingStateStream,
      updatePollingState = updatePollingState,
      omStream = omStream,
    )

  private val alphaProcessor =
    AlphaMessageProcessor(
      db = db,
      em = em,
      prefs = prefs,
      moduleSettingStates = moduleSettingStates,
      outStream = outStream,
      deviceStream = deviceStream,
      boardStream = boardStream,
      missionStream = missionStream,
      subjectsStream = subjectsStream,
      omStream = omStream,
    )

  suspend fun start(): Unit =
    coroutineScope {
      log("PackedMessageProcessor.start", "Initializing packed message processor")
      inStream.collect { pm ->
        log(
          "packmp, in",
          "pm: ${pm.pack.srcMountableType}, " +
            "device: ${pm.content is MessageDevice.MessageDeviceIn}, " +
            "alpha: ${pm.content is MessageAlpha}, " +
            "beta: ${pm.content is MessageEnb}, ",
        )
        when (pm.content) {
          is MessageDevice.MessageDeviceIn -> processDeviceMessage(pm)
          is MessageEnb -> betaProcessor.processBetaMessage(pm.content as MessageEnb, pm.pack)
          is MessageAlpha -> alphaProcessor.processMessage(pm.content as MessageAlpha, pm.pack)
          else -> {
            log("PackedMessageProcessor.start", "Unknown packed message: ${pm.encode().fmtHex()}")
          }
        }
      }
    }

  private suspend fun processDeviceMessage(pm: PackedMessage) {
    val pack = pm.pack
    val msg = pm.content as MessageDevice.MessageDeviceIn
//    log("PackedMessageProcessor.processDeviceMessage", "device message: $msg")
    when (msg.type) {
      DeviceInMessageType.DEVICE_HEARTBEAT -> {
        val hb = pm.content as DeviceHeartBeat
        deviceStream.emit(
          deviceStream.value.copy(
            id = pm.pack.deviceId,
            lastSeen = Instant.fromEpochSeconds(pm.pack.epoch),
            licenseState = hb.licenseState,
            state = Device.DeviceState.Active,
          ),
        )
        db.metricQueries.insert(
          Metric(
            id = id(),
            missionId = missionStream.value.id,
//            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            t = Clock.System.now(),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            olc =
              OpenLocationCode.encode(
                pack.latitude.toDouble(),
                pack.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ssi = dummySsi,
            deviceId = deviceStream.value.id,
          ).saveable(),
        )
        locationStream.value =
          Location(
            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
          )

        outStream.emit(DeviceHeartBeatResponse())
      }

      DeviceInMessageType.DEVICE_LIC_UPDATE_RESULT -> {
        val result = (pm.content as DeviceLicenseUpdateResult).success
        log("PackMessageProcessor.device_lic_update_result", "$msg")
        if (result) {
          em.post(message = Res.string.event_lic_update_successfully)
          outStream.emit(DeviceLicenseStateRequest())
        } else {
          em.post(message = Res.string.event_lic_update_failed)
        }
      }

      DeviceInMessageType.DEVICE_LIC_STATE_RESPONSE -> {
        msg as DeviceLicenseStateResponse
        log("PackMessageProcessor.device_lic_state_response", "$msg")
        deviceStream.emit(
          deviceStream.value.copy(
            licenseState = msg.licenseState,
            expiredAt = msg.expireDate,
          ),
        )
      }

      else -> {
        log("unrecognized device message: ${pm.encode().fmtHex()}")
      }
    }
  }
}
