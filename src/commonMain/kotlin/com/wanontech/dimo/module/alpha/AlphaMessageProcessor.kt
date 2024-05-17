package com.wanontech.dimo.module.alpha

import com.google.openlocationcode.OpenLocationCode
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.OLC_DIGITS
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.ModuleSettingKey
import com.wanontech.dimo.module.ModuleSettingState
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.module.alpha.ap.MessageRecvAdjustTime
import com.wanontech.dimo.module.alpha.ap.MessageRecvAlignGps
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvHeartBeatCnf
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollEarfcn
import com.wanontech.dimo.module.alpha.ap.MessageRecvQueryVer
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvUpdateImsiLib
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
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class AlphaMessageProcessor(
  private val db: Database,
  private val em: EventManager,
  private val prefs: StateFlow<UserPreferences>,
  private val moduleSettingStates: MutableMap<ModuleSettingKey, ModuleSettingState>,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val moduleStream: MutableStateFlow<Module>,
  private val einStream: MutableStateFlow<Ein>,
  private val missionStream: StateFlow<Mission>,
  private val targetsStream: StateFlow<List<Target>>,
) {
  init {
    CoroutineScope(Dispatchers.Default).launch {
      log("AlphaMessageProcessor.init", "Handling module changing")
      moduleStream.scan<Module, Module>(Module.ModuleDummy) { previous, current ->
        if (previous == Module.ModuleDummy && current.type == ModuleType.ALPHA) {
          log("AlphaMessageProcessor.init", "Send init messages when module changed to alpha")
          em.post("Query module paras")
          initMessages.forEach { outStream.emit(it) }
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
    val currentModule =
      if (moduleStream.value is Module.ModuleDummy) {
        Module.ModuleAlpha.None
      } else {
        (moduleStream.value as Module.ModuleAlpha).copy(type = pack.srcModuleType)
      }

    when (msg.header.type as SendPktType) {
      // periodic heartbeat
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

      SendPktType.SendReqCnf -> {
        val msgBody = msg.body as MessageSendReqCnf
        if (msgBody.cnfType != RecvPktType.RecvHeartBeatCnf) {
          em.post("Confirmed:: type: ${msgBody.cnfType}, result: ${msgBody.cnfInd}")
        }
      }

      SendPktType.SendDevVersion -> {
        val msgBody = msg.body as MessageSendDevVersion
        em.post(
          "Version:: license overdue: ${msgBody.licenseOverdue}, fpga: ${msgBody.fpgaVersion}, bbu: ${msgBody.bbuVersion}, " +
            "software: ${msgBody.softwareVersion}, pa: ${msgBody.paVersion}",
        )
      }

      SendPktType.SendDeviceType -> {
        val msgBody = msg.body as MessageSendDeviceType
        em.post("Type:: device: ${msgBody.deviceType.note}, auth: ${msgBody.authType.note}")
      }

      SendPktType.SendDevState -> {
        val msgBody = msg.body as MessageSendDevState
        em.post("State:: temperature: ${msgBody.temperature}, cpu: ${msgBody.cpuUtility}, expiration: ${msgBody.expirationTime}")
      }

      SendPktType.SendMatchMasterSlave -> {
        val msgBody = msg.body as MessageSendMatchMasterSlave
        em.post(
          "Board:: type: ${msgBody.currentBoardCfg.note}" +
            "master mac: ${msgBody.macMaster}, slave mac: ${msgBody.macSlave}",
        )
      }

      SendPktType.SendWorkModeConfig -> {
        val msgBody = msg.body as MessageSendWorkModeConfig
        moduleStream.emit(currentModule.copy(workMode = msgBody.toMessageRecvWorkModeConfig()))
        em.post("Work Config:: $msgBody")
      }

      SendPktType.SendDlSniffer -> {
        val msgBody = msg.body as MessageSendDlSniffer
        em.post(
          "Sniffer:: enabled: ${msgBody.valid}" +
            if (msgBody.valid) ", status: ${msgBody.syncStatus.note}" else "",
        )
      }

      SendPktType.SendSyncResult -> {
        val msgBody = msg.body as MessageSendSyncResult
        em.post("Sync:: mode: ${msgBody.syncMode}, success: ${msgBody.syncResult}")
      }

      SendPktType.SendWarning -> {
        val msgBody = msg.body as MessageSendWarning
        if (msgBody.count > 0) {
          msgBody.warnings.forEach {
            em.post("Warning:: $it")
          }
        }
      }

      SendPktType.SendPollStatusReport -> {
        val msgBody = msg.body as MessageSendPollStatusReport
        em.post("Band poll:: band: ${msgBody.band.note}, earfcn: ${msgBody.dlEarfcn}")
      }

      SendPktType.SendGetPaLnaStatus -> {
        val msgBody = msg.body as MessageSendGetPaLnaStatus
        em.post("PaLna Status:: valid: ${msgBody.valid}, on: ${msgBody.onOffPa}, band: ${msgBody.band.note}")
      }

      SendPktType.SendGetPaLnaInfo -> {
        val msgBody = msg.body as MessageSendGetPaLnaInfo
        em.post("PA/LNA:: total: ${msgBody.paCount}, current: ${msgBody.paInfoElments[msgBody.currentPa].provider}")
      }

      SendPktType.SendNowPara -> {
        val msgBody = msg.body as MessageSendNowPara
        when (msgBody.nowType) {
          RecvPktType.RecvRfPara -> {
            moduleStream.emit(currentModule.copy(rfPara = msgBody.para as MessageRecvRfPara))
            log("NowPara[rf]", "${msgBody.para}")
          }

          RecvPktType.RecvFunctionPara -> {
            val para = msgBody.para as MessageRecvFunctionPara
            moduleStream.emit(currentModule.copy(funcPara = para))
            log("NowPara[function]", "${msgBody.para}")

            if (moduleSettingStates[ModuleSettingKey.AlphaFuncPara] == ModuleSettingState.FirstQuerySent) {
              // FIXME resume this logic if multi target supported
              if (prefs.value.module.autoTrackingTargets && false) {
                outStream.emit(
                  MessageAlpha(
                    RecvPktType.RecvFunctionPara,
                    para.copy(
                      controlRange = MessageRecvFunctionPara.ControlRange.Blacklist,
                      controlMode = MessageRecvFunctionPara.ControlMode.Default,
                    ),
                  ),
                )
                outStream.emit(
                  MessageAlpha(
                    RecvPktType.RecvUpdateImsiLib,
                    MessageRecvUpdateImsiLib(targetsStream.value.filter { it.applied }.map { it.ein }),
                  ),
                )
              }
            }
            moduleSettingStates[ModuleSettingKey.AlphaFuncPara] = ModuleSettingState.Ready
          }

          RecvPktType.RecvWorkModeConfig -> {
            val actualBody = msgBody.para as MessageSendWorkModeConfig
            em.post("Queried Work Config:: sync mode: ${actualBody.syncMode.note}")
          }

          RecvPktType.RecvPollBand -> {
            val actualBody = msgBody.para as MessageRecvPollBand
            moduleStream.emit(currentModule.copy(bandsPara = actualBody))
            em.post(
              "Queried Poll Band:: enabled: ${actualBody.boolPoll}, " +
                "bands: ${
                  actualBody.interBandPollCfgs.joinToString(",") {
                    it.band.note +
                      it.dlEarfcns.joinToString(",", "[", "]")
                  }
                }",
            )
          }

          RecvPktType.RecvPollEarfcn -> {
            val actualBody = msgBody.para as MessageRecvPollEarfcn
            em.post(
              "Queried Poll Earfcn:: enabled: ${actualBody.boolPoll}, " +
                "bands: ${
                  actualBody.intraBandPollCfgs.joinToString(",") {
                    it.band.note + "[" + it.dlEarfcn + "]"
                  }
                }",
            )
          }

          RecvPktType.RecvAlignGps -> {
            val actualBody = msgBody.para as MessageRecvAlignGps
            moduleStream.emit(currentModule.copy(gpsOffset = actualBody.offset))
            em.post(
              "Queried Aligh Gps:: ${actualBody.offset}",
            )
          }

          RecvPktType.RecvAuthStatus,
          RecvPktType.RecvAutoConfig,
          -> {
          }

          else -> TODO()
        }
      }

      SendPktType.SendUeInfo -> {
        val msgBody = msg.body as MessageSendUeInfo
        val si = msgBody.calcSignal(pack.altitude)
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
            ein = msgBody.ueImsi,
            si = si,
            moduleExt = Json.encodeToString(ModuleExt(earfcn = msgBody.earfcn)),
          ).saveable(),
        )
        // FIXME keep imsi lib in db?
        // if app restarts but the agent keep running
        // no way to know the imsi lib
        if (si > 0) {
          einStream.emit(Ein(msgBody.ueImsi, si))
        }
      }

      SendPktType.SendAdjustTime -> {
        val msgBody = msg.body as MessageSendAdjustTime
        em.post(
          "Time:: ${
            Instant.fromEpochSeconds(msgBody.clientSecond.toLong())
              .toLocalDateTime(TimeZone.currentSystemDefault())
          }",
        )
        outStream.emit(MessageAlpha(RecvPktType.RecvAdjustTime, MessageRecvAdjustTime()))
      }

      SendPktType.SendBlackBoxMsg,
      SendPktType.SendBlackBoxCommonInfoWa,
      SendPktType.SendBlackBoxCheckResultWa,
      -> {
      }

      else ->
        log(
          "ignore message: ${msg.header.type}, bytes: ${msg.encode().fmtHex()}, \n" +
            "${msg.body}\n" +
            "with ${if (pack != MessagePack.Dummy) pack.encode().fmtHex() else "no pack"}",
        )
    }
  }

  companion object {
    val initMessages =
      listOf(
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = RecvPktType.RecvAuthStatus),
        ),
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = RecvPktType.RecvRfPara),
        ),
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = RecvPktType.RecvFunctionPara),
        ),
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = RecvPktType.RecvAlignGps),
        ),
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = RecvPktType.RecvGetPaLnaInfo),
        ),
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = RecvPktType.RecvPollBand),
        ),
        MessageAlpha(
          RecvPktType.RecvQueryVer,
          MessageRecvQueryVer(),
        ),
        MessageAlpha(
          RecvPktType.RecvNowPara,
          MessageRecvNowPara(nowType = RecvPktType.RecvAutoConfig),
        ),
        // FIXME: set sync mode should be user controlled
//        MessageAlpha(
//          RecvPktType.RecvWorkModeConfig,
//          MessageRecvWorkModeConfig(syncMode = SyncMode.Free),
//        ),
      )
  }

  private fun MessageSendUeInfo.calcSignal(height: Float = 0.0f): Int = ueUlPwr.slice(0 until ueUlPwrNo).average().div(2.55).toInt()
}
