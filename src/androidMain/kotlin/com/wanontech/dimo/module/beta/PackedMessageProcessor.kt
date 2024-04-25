package com.wanontech.dimo.module.beta

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.device.DeviceHeartBeat
import com.wanontech.dimo.device.DeviceInMessageType
import com.wanontech.dimo.device.MessageDevice
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.PackedMessage
import com.wanontech.dimo.join
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow

/**
 * after received in dji callback, messages all processed here.
 */
class PackedMessageProcessor(
  db: Database,
  em: EventManager,
  private val rawInStream: SharedFlow<PackedMessage>,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val moduleStream: MutableStateFlow<Module>,
  private val deviceStream: MutableStateFlow<Device>,
) {
  private val inStream: Flow<PackedMessage> = rawInStream.join()

  private val betaProcessor = BetaMessageProcessor(db, em, outStream, moduleStream)

  suspend fun start(): Unit =
    coroutineScope {
      log("init message processor")
      inStream.collect { pm ->
        when (pm.content) {
          is MessageDevice.MessageDeviceIn -> processDeviceMessage(pm)
          is MessageEnb -> betaProcessor.processBetaMessage(pm.content as MessageEnb, pm.pack)
//          is  -> processAlphaMessage(pm)
          else -> {
            log("unknown type: ${pm.encode().fmtHex()}")
          }
        }
      }
    }

  private suspend fun processDeviceMessage(pm: PackedMessage) {
    val msg = pm.content as MessageDevice.MessageDeviceIn
    log("device message: $msg")
    when (msg.type) {
      DeviceInMessageType.DEVICE_HEARTBEAT -> {
        val hb = pm.content as DeviceHeartBeat
        deviceStream.emit(
          deviceStream.value.copy(
            id = pm.pack.deviceId,
            licenseState = hb.licenseState,
            state = Device.DeviceState.Active,
          ),
        )
      }

      DeviceInMessageType.DEVICE_LIC_UPDATE_RESULT -> TODO()
      DeviceInMessageType.DEVICE_LIC_STATE_RESPONSE -> TODO()
      else -> {
        log("unrecognized device message: ${pm.encode().fmtHex()}")
      }
    }
  }

  private suspend fun processAlphaMessage(pm: PackedMessage): Nothing = TODO()
}
