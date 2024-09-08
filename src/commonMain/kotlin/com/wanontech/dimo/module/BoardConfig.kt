package com.wanontech.dimo.module

data class BoardConfig(
  val adaptor: BoardAdaptor,
  val mockMode: MockMode = MockMode.Disabled,
  val boardType: BoardType = BoardType.Unspecified,
) {
  companion object {
    val default = BoardConfig(BoardAdaptor.Idle, MockMode.Disabled, BoardType.Unspecified)
  }
}
