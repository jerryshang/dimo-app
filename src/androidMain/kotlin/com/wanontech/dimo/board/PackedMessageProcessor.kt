package com.wanontech.dimo.board

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.board.alpha.AlphaMessageProcessor
import com.wanontech.dimo.board.alpha.MessageAlpha
import com.wanontech.dimo.board.beta.BetaMessageProcessor
import com.wanontech.dimo.board.beta.enb.MessageEnb
import com.wanontech.dimo.board.gamma.BoardToTerminalMessage
import com.wanontech.dimo.board.gamma.GammaMessageProcessor
import com.wanontech.dimo.board.gamma.brd.BoardToTerminalMessage
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.device.DeviceHeartBeat
import com.wanontech.dimo.device.DeviceHeartBeatResponse
import com.wanontech.dimo.device.DeviceInMessageType
import com.wanontech.dimo.device.DeviceLicenseStateRequest
import com.wanontech.dimo.device.DeviceLicenseStateResponse
import com.wanontech.dimo.device.DeviceLicenseUpdateResult
import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.event_lic_update_failed
import com.wanontech.dimo.resources.event_lic_update_successfully
import com.wanontech.helper.dummySsi
import com.wanontech.helper.id
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

/**
 * after received in dji callback, messages all processed here.
 */
class PackedMessageProcessor : KoinComponent {
  private val eventManager by inject<EventManager>()

  private val db: Database by inject()
  private val inStream: SharedFlow<PackedMessage> by inject(named("combinedIn"))
  private val outStream: MutableSharedFlow<MessageContent> by inject(named("out"))
  private val deviceStream: MutableStateFlow<Device> by inject(named("device"))
  private val missionStream: MutableStateFlow<Mission> by inject(named("mission"))
  private val locationStream: MutableStateFlow<Location> by inject(named("location"))

  private val alphaProcessor = AlphaMessageProcessor()
  private val betaProcessor = BetaMessageProcessor()
  private val gammaProcessor: GammaMessageProcessor by inject(named("gammaProcessor"))

  suspend fun start(): Unit =
    coroutineScope {
      log("PackedMessageProcessor.start", "Initializing packed message processor")
      inStream.collect { pm ->
        println("PackedMessageProcessor, got message: ${pm.encode().fmtHex()}")
        CoroutineScope(Dispatchers.IO).launch {
          when (pm.content) {
            is MessageDevice.MessageDeviceIn -> processDeviceMessage(pm)
            is MessageEnb -> betaProcessor.processBetaMessage(pm.content as MessageEnb, pm.pack)
            is MessageAlpha -> alphaProcessor.processMessage(pm.content as MessageAlpha, pm.pack)
            is BoardToTerminalMessage -> gammaProcessor.processMessage(pm.content as BoardToTerminalMessage, pack = pm.pack)
            else -> {
              log("PackedMessageProcessor.start", "Unknown packed message: ${pm.encode().fmtHex()}")
            }
          }
        }
      }
    }

  private suspend fun processDeviceMessage(pm: PackedMessage) {
    val pack = pm.pack
    val msg = pm.content as MessageDevice.MessageDeviceIn
    when (msg.type) {
      DeviceInMessageType.DEVICE_HEARTBEAT -> {
        val hb = pm.content as DeviceHeartBeat
        deviceStream.emit(
          deviceStream.value.copy(
            id = pm.pack.deviceId,
//            lastSeen = Instant.fromEpochMilliseconds(pm.pack.epoch),
            lastSeen = Clock.System.now(),
            licenseState = hb.licenseState,
            state = Device.DeviceState.Active,
          ),
        )
        outStream.emit(DeviceHeartBeatResponse(hb.sequence))
        locationStream.value =
          Location(
            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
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
      }

      DeviceInMessageType.DEVICE_LIC_UPDATE_RESULT -> {
        val result = (pm.content as DeviceLicenseUpdateResult).success
        log("PackMessageProcessor.device_lic_update_result", "$msg")
        if (result) {
          eventManager.post(message = Res.string.event_lic_update_successfully)
          outStream.emit(DeviceLicenseStateRequest())
        } else {
          eventManager.post(message = Res.string.event_lic_update_failed)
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
