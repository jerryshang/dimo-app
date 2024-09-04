package com.wanontech.dimo.mock

import com.wanontech.dimo.device.DataSender
import com.wanontech.dimo.module.ModuleProvider
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AlphaDemonstrator(
  private val mode: ModuleProvider,
  private val legacyMock: LegacyMock,
) : DataSender,
  Simulator {
  private var job: Job? = null

  override fun start() {
    Napier.v("AlphaDemonstrator.start")
    job = CoroutineScope(SupervisorJob()).launch { legacyMock.start(mode.name) }
  }

  override fun stop() {
    Napier.v("AlphaDemonstrator.stop")
    legacyMock.stop()
    job?.cancel()
  }

  override fun send(bytes: ByteArray) {
    TODO("Not yet implemented")
  }
}
