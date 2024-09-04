package com.wanontech.dimo.mock

import io.github.aakira.napier.Napier

object NilSimulator : Simulator {
  override fun start() {
    Napier.v("NilSimulator.start")
  }

  override fun stop() {
    Napier.v("NilSimulator.stop")
  }
}
