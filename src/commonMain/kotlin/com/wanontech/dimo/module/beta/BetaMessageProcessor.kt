package com.wanontech.dimo.module.beta

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.beta.enb.MessageArfcnInd
import com.wanontech.dimo.module.beta.enb.MessageBaseInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCellStateInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCommonEnbAck
import com.wanontech.dimo.module.beta.enb.MessageControlUeListCfgAck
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
import com.wanontech.dimo.module.beta.lmt.MessageGetArfcn
import com.wanontech.dimo.module.beta.lmt.MessageRebootCfg
import com.wanontech.dimo.module.beta.lmt.MessageSysArfcnCfg
import com.wanontech.dimo.module.beta.lmt.MessageSysInitSuccRsp
import com.wanontech.helper.id
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

class BetaMessageProcessor(
  private val db: Database,
  private val em: EventManager,
  private val prefs: StateFlow<UserPreferences>,
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val moduleStream: MutableStateFlow<Module>,
  private val missionStream: StateFlow<Mission>,
  private val targetsStream: StateFlow<List<Target>>,
) {
  init {
    CoroutineScope(Dispatchers.Default).launch {
      log("BetaMessageProcessor.init", "Handling module changing")
      moduleStream.scan<Module, Module>(Module.ModuleDummy) { previous, current ->
        if (previous == Module.ModuleDummy && current.type == ModuleType.BETA) {
          if (prefs.value.module.autoTrackingTargets) {
            em.post("Query cell info")
            outStream.emit(MessageGetArfcn())

            moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.FirstQuerySent
          }
        }
        current
      }.collect {}
    }
  }

  suspend fun processBetaMessage(
    msg: MessageEnb,
    pack: MessagePack = MessagePack.BetaToTerminal,
  ) {
    when (msg) {
      // periodic heartbeat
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
        em.post("tdd scan/syncing: ${msg.collectionTypeFlag}")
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
          em.post("sys arfcn config successful.")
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

      is MessageControlUeListCfgAck -> {
        em.post("control list config: ${msg.result}")
        log("BetaMessageProcessor.process", "MessageControlUeListCfgAck: $msg")
      }

      is MessageArfcnInd -> {
        em.post("got cell cfg: band ${msg.cfgInfo.band}")
        val module = moduleStream.value as Module.ModuleBeta
        moduleStream.emit(module.copy(cellCfg = msg.cfgInfo))
        if (moduleSettingStates[ModuleSettingKey.BetaCellCfg] == ModuleSettingState.FirstQuerySent) {
          // cell not started yet, trigger it
          outStream.emit(MessageSysArfcnCfg(msg.cfgInfo))
          // and apply blacklist, hope it works
          if (prefs.value.module.autoTrackingTargets) {
            log("BetaMessageProcessor.init", "Apply settings from app")
            updateBetaTargets(targetsStream.value.filter { it.active }) {
              CoroutineScope(Dispatchers.Default).launch {
                outStream.emit(it)
              }
            }
          }
          moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.Ready
        }
      }
      // ack for other query command
      is MessageBaseInfoQueryAck,
      is MessageCellStateInfoQueryAck,
      is MessageMeasUeCfgQueryAck,
      -> {
        em.post("unprocessed message: ${msg.header.type}")
        log("BetaMessageProcessor.process", "unprocessed: $msg")
      }

      is MessageCommonEnbAck -> {
        log("BetaMessageProcessor.process", "common ack: $msg")
      }

      is MessageUnknown ->
        log(
          "ignore beta message: ${msg.header.type}, bytes: ${msg.encode().fmtHex()}, " +
            "with pack: ${if (pack != MessagePack.Dummy) pack.encode().fmtHex() else ""}",
        )
    }
  }
}
