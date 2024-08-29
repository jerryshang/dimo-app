package com.wanontech.dimo.module

/**
 * Define the module data source
 */
data class ModuleConfig(
  val adaptor: ModuleAdaptor,
  val mode: ModuleMode,
) {
  companion object {
    val Default = ModuleConfig(ModuleAdaptor.Idle, ModuleMode.Unspecified)
  }
}
