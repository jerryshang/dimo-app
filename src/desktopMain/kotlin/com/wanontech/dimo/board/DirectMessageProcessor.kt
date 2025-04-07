package com.wanontech.dimo.board

import com.wanontech.dimo.board.alpha.AlphaMessageProcessor
import com.wanontech.dimo.board.alpha.MessageAlpha
import com.wanontech.dimo.board.beta.BetaMessageProcessor
import com.wanontech.dimo.board.beta.enb.MessageEnb
import com.wanontech.dimo.board.gamma.GammaMessageProcessor
import com.wanontech.dimo.board.gamma.brd.BoardToTerminalMessage
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.helper.log
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableSharedFlow
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import org.koin.core.qualifier.named

class DirectMessageProcessor : KoinComponent {
  private val inStream: MutableSharedFlow<MessageContent> by inject(named("in"))
  private val betaProcessor = BetaMessageProcessor()

  private val alphaProcessor = AlphaMessageProcessor()
  private val gammaProcessor: GammaMessageProcessor by inject(named("gammaProcessor"))

  suspend fun start(): Nothing =
    coroutineScope {
      log("MessageProcess.start", "Initializing message processor")
      inStream.collect {
        when (it) {
          is MessageEnb -> betaProcessor.processBetaMessage(it)

          is MessageAlpha -> alphaProcessor.processMessage(it)

          is BoardToTerminalMessage -> gammaProcessor.processMessage(it)

          else -> log("i don't know what it is!!! $it")
        }
      }
    }
}
