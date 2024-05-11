package com.wanontech.dimo.module

import com.wanontech.dimo.EventManager
import com.wanontech.dimo.data.Database
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.AlphaMessageProcessor
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.beta.BetaMessageProcessor
import com.wanontech.dimo.module.beta.enb.MessageEnb
import com.wanontech.helper.log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

class DirectMessageProcessor(
  private val inStream: SharedFlow<MessageContent>,
  db: Database,
  em: EventManager,
  outStream: MutableSharedFlow<MessageContent>,
  moduleStream: MutableStateFlow<Module>,
  einStream: MutableStateFlow<Ein>,
  missionStream: StateFlow<Mission>,
) {
  private val betaProcessor = BetaMessageProcessor(db, em, outStream, moduleStream)
  private val alphaProcessor =
    AlphaMessageProcessor(db, em, outStream, moduleStream, einStream, missionStream)

  suspend fun start(): Nothing =
    coroutineScope {
      log("MessageProcess.start", "Initializing message processor")
      inStream.collect {
        when (it) {
          is MessageEnb -> betaProcessor.processBetaMessage(it)

          is MessageAlpha -> alphaProcessor.processMessage(it)

          else -> log("i don't know what it is!!! $it")
        }
      }
    }
}
