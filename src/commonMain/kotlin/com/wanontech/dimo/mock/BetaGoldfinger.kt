package com.wanontech.dimo.mock

import com.wanontech.dimo.device.DataSender
import io.github.aakira.napier.Napier

object BetaGoldfinger : DataSender, Simulator {
  init {
    // TODO
  }

  override fun start() {
    Napier.v("BetaGoldfinger.start")
  }

  override fun stop() {
    Napier.v("BetaGoldfinger.stop")
  }

  override fun send(bytes: ByteArray) {
    TODO("Not yet implemented")
  }
}
