package com.wanontech.dimo.module.alpha

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvHeartBeatCnf
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.module.alpha.enb.MessageSendHeartBeat
import com.wanontech.dimo.module.alpha.enb.MessageSendNowPara
import com.wanontech.dimo.module.alpha.enb.MessageSendReqCnf
import com.wanontech.dimo.module.alpha.enb.MessageSendSyncResult
import com.wanontech.dimo.module.alpha.enb.MessageSendUeInfo
import com.wanontech.dimo.module.alpha.enb.MessageSendWarning
import com.wanontech.dimo.module.alpha.enb.MessageSendWorkModeConfig
import com.wanontech.helper.id
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.Clock
import kotlinx.datetime.Instant

class AlphaMessageProcessor(
  private val db: Database,
  private val em: EventManager,
  private val outStream: MutableSharedFlow<MessageContent>,
  private val moduleStream: MutableStateFlow<Module>,
) {
  suspend fun processMessage(
    msg: MessageAlpha,
    pack: MessagePack = MessagePack.Dummy,
  ) {
    val currentModule = moduleStream.value as Module.ModuleAlpha
//    log("AlphaMessageProcessor.processMessage", "module: $currentModule")

    when (msg.header.type) {
      // periodic heatbeat
      SendPktType.SendHeartBeat -> {
        val msgBody = msg.body as MessageSendHeartBeat

//        log("AlphaMessageProcess.process", "hb: $msgBody")

        // update module's rf para
        val rfPara = currentModule.rfPara?.copy(rfEnable = msgBody.rfEnable)
        moduleStream.emit(currentModule.copy(rfPara = rfPara))

        // ack the heartbeat
        outStream.emit(MessageAlpha(RecvPktType.RecvHeartBeatCnf, MessageRecvHeartBeatCnf()))
      }

      SendPktType.SendReqCnf -> {
        val msgBody = msg.body as MessageSendReqCnf
        if (msgBody.cnfType != RecvPktType.RecvHeartBeatCnf) {
          log("AlphaMessageProcessor.process", msg.toString())
          em.post("SendReqCnf: type: ${msgBody.cnfType}, result: ${msgBody.cnfInd}")
        }
      }

      SendPktType.SendDevState -> {
        // TODO update module state
      }

      SendPktType.SendDlSniffer -> {
        // TODO ???
      }

      SendPktType.SendWarning -> {
        val msgBody = msg.body as MessageSendWarning
        if (msgBody.count > 0) {
          msgBody.warnings.forEach {
            em.post("Warning: $it")
          }
        }
      }
      SendPktType.SendGetPaLnaStatus -> {}
      SendPktType.SendWorkModeConfig -> {
        val msgBody = msg.body as MessageSendWorkModeConfig
        em.post("Work Config:: sync mode: ${msgBody.syncMode.note}")
      }

      SendPktType.SendSyncResult -> {
        val msgBody = msg.body as MessageSendSyncResult
        em.post("Sync:: mode: ${msgBody.syncMode}, success: ${msgBody.syncResult}")
      }

      SendPktType.SendNowPara -> {
        val msgBody = msg.body as MessageSendNowPara
        when (msgBody.nowType) {
          RecvPktType.RecvRfPara -> {
            log("AlphaMessageProcess.process", "  rfPara: ${msgBody.para}")
            moduleStream.emit(currentModule.copy(rfPara = msgBody.para as MessageRecvRfPara))
          }

          RecvPktType.RecvFunctionPara -> {
            log("AlphaMessageProcess.process", "funcPara: ${msgBody.para}")
            moduleStream.emit(currentModule.copy(funcPara = msgBody.para as MessageRecvFunctionPara))
          }

          else -> TODO()
        }
      }

      SendPktType.SendUeInfo -> {
        val msgBody = msg.body as MessageSendUeInfo
        db.metricQueries.insert(
          Metric(
            id = id(),
            t = if (pack.epoch == 0L) Clock.System.now() else Instant.fromEpochMilliseconds(pack.epoch),
            ein = msgBody.ueImsi,
            latitude = pack.latitude,
            longitude = pack.longitude,
            altitude = pack.altitude,
            signalLevel = msgBody.ueDlPwr.slice(0 until msgBody.ueDlPwrNo).average().toInt(),
          ).saveable(),
        )
      }

      else ->
        log(
          "ignore message: ${msg.header.type}, bytes: ${msg.encode().fmtHex()}, \n" +
            "${msg.body}\n" +
            "with ${if (pack != MessagePack.Dummy) pack.encode().fmtHex() else "no pack"}",
        )
    }
  }
}
