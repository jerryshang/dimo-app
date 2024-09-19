package com.wanontech.dimo.board

import com.wanontech.dimo.domain.MountableType

data class BoardConfig(
  val adaptor: BoardAdaptor,
  val mockMode: MockMode = MockMode.Disabled,
  val mountableType: MountableType = MountableType.Unspecified,
) {
  companion object {
    val default = BoardConfig(BoardAdaptor.Idle, MockMode.Disabled, MountableType.Unspecified)
  }
}
