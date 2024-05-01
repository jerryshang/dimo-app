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
  Text(text = module.type.name, color = Color.Blue)
}
