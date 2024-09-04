package com.wanontech.dimo.mock

import com.wanontech.dimo.device.DataSender
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BetaDemonstrator(
  private val legacyMock: LegacyMock,
) : DataSender,
  Simulator {
  private var job: Job? = null

  override fun start() {
    Napier.v("BetaDemonstrator.start")
    job = CoroutineScope(SupervisorJob()).launch { legacyMock.start("beta") }
  }

  override fun stop() {
    Napier.v("BetaDemonstrator.stop")
    legacyMock.stop()
    job?.cancel()
  }

  override fun send(bytes: ByteArray) {
    TODO("Not yet implemented")
  }
}
