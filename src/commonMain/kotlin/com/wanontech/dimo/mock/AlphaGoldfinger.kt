package com.wanontech.dimo.mock

import com.wanontech.dimo.device.DataSender
import com.wanontech.dimo.module.BoardType
import io.github.aakira.napier.Napier

class AlphaGoldfinger(
  private val mode: BoardType,
) : DataSender,
  Simulator {
  init {
    // TODO
  }

  override fun start() {
    Napier.v("AlphaGoldfinger.start, mode: $mode")
  }

  override fun stop() {
    Napier.v("AlphaGoldfinger.stop")
  }

  override fun send(bytes: ByteArray) {
    TODO("Not yet implemented")
  }
}
