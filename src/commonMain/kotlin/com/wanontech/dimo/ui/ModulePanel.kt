package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.ui.alpha.ModuleAlpha
import com.wanontech.dimo.ui.beta.ModuleBeta
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun ModulePanel(
  module: Module,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  debug: Boolean,
  disableDebug: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (module) {
      Module.ModuleDummy -> {
        Text(
          text = stringResource(MR.strings.prompt_no_module),
          color = Color.LightGray,
          modifier = Modifier.width(120.dp),
        )
      }

      is Module.ModuleBeta -> ModuleBeta(module, enqueue)
      is Module.ModuleAlpha ->
        ModuleAlpha(
          module,
          updateModule,
          enqueue,
          postEvent,
          debug,
          disableDebug,
        )

      is Module.ModuleUnknown -> TODO()
    }
  }
}
