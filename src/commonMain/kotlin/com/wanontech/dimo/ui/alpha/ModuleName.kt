package com.wanontech.dimo.ui.alpha

import androidx.compose.runtime.Composable
import com.wanontech.dimo.domain.Module

@Composable
expect fun ModuleName(
  module: Module.ModuleAlpha,
  updateModule: (Module) -> Unit,
)
