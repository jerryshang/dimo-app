package com.wanontech.dimo.board

enum class MockMode {
  Disabled,
  Demonstration,
  Goldfinger,
  ;

  companion object {
    fun of(name: String?) = MockMode.entries.firstOrNull { it.name == name } ?: Disabled
  }
}
