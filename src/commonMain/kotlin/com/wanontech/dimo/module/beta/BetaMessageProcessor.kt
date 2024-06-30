package com.wanontech.dimo.module.beta

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.ArfcnState
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.module.ModuleExt
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.module.beta.enb.MessageArfcnInd
import com.wanontech.dimo.module.beta.enb.MessageBaseInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCellStateInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageCommonEnbAck
import com.wanontech.dimo.module.beta.enb.MessageControlUeListCfgAck
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.dimo.module.beta.enb.MessageMeasInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageMeasUeAck
import com.wanontech.dimo.module.beta.enb.MessageMeasUeCfgQueryAck
import com.wanontech.dimo.module.beta.enb.MessageMultiBandPowerDecreaseAck
import com.wanontech.dimo.module.beta.enb.MessageMultiBandPowerDecreaseQueryAck
import com.wanontech.dimo.module.beta.enb.MessageRebootAck
import com.wanontech.dimo.module.beta.enb.MessageRemInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageRemModeCfgAck
import com.wanontech.dimo.module.beta.enb.MessageSelfCfgArfcnQueryAck
import com.wanontech.dimo.module.beta.enb.MessageSetAdminStateAck
import com.wanontech.dimo.module.beta.enb.MessageStateInd
import com.wanontech.dimo.module.beta.enb.MessageSyncInfoQueryAck
import com.wanontech.dimo.module.beta.enb.MessageSysArfcnAck
import com.wanontech.dimo.module.beta.enb.MessageSysArfcnModAck
import com.wanontech.dimo.module.beta.enb.MessageSysInitSuccInd
import com.wanontech.dimo.module.beta.enb.MessageSysModeAck
import com.wanontech.dimo.module.beta.enb.MessageSysPwr1DecreaseAck
import com.wanontech.dimo.module.beta.enb.MessageUeInfoRpt
import com.wanontech.dimo.module.beta.enb.MessageUnknown
import com.wanontech.dimo.module.beta.lmt.MessageGetArfcn
import com.wanontech.dimo.module.beta.lmt.MessageRebootCfg
import com.wanontech.dimo.module.beta.lmt.MessageSyncInfoQuery
import com.wanontech.dimo.module.beta.lmt.MessageSysInitSuccRsp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_failed
import com.wanontech.dimo.resources.enum_successful
import com.wanontech.dimo.resources.event_cfg_ctrl_ue_list
import com.wanontech.dimo.resources.event_fail_cfg_arfcn
import com.wanontech.dimo.resources.event_fail_cfg_meas
import com.wanontech.dimo.resources.event_fail_cfg_sys_mode
import com.wanontech.dimo.resources.event_fail_reboot
import com.wanontech.dimo.resources.event_fail_rem_mode
import com.wanontech.dimo.resources.event_fail_set_admin_state
import com.wanontech.dimo.resources.event_meas_cfg
import com.wanontech.dimo.resources.event_recv_cell_state
import com.wanontech.dimo.resources.event_result_multi_band_power_decrease
import com.wanontech.dimo.resources.event_result_sys_arfcn_mod
import com.wanontech.dimo.resources.event_sent_query_cell_info
import com.wanontech.dimo.resources.event_sent_reboot
import com.wanontech.dimo.resources.event_sent_rem_mode
import com.wanontech.dimo.resources.event_sent_set_admin_state
import com.wanontech.dimo.resources.event_succ_cfg_arfcn
import com.wanontech.dimo.resources.event_succ_cfg_meas
import com.wanontech.dimo.resources.event_succ_cfg_sys_mode
import com.wanontech.dimo.resources.prompt_trigger_capturing
import com.wanontech.dimo.resources.prompt_trigger_detecting
import com.wanontech.dimo.ui.beta.stringRes
import com.wanontech.helper.id
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

const val LM_BETA_PROC_INIT = "bprc.    init"
const val LM_BETA_PROC_PROCESS = "bprc. process"

class BetaMessageProcessor(
  private val db: Database,
  private val em: EventManager,
  private val prefs: StateFlow<UserPreferences>,
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val moduleStream: MutableStateFlow<Module>,
  private val missionStream: StateFlow<Mission>,
  private val targetsStream: StateFlow<List<Target>>,
  private val pollingStateStream: StateFlow<PollingState>,
  private val updatePollingState: (PollingState.PollingStatus) -> Unit,
) {
  init {
    CoroutineScope(Dispatchers.Default).launch {
      log(LM_BETA_PROC_INIT, "Handling module changing")
      moduleStream
        .scan<Module, Module>(Module.ModuleDummy) { previous, current ->
          if ((previous == Module.ModuleBeta.None || previous == Module.ModuleDummy || !previous.active) &&
            (current.type == ModuleType.BETA && current.active)
          ) {
            log(LM_BETA_PROC_INIT, "First connect, query cell info")
            em.post(res = Res.string.event_sent_query_cell_info)
            outStream.emit(MessageGetArfcn())
            moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.FirstQuerySent
            delay(50)
            outStream.emit(MessageSyncInfoQuery())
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
        val arfcn =
          SysArfcn(
            ulEarfcn = msg.ulEarfcn,
            dlEarfcn = msg.dlEarfcn,
            plmn = msg.plmn,
            band = msg.band,
          )
        val lastModule = moduleStream.value
        if (lastModule is Module.ModuleBeta) {
          log(LM_BETA_PROC_PROCESS, "hb, earfcn: ${msg.dlEarfcn}")
          moduleStream.emit(
            lastModule.copy(
              sysMode = msg.header.mode,
              cellState = msg.cellState,
              active = true,
              lastSeen = Clock.System.now(),
              syncMode = msg.syncMode,
              syncState = msg.syncState,
              cellRtCfg = arfcn,
              arfcnState = lastModule.arfcnState.copy(current = msg.dlEarfcn),
            ),
          )
        } else {
          moduleStream.emit(
            Module.ModuleBeta(
              sysMode = msg.header.mode,
              cellState = msg.cellState,
              active = true,
              lastSeen = Clock.System.now(),
              syncMode = msg.syncMode,
              syncState = msg.syncState,
              cellRtCfg = arfcn,
              arfcnState = ArfcnState(msg.dlEarfcn),
            ),
          )
        }
        outStream.emit(MessageSysInitSuccRsp(msg.header.mode))
      }

      // every reboot/power on of the cell
      is MessageStateInd -> {
        em.post(
          type = if (msg.enbState.isFailed) Event.Type.Failed else Event.Type.Info,
          res = Res.string.event_recv_cell_state,
          msg.enbState.stringRes(),
        )
      }

      is MessageRemInfoRpt -> {
      }

      // periodic report
      is MessageUeInfoRpt -> {
        pausePolling(
          FunctionMode.Capture,
          msg.imsi,
          moduleStream.value as Module.ModuleBeta,
          pollingStateStream = pollingStateStream,
          updatePollingState = updatePollingState,
          targetsStream = targetsStream,
          prefsStream = prefs,
          enqueue = outStream::emit,
          postEvent = em::post,
        )

        db.metricQueries.insert(
          Metric(
            id = id(),
            missionId = missionStream.value.id,
            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            olc =
              OpenLocationCode.encode(
                pack.latitude.toDouble(),
                pack.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ein = msg.imsi,
            moduleExt = Json.encodeToString(ModuleExt(earfcn = moduleStream.value.arfcnState.current)),
          ).saveable(),
        )
      }

      // 0xf008
      is MessageMeasInfoRpt -> {
        pausePolling(
          FunctionMode.Detect,
          msg.imsi,
          moduleStream.value as Module.ModuleBeta,
          pollingStateStream = pollingStateStream,
          updatePollingState = updatePollingState,
          targetsStream = targetsStream,
          prefsStream = prefs,
          enqueue = outStream::emit,
          postEvent = em::post,
        )

        val si = msg.calcSignal()
        db.metricQueries.insert(
          Metric(
            id = id(),
            missionId = missionStream.value.id,
            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            olc =
              OpenLocationCode.encode(
                pack.latitude.toDouble(),
                pack.longitude.toDouble(),
                OLC_DIGITS,
              ),
            ein = msg.imsi,
            si = si,
            moduleExt =
              Json.encodeToString(
                ModuleExt(
                  earfcn = moduleStream.value.arfcnState.current,
                  signalStrength = msg.measureValue,
                ),
              ),
          ).saveable(),
        )
      }

      is MessageSysArfcnModAck -> {
        val module = moduleStream.value as Module.ModuleBeta
        if (msg.result == 0) {
          em.post(
            type = Event.Type.Info,
            res = Res.string.event_result_sys_arfcn_mod,
            module.arfcnState.next ?: -1,
            Res.string.enum_successful,
          )
          if (module.arfcnState.next != null &&
            ((module.arfcnState.timeout?.compareTo(Clock.System.now()) ?: 1) > 0)
          ) {
            moduleStream.emit(
              module.copy(
                arfcnState = ArfcnState(current = module.arfcnState.next!!),
                lastSeen = Clock.System.now(),
              ),
            )
//            em.post(
//              type = Event.Type.Info,
//              "set current arfcn: ${module.arfcnState.band}, ${module.arfcnState.next}",
//            )
            log(
              LM_BETA_PROC_PROCESS,
              "set arfcn: ${module.arfcnState.band}, ${module.arfcnState.next}, done",
            )
          } else {
            moduleStream.emit(module.copy(lastSeen = Clock.System.now()))
          }
        } else {
          em.post(
            type = Event.Type.Failed,
            res = Res.string.event_result_sys_arfcn_mod,
            module.arfcnState.next ?: -1,
            Res.string.enum_failed,
          )
          moduleStream.emit(module.copy(lastSeen = Clock.System.now()))
        }
      }

      // 0xf004
      // ack for 0xf003
      is MessageSysArfcnAck -> {
        val module = moduleStream.value as Module.ModuleBeta
        if (msg.result == 0) {
          em.post(res = Res.string.event_succ_cfg_arfcn)
          if (module.arfcnState.next != null &&
            ((module.arfcnState.timeout?.compareTo(Clock.System.now()) ?: 1) > 0)
          ) {
            moduleStream.emit(
              module.copy(
                arfcnState = ArfcnState(current = module.arfcnState.next!!),
                lastSeen = Clock.System.now(),
              ),
            )
            log(
              LM_BETA_PROC_PROCESS,
              "set arfcn: ${module.arfcnState.band}, ${module.arfcnState.next}, done",
            )
          } else {
            moduleStream.emit(module.copy(lastSeen = Clock.System.now()))
          }
        } else {
          em.post(type = Event.Type.Failed, res = Res.string.event_fail_cfg_arfcn)
          moduleStream.emit(module.copy(lastSeen = Clock.System.now()))
        }
      }

      // ack for config command
      is MessageSysModeAck -> {
        if (msg.result == 0) {
          em.post(res = Res.string.event_succ_cfg_sys_mode)
          outStream.emit(MessageRebootCfg())
        } else {
          em.post(type = Event.Type.Failed, res = Res.string.event_fail_cfg_sys_mode)
        }
      }

      is MessageMeasUeAck -> {
        if (msg.result == 0) {
          em.post(res = Res.string.event_succ_cfg_meas)
        } else {
          em.post(type = Event.Type.Failed, res = Res.string.event_fail_cfg_meas)
        }
      }

      is MessageSetAdminStateAck -> {
        if (msg.result == 0) {
          em.post(res = Res.string.event_sent_set_admin_state)
        } else {
          em.post(type = Event.Type.Failed, res = Res.string.event_fail_set_admin_state)
        }
      }

      is MessageRebootAck -> {
        if (msg.result == 0) {
          em.post(res = Res.string.event_sent_reboot)
          moduleStream.emit(Module.ModuleBeta.None)
          moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.FirstQuerySent
        } else {
          em.post(type = Event.Type.Failed, res = Res.string.event_fail_reboot)
        }
      }

      is MessageControlUeListCfgAck -> {
        em.post(type = Event.Type.Info, res = Res.string.event_cfg_ctrl_ue_list, "${msg.result}")
        log(LM_BETA_PROC_PROCESS, "MessageControlUeListCfgAck: $msg")
      }

      is MessageArfcnInd -> {
        val module = moduleStream.value as Module.ModuleBeta
        moduleStream.emit(module.copy(cellCfg = msg.cfgInfo, lastSeen = Clock.System.now()))
        if ((
            moduleSettingStates[ModuleSettingKey.BetaCellCfg] == ModuleSettingState.FirstQuerySent &&
              prefs.value.module.autoTargeting
          ) ||
          moduleSettingStates[ModuleSettingKey.BetaCellCfg] == ModuleSettingState.Obsoleted
        ) {
          log(LM_BETA_PROC_PROCESS, "Apply settings from app: workmode and targets.")
          val activeTargets = targetsStream.value.filter { it.active }
          if (activeTargets.isNotEmpty()) {
            em.post(Event.Type.Info, Res.string.prompt_trigger_detecting)
          } else {
            em.post(Event.Type.Info, Res.string.prompt_trigger_capturing)
          }
          updateBetaTargets(activeTargets) {
            CoroutineScope(Dispatchers.Default).launch {
              outStream.emit(it)
            }
          }
          moduleSettingStates[ModuleSettingKey.BetaCellCfg] = ModuleSettingState.Ready
        }
      }

      is MessageSyncInfoQueryAck -> {
        val module = moduleStream.value as Module.ModuleBeta
        moduleStream.emit(module.copy(syncMode = msg.syncMode, syncState = msg.syncState))
      }

      is MessageRemModeCfgAck -> {
        val module = moduleStream.value as Module.ModuleBeta
        if (msg.result == 0) {
          em.post(res = Res.string.event_sent_rem_mode)
        } else {
          em.post(type = Event.Type.Failed, res = Res.string.event_fail_rem_mode)
        }
      }

      is MessageMeasUeCfgQueryAck -> {
        val cfg = msg.measUeCfg
        em.post(
          type = Event.Type.Info,
          res = Res.string.event_meas_cfg,
          cfg.workMode.stringRes(),
          cfg.redirectSubMode,
          cfg.capturePeriod,
          cfg.imsi,
          cfg.measReportPeriod,
          cfg.schdUeMaxPowerTxFlag,
          cfg.schdUeMaxPowerValue,
//          cfg.schdUeU1FixedPrbSwitch,
          cfg.campOnAllowedFlag,
          cfg.srsSwitch,
//          cfg.controlSubMode,
        )
      }

      is MessageMultiBandPowerDecreaseQueryAck -> {
        val module = moduleStream.value as Module.ModuleBeta
        log(LM_BETA_PROC_PROCESS, "power query: ${msg.bandPowerDecreases}")
        em.post(Event.Type.Info, "Got multi band power decrease config.")
        moduleStream.emit(module.copy(powerDecreases = msg.bandPowerDecreases))
      }

      is MessageMultiBandPowerDecreaseAck -> {
        if (msg.result == 0) {
          em.post(
            type = Event.Type.Info,
            res = Res.string.event_result_multi_band_power_decrease,
            Res.string.enum_successful,
          )
        } else {
          em.post(
            type = Event.Type.Failed,
            res = Res.string.event_result_multi_band_power_decrease,
            Res.string.enum_failed,
          )
        }
      }

      is MessageSelfCfgArfcnQueryAck -> {
        log(LM_BETA_PROC_PROCESS, "$msg")
      }

      // ack for other query command
      is MessageBaseInfoQueryAck,
      is MessageCellStateInfoQueryAck,
      is MessageSysPwr1DecreaseAck,
      -> {
        log(LM_BETA_PROC_PROCESS, "unprocessed: $msg")
      }

      is MessageCommonEnbAck -> {
        log(LM_BETA_PROC_PROCESS, "common ack: $msg")
      }

      is MessageUnknown ->
        log(
          LM_BETA_PROC_PROCESS,
          "ignore beta message: ${msg.header.type}, bytes: ${msg.encode().fmtHex()}, " +
            "with pack: ${if (pack != MessagePack.Dummy) pack.encode().fmtHex() else ""}",
        )
    }
  }
}
