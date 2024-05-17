package com.wanontech.dimo.module.beta

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.beta.enb.MessageArfcnInd
import com.wanontech.dimo.module.beta.enb.MessageBaseInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCellStateInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCommonEnbAck
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.dimo.module.beta.enb.MessageMeasInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageMeasUeAck
import com.wanontech.dimo.module.beta.enb.MessageMeasUeCfgQueryAck
import com.wanontech.dimo.module.beta.enb.MessageRebootAck
import com.wanontech.dimo.module.beta.enb.MessageRemInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageSetAdminStateAck
import com.wanontech.dimo.module.beta.enb.MessageStateInd
import com.wanontech.dimo.module.beta.enb.MessageSysArfcnAck
import com.wanontech.dimo.module.beta.enb.MessageSysInitSuccInd
import com.wanontech.dimo.module.beta.enb.MessageSysModeAck
import com.wanontech.dimo.module.beta.enb.MessageUeInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageUnknown
import com.wanontech.dimo.module.beta.lmt.MessageRebootCfg
import com.wanontech.dimo.module.beta.lmt.MessageSysInitSuccRsp
import com.wanontech.helper.id
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

class BetaMessageProcessor(
  private val db: Database,
  private val em: EventManager,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val moduleStream: MutableStateFlow<Module>,
  private val einStream: MutableStateFlow<Ein>,
) {
  suspend fun processBetaMessage(
    msg: MessageEnb,
    pack: MessagePack = MessagePack.BetaToTerminal,
  ) {
    when (msg) {
      // periodic heatbeat
      is MessageSysInitSuccInd -> {
        val lastModule = moduleStream.value
        if (lastModule is Module.ModuleBeta) {
          moduleStream.emit(
            lastModule.copy(
              sysMode = msg.header.mode,
              cellState = msg.cellState,
              active = true,
              lastSeen = Clock.System.now(),
            ),
          )
        } else {
          moduleStream.emit(
            Module.ModuleBeta(
              sysMode = msg.header.mode,
              cellState = msg.cellState,
              active = true,
              lastSeen = Clock.System.now(),
            ),
          )
        }
        outStream.emit(MessageSysInitSuccRsp(msg.header.mode))
      }
      // every reboot/power on of the cell
      is MessageStateInd -> {
        em.post("enb state changed to: ${msg.enbState}")
      }

      is MessageRemInfoRpt -> {
        // TODO correct message
        em.post("tdd scan/syning: ${msg.collectionTypeFlag}")
      }

      // periodic report
      is MessageUeInfoRpt -> {
        db.metricQueries.insert(
          Metric(
            id = id(),
            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            ein = msg.imsi,
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
          ).saveable(),
        )
      }

      is MessageMeasInfoRpt -> {
        db.metricQueries.insert(
          Metric(
            id = id(),
            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            ein = msg.imsi,
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            si = if (msg.measureValue == Int.MIN_VALUE) -1 else msg.measureValue,
          ).saveable(),
        )
        if (msg.measureValue > 0) {
          einStream.emit(Ein(msg.imsi, msg.measureValue))
        }
      }

      // ack for config command
      is MessageSysModeAck -> {
        if (msg.result == 0) {
          em.post("sysmode config successful, reboot now.")
          outStream.emit(MessageRebootCfg())
        } else {
          em.post("sysmode config failed.")
        }
      }

      is MessageSysArfcnAck -> {
        if (msg.result == 0) {
          em.post("sys arfcn config successful, reboot now.")
        } else {
          em.post("sys arfcn config failed.")
        }
      }

      is MessageMeasUeAck -> {
        if (msg.result == 0) {
          em.post("meas ue config successful.")
        } else {
          em.post("meas ue config failed.")
        }
      }

      is MessageSetAdminStateAck -> {
        if (msg.result == 0) {
          em.post("admin state config successful.")
        } else {
          em.post("admin state config failed.")
        }
      }

      is MessageRebootAck -> {
        if (msg.result == 0) {
          em.post("rebooting.")
        } else {
          em.post("reboot failed.")
        }
      }

      // ack for query command
      is MessageArfcnInd,
      is MessageBaseInfoQueryAck,
      is MessageCellStateInfoQueryAck,
      is MessageMeasUeCfgQueryAck,
      -> {
        TODO()
      }

      is MessageCommonEnbAck -> TODO()
      is MessageUnknown ->
        log(
          "ignore beta message: ${msg.header.type}, bytes: ${msg.encode().fmtHex()}, " +
            "with pack: ${if (pack != MessagePack.Dummy) pack.encode().fmtHex() else ""}",
        )
    }
  }
}
