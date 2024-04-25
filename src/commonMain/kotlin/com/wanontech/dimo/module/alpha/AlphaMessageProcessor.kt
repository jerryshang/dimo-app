package com.wanontech.dimo.module.alpha

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.MessagePack
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.ap.MessageRecvHeartBeatCnf
import com.wanontech.dimo.module.alpha.enb.MessageSendHeartBeat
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
    when (msg.header.type) {
      // periodic heatbeat
      SendPktType.SendHeartBeat -> {
        val msgBody = msg.body as MessageSendHeartBeat
        val lastModule = moduleStream.value
        moduleStream.emit(
          Module.ModuleFdd("", msgBody.rfEnable),
        )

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
        // TODO update what?
        log("AlphaMessageProcessor.process", "RecvNowPara: ${msg.encode().fmtHex()}")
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
