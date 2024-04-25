package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.helper.log

@Composable
fun ModuleAlpha(
  module: Module.ModuleAlpha,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
//  var moduleType by remember { mutableStateOf(module.type) }
//  log("ModuleAlpha", "moduleType: $moduleType")
  Row(
    horizontalArrangement = Arrangement.Center,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    listOf(ModuleType.TDD, ModuleType.FDD).forEach {
      RadioButton(selected = module.type == it, onClick = {
//        moduleType = it
        updateModule(module.copy(type = it))
        enqueue(
          MessageAlpha(
            RecvPktType.RecvNowPara,
            MessageRecvNowPara(nowType = RecvPktType.RecvRfPara),
          ),
        )

        enqueue(
          MessageAlpha(
            RecvPktType.RecvNowPara,
            MessageRecvNowPara(nowType = RecvPktType.RecvFunctionPara),
          ),
        )
      })
      Text(text = it.name)
    }
    module.rfPara?.let {
      log("ModuleAlpha", "rf para has value")
      RfPara(it)
    }
  }
}
