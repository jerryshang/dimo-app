package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.ui.alpha.ModuleAlpha
import com.wanontech.dimo.ui.beta.ModuleBeta

@Composable
fun ModulePanel(
  module: Module,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
//  log("ModulePanel", "current module: $module")
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (module) {
      Module.ModuleDummy -> {
        Text("Waiting for module")
      }

      is Module.ModuleBeta -> ModuleBeta(module, enqueue)
      is Module.ModuleAlpha -> ModuleAlpha(module, updateModule, enqueue, postEvent)
      is Module.ModuleUnknown -> TODO()
    }
  }
}
