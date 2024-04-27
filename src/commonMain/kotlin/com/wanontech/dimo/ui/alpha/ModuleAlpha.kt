package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.SyncMode
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvStartRf
import com.wanontech.dimo.module.alpha.ap.MessageRecvWorkModeConfig
import com.wanontech.dimo.module.alpha.duplexMode
import com.wanontech.helper.log
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.Circle
import compose.icons.fontawesomeicons.solid.MehBlank
import compose.icons.fontawesomeicons.solid.MehRollingEyes

@Composable
fun ModuleAlpha(
  module: Module.ModuleAlpha,
  updateModule: (Module) -> Unit,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  log("ModuleAlpha", "module: $module")
  Row(
    horizontalArrangement = Arrangement.End,
    verticalAlignment = Alignment.CenterVertically,
    modifier = modifier,
  ) {
    listOf(ModuleType.TDD, ModuleType.FDD).forEach {
      RadioButton(selected = module.type == it, onClick = {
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
    Icon(
      imageVector = FontAwesomeIcons.Solid.Circle,
      "running state",
      modifier = Modifier.size(24.dp),
      tint = if (module.rfPara?.rfEnable == true) Color.Green else Color.DarkGray,
    )
    module.rfPara?.let {
      RfPara(duplexMode = module.duplexMode(), para = it, enqueue = enqueue)
    }
    module.funcPara?.let {
      FuncPara(para = it, enqueue = enqueue)
    }
    IconButton({
      enqueue(MessageAlpha(RecvPktType.RecvWorkModeConfig, MessageRecvWorkModeConfig(syncMode = SyncMode.Free)))
    }) {
      Icon(
        imageVector = FontAwesomeIcons.Solid.MehRollingEyes,
        "fetch settings",
        modifier = Modifier.size(24.dp),
      )
    }
    IconButton({
      enqueue(MessageAlpha(RecvPktType.RecvStartRf, MessageRecvStartRf(rfEnable = true)))
    }) {
      Icon(
        imageVector = FontAwesomeIcons.Solid.MehBlank,
        "enable rf",
        modifier = Modifier.size(24.dp),
      )
    }
  }
}
