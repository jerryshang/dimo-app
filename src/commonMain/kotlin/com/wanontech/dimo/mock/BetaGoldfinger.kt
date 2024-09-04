package com.wanontech.dimo.mock

import com.wanontech.dimo.device.DataSender

object BetaGoldfinger : DataSender, Simulator {
  init {
    // TODO
  }

  override fun start() {
  }

  override fun stop() {
    TODO("Not yet implemented")
  }

  override fun send(bytes: ByteArray) {
    TODO("Not yet implemented")
  }
}
