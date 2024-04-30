package com.wanontech.dimo.module

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.alpha.AlphaMessageProcessor
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.initMessages
import com.wanontech.dimo.module.beta.BetaMessageProcessor
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.helper.log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.scan
import kotlinx.coroutines.launch

class MessageProcessor(
  db: Database,
  em: EventManager,
  private val inStream: SharedFlow<MessageContent>,
  val outStream: MutableSharedFlow<MessageContent>,
  val moduleStream: MutableStateFlow<Module>,
) {
  private val betaProcessor = BetaMessageProcessor(db, em, outStream, moduleStream)
  private val alphaProcessor = AlphaMessageProcessor(db, em, outStream, moduleStream)

  suspend fun start(): Nothing =
    coroutineScope {
      log("MessageProcess.start", "Initializing message processor")
      launch {
        log("MessageProcessor.start", "Handling module changing")
        moduleStream.scan<Module, Module>(Module.ModuleDummy) { previous, current ->
          if (previous == Module.ModuleDummy && current.type == ModuleType.Alpha) {
            log("MessageProcessor.start", "Send init messages when module changed to alpha")
            initMessages.forEach { outStream.emit(it) }
          }
          current
        }.collect {}
      }
      inStream.collect {
        when (it) {
          is MessageEnb -> betaProcessor.processBetaMessage(it)

          is MessageAlpha -> alphaProcessor.processMessage(it)

          else -> log("i don't know what it is!!! $it")
        }
      }
    }
}
