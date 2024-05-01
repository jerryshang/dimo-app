package com.wanontech.dimo.ui.alpha

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.domain.Module

@Composable
actual fun ModuleName(
  module: Module.ModuleAlpha,
  updateModule: (Module) -> Unit,
) {
//  listOf(ModuleType.TDD, ModuleType.FDD).forEach {
//    RadioButton(selected = module.type == it, onClick = {
//      updateModule(module.copy(type = it))
//    })
//    Text(text = it.name)
//  }
  Text(text = module.type.name, color = Color.Blue)
}
