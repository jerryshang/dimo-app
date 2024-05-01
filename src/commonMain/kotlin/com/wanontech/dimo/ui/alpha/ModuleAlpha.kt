package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.alpha.duplexMode

@Composable
fun ModuleAlpha(
  module: Module.ModuleAlpha,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    ModuleName(module, updateModule)

    module.rfPara?.let {
      RfPara(duplexMode = module.duplexMode(), rfPara = it, enqueue = enqueue)
    }
    module.funcPara?.let {
      FuncPara(para = it, enqueue = enqueue)
    }
  }
}
