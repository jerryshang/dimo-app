package com.wanontech.dimo.module.alpha

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvHeartBeatCnf
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.module.alpha.enb.MessageSendHeartBeat
import com.wanontech.dimo.module.alpha.enb.MessageSendNowPara
import com.wanontech.dimo.module.alpha.enb.MessageSendReqCnf
import com.wanontech.helper.log
import fmtHex
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow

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
        val rfPara = currentModule.rfPara?.copy(rfEnable = msgBody.rfEnable)
        moduleStream.emit(currentModule.copy(rfPara = rfPara))

        outStream.emit(MessageAlpha(RecvPktType.RecvHeartBeatCnf, MessageRecvHeartBeatCnf()))
      }

      SendPktType.SendReqCnf -> {
        val msgBody = msg.body as MessageSendReqCnf
        if (msgBody.cnfType != RecvPktType.RecvHeartBeatCnf) {
          log("AlphaMessageProcessor.process", msg.toString())
        }
      }

      SendPktType.SendDevState -> {
        // TODO update module state
      }

      SendPktType.SendDlSniffer -> {
        // TODO ???
      }

      SendPktType.SendNowPara -> {
        log("AlphaMessageProcessor.process", "RecvNowPara: ${msg.encode().fmtHex()}")
        val msgBody = msg.body as MessageSendNowPara
        log("AlphaMessageProcessor.process", "${msgBody.nowType}")
        when (msgBody.nowType) {
          RecvPktType.RecvRfPara ->
            moduleStream.emit(currentModule.copy(rfPara = msgBody.para as MessageRecvRfPara))

          RecvPktType.RecvFunctionPara ->
            moduleStream.emit(currentModule.copy(funcPara = msgBody.para as MessageRecvFunctionPara))

          else -> TODO()
        }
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
