package com.wanontech.dimo.module.alpha

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.Obstruction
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
import com.wanontech.dimo.domain.ModuleType.Companion.isAlpha
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.module.ModuleExt
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.alpha.ap.MessageRecvAlignGps
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvHeartBeatCnf
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollEarfcn
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.module.alpha.enb.MessageSendAdjustTime
import com.wanontech.dimo.module.alpha.enb.MessageSendDevState
import com.wanontech.dimo.module.alpha.enb.MessageSendDevVersion
import com.wanontech.dimo.module.alpha.enb.MessageSendDeviceType
import com.wanontech.dimo.module.alpha.enb.MessageSendDlSniffer
import com.wanontech.dimo.module.alpha.enb.MessageSendGetPaLnaInfo
import com.wanontech.dimo.module.alpha.enb.MessageSendGetPaLnaStatus
import com.wanontech.dimo.module.alpha.enb.MessageSendHeartBeat
import com.wanontech.dimo.module.alpha.enb.MessageSendMatchMasterSlave
import com.wanontech.dimo.module.alpha.enb.MessageSendNowPara
import com.wanontech.dimo.module.alpha.enb.MessageSendPollStatusReport
import com.wanontech.dimo.module.alpha.enb.MessageSendReqCnf
import com.wanontech.dimo.module.alpha.enb.MessageSendSyncResult
import com.wanontech.dimo.module.alpha.enb.MessageSendUeInfo
import com.wanontech.dimo.module.alpha.enb.MessageSendWarning
import com.wanontech.dimo.module.alpha.enb.MessageSendWorkModeConfig
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_failed
import com.wanontech.dimo.resources.enum_successful
import com.wanontech.dimo.resources.event_recv_0x03_send_req_cnf
import com.wanontech.dimo.resources.event_recv_0x07_send_dev_version
import com.wanontech.dimo.resources.event_recv_0x09_send_dev_state_high_temp
import com.wanontech.dimo.resources.event_recv_0xd4_send_work_config
import com.wanontech.dimo.resources.event_recv_0xd5_send_sync_result
import com.wanontech.dimo.resources.event_recv_0xe0_send_warning
import com.wanontech.dimo.resources.event_recv_func_para
import com.wanontech.dimo.resources.event_sent_init_queries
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
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.random.Random

const val LM_ALPHA_PROC_INIT = "aprc.    init"
const val LM_ALPHA_PROC_PROCESS = "aprc. process"

class AlphaMessageProcessor(
  private val db: Database,
  private val em: EventManager,
  private val prefs: StateFlow<UserPreferences>,
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val moduleStream: MutableStateFlow<Module>,
  private val missionStream: StateFlow<Mission>,
  private val subjectsStream: StateFlow<List<Subject>>,
  private val omStream: StateFlow<Obstruction>,
) {
  init {
    CoroutineScope(Dispatchers.Default).launch {
      log(LM_ALPHA_PROC_INIT, "Handling module changing")
      moduleStream
        .scan<Module, Module>(Module.ModuleDummy) { previous, current ->
          if ((previous == Module.ModuleDummy || !previous.active) &&
            (current.type.isAlpha() && current.active)
          ) {
            log(LM_ALPHA_PROC_INIT, "Send init messages when module changed to alpha")

            em.post(res = Res.string.event_sent_init_queries)
            queryAlphaParas { launch { outStream.emit(it) } }

            moduleSettingStates[ModuleSettingKey.AlphaFuncPara] = ModuleSettingState.FirstQuerySent
          }
          current
        }.collect {}
    }
  }

  suspend fun processMessage(
    msg: MessageAlpha,
    pack: MessagePack = MessagePack.AlphaToTerminal,
  ) {
    if (omStream.value == Obstruction.Offline) {
      return
    }

    val currentModule =
      if (moduleStream.value is Module.ModuleDummy) {
        Module.ModuleAlpha.None
      } else {
        val moduleAlpha = moduleStream.value as Module.ModuleAlpha
        if (moduleAlpha.type != ModuleType.ALPHA) {
          // already set, for desktop mode
          moduleAlpha
        } else {
          // update from agent
          moduleAlpha.copy(type = pack.srcModuleType)
        }
      }

    when (msg.header.type as SendPktType) {
      // 0x01
      SendPktType.SendHeartBeat -> {
        val msgBody = msg.body as MessageSendHeartBeat

        // update module's rf status
        moduleStream.emit(
          currentModule.copy(
            active = true,
            lastSeen = Clock.System.now(),
            rfStatus = if (msgBody.rfEnable) RfStatus.On else RfStatus.Off,
          ),
        )

        // ack the heartbeat
        outStream.emit(MessageAlpha(RecvPktType.RecvHeartBeatCnf, MessageRecvHeartBeatCnf()))
      }

      // 0x03
      SendPktType.SendReqCnf -> {
        val msgBody = msg.body as MessageSendReqCnf
        if (msgBody.cnfType != RecvPktType.RecvHeartBeatCnf) {
          log(LM_ALPHA_PROC_PROCESS, "${msgBody.cnfType}, ${msgBody.success}")
          em.post(
            type = if (msgBody.success) Event.Type.Info else Event.Type.Failed,
            res = Res.string.event_recv_0x03_send_req_cnf,
            "${msgBody.cnfType}",
            if (msgBody.success) Res.string.enum_successful else Res.string.enum_failed,
          )
        }
      }

      // 0x07
      SendPktType.SendDevVersion -> {
        val msgBody = msg.body as MessageSendDevVersion
        em.post(Event.Type.Info, Res.string.event_recv_0x07_send_dev_version, msgBody.toString())
        log(LM_ALPHA_PROC_PROCESS, "DevVersion: $msgBody")
      }

      // 0x0b
      SendPktType.SendDeviceType -> {
        val msgBody = msg.body as MessageSendDeviceType
      }

      // 0x09
      SendPktType.SendDevState -> {
        val msgBody = msg.body as MessageSendDevState
        moduleStream.emit(currentModule.copy(temperature = msgBody.temperature))
        if (msgBody.temperature > temperatureThreshold) {
          em.post(Event.Type.Warning, Res.string.event_recv_0x09_send_dev_state_high_temp)
        }
      }

      // 0xd6
      SendPktType.SendMatchMasterSlave -> {
        val msgBody = msg.body as MessageSendMatchMasterSlave
      }

      // 0xd4
      SendPktType.SendWorkModeConfig -> {
        val msgBody = msg.body as MessageSendWorkModeConfig
        moduleStream.emit(currentModule.copy(workMode = msgBody.toMessageRecvWorkModeConfig()))
        em.post(
          type = Event.Type.Info,
          res = Res.string.event_recv_0xd4_send_work_config,
          msgBody.syncMode.stringRes(),
        )
      }

      // 0x0a
      SendPktType.SendDlSniffer -> {
        val msgBody = msg.body as MessageSendDlSniffer

//        em.post(
//          type = if (msgBody.valid) Event.Type.Info else Event.Type.Failed,
//          res = Res.string.event_recv_0x0a_send_dl_sniff,
//          if (msgBody.valid) msgBody.syncStatus.note else Res.string.enum_sniffer_state_invalid,
//        )
      }

      // 0xd5
      SendPktType.SendSyncResult -> {
        val msgBody = msg.body as MessageSendSyncResult
        moduleStream.emit(
          currentModule.copy(
            workMode = currentModule.workMode?.copy(syncMode = msgBody.syncMode),
            gpsSyncState = if (msgBody.syncResult) GpsSyncState.Success else GpsSyncState.Failed,
          ),
        )
        em.post(
          type = if (msgBody.syncResult) Event.Type.Info else Event.Type.Failed,
          res = Res.string.event_recv_0xd5_send_sync_result,
          msgBody.syncMode.stringRes(),
          if (msgBody.syncResult) Res.string.enum_successful else Res.string.enum_failed,
        )
      }

      // 0xe0
      SendPktType.SendWarning -> {
        val msgBody = msg.body as MessageSendWarning
        if (msgBody.count > 0) {
          msgBody.warnings.forEach {
            em.post(type = Event.Type.Warning, res = Res.string.event_recv_0xe0_send_warning, it)
//            if (it.startsWith("10#")) {
//              if (currentModule.workMode?.syncMode == SyncMode.Gps) {
//                em.post(type = Event.Type.Warning, res = Res.string.event_recv_warning, it)
//              }
//            } else {
//              em.post(type = Event.Type.Warning, res = Res.string.event_recv_warning, it)
//            }
          }
        }
      }

      // 0x0e
      SendPktType.SendPollStatusReport -> {
        val msgBody = msg.body as MessageSendPollStatusReport
//        em.post(Event.Type.Info, "poll: ${msgBody.band}, ${msgBody.dlEarfcn}")
        moduleStream.emit(currentModule.copy(arfcnState = ArfcnState(current = msgBody.dlEarfcn)))
      }

      SendPktType.SendGetPaLnaStatus -> {
        val msgBody = msg.body as MessageSendGetPaLnaStatus
      }

      SendPktType.SendGetPaLnaInfo -> {
        val msgBody = msg.body as MessageSendGetPaLnaInfo
      }

      SendPktType.SendNowPara -> {
        val msgBody = msg.body as MessageSendNowPara
        when (msgBody.nowType) {
          RecvPktType.RecvRfPara -> {
            val rfPara = msgBody.para as MessageRecvRfPara
            moduleStream.emit(
              currentModule.copy(
                rfPara = rfPara,
                arfcnState = ArfcnState(current = rfPara.dlEarfcn),
              ),
            )
            log(LM_ALPHA_PROC_PROCESS, "NowPara[rf]: ${msgBody.para}")
          }

          RecvPktType.RecvFunctionPara -> {
            val para = msgBody.para as MessageRecvFunctionPara
            moduleStream.emit(currentModule.copy(funcPara = para))
            log(LM_ALPHA_PROC_PROCESS, "NowPara[function]: ${msgBody.para}")

            if (moduleSettingStates[ModuleSettingKey.AlphaFuncPara] == ModuleSettingState.FirstQuerySent) {
              em.post(res = Res.string.event_recv_func_para)
              if (prefs.value.module.autoTargeting) {
                log(
                  LM_ALPHA_PROC_PROCESS,
                  "Got first response of func para, apply settings from app",
                )
                updateAlphaSubjects(subjectsStream.value.filter { it.active }, para) {
                  CoroutineScope(Dispatchers.Default).launch {
                    outStream.emit(it)
                  }
                }
              }
            }
            moduleSettingStates[ModuleSettingKey.AlphaFuncPara] = ModuleSettingState.Ready
          }

          // module will NEVER ack 0xD4
          RecvPktType.RecvWorkModeConfig -> {
            val actualBody = msgBody.para as MessageSendWorkModeConfig
          }

          RecvPktType.RecvPollBand -> {
            val actualBody = msgBody.para as MessageRecvPollBand
            log(
              LM_ALPHA_PROC_PROCESS,
              "polling: ${actualBody.boolPoll}, bands: ${
                actualBody.interBandPollCfgs.joinToString {
                  it.dlEarfcns.joinToString { it.toString() }
                }
              }",
            )
            moduleStream.emit(currentModule.copy(bandsPara = actualBody))
          }

          // we do NOT use this
          RecvPktType.RecvPollEarfcn -> {
            val actualBody = msgBody.para as MessageRecvPollEarfcn
          }

          RecvPktType.RecvAlignGps -> {
            val actualBody = msgBody.para as MessageRecvAlignGps
            moduleStream.emit(currentModule.copy(gpsOffset = actualBody.offset))
          }

          RecvPktType.RecvAuthStatus,
          RecvPktType.RecvAutoConfig,
          -> {
          }

          else -> {
            log(LM_ALPHA_PROC_PROCESS, "received unknown now para: $msgBody")
          }
        }
      }

      SendPktType.SendUeInfo -> {
        val ueInfo = msg.body as MessageSendUeInfo
        val si = ueInfo.calcSignal(pack.altitude)

        if (omStream.value == Obstruction.Omit) {
          if (si == 0) {
            if (Random.nextInt(100) > 10) {
              return
            }
          } else {
            return
          }
        }

        log(LM_ALPHA_PROC_PROCESS, "ue: $ueInfo")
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
            ein = ueInfo.ueImsi,
            si = si,
            moduleExt =
              Json.encodeToString(
                ModuleExt(
                  earfcn = ueInfo.earfcn,
                  signalStrength = ueInfo.signalStrength(),
                ),
              ),
          ).saveable(),
        )
      }

      SendPktType.SendAdjustTime -> {
        val msgBody = msg.body as MessageSendAdjustTime
//        outStream.emit(MessageAlpha(RecvPktType.RecvAdjustTime, MessageRecvAdjustTime()))
      }

      SendPktType.SendBlackBoxMsg,
      SendPktType.SendBlackBoxCommonInfoWa,
      SendPktType.SendBlackBoxCheckResultWa,
      -> {
      }

      else -> {
        log(
          LM_ALPHA_PROC_PROCESS,
          "ignore message: ${msg.header.type}, bytes: ${msg.encode().fmtHex()}, \n" +
            "${msg.body}\n" +
            "with ${if (pack != MessagePack.Dummy) pack.encode().fmtHex() else "no pack"}",
        )
//        em.post(
//          Event.Type.Warning,
//          res = Res.string.event_recv_0xxx_unknown_message,
//          msg.encode().fmtHex(),
//        )
      }
    }
  }

  private fun MessageSendUeInfo.calcSignal(height: Float = 0.0f): Int =
    ueUlPwr
      .slice(0 until ueUlPwrNo)
      .average()
      .div(2.30)
      .toInt()

  private fun MessageSendUeInfo.signalStrength(): Int =
    ueUlPwr
      .slice(0 until ueUlPwrNo)
      .average()
      .toInt()
}
