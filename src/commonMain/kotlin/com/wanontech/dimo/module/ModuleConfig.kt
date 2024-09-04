package com.wanontech.dimo.module

data class ModuleConfig(
  val adaptor: ModuleAdaptor,
  val mock: MockMode = MockMode.Disabled,
  val type: ModuleProvider = ModuleProvider.Unspecified,
) {
  companion object {
    val default = ModuleConfig(ModuleAdaptor.Idle, MockMode.Disabled, ModuleProvider.Unspecified)
  }
}
