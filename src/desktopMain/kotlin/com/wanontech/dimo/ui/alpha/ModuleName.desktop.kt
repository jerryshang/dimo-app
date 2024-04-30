package com.wanontech.dimo.ui.alpha

import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType

@Composable
actual fun ModuleName(
  module: Module.ModuleAlpha,
  updateModule: (Module) -> Unit,
) {
  listOf(ModuleType.TDD, ModuleType.FDD).forEach {
    RadioButton(selected = module.type == it, onClick = {
      updateModule(module.copy(type = it))
    })
    Text(text = it.name)
  }
}
