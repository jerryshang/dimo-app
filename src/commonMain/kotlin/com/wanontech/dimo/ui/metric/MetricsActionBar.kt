package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.beta.MeasUeCfg
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun MetricsActionBar(
  module: Module,
  enqueue: (MessageContent) -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  postEvent: (String) -> Unit,
  prefs: UserPreferences,
  detecting: Boolean,
  toggleDetecting: (Boolean) -> Unit,
  capturing: Boolean,
  toggleCapturing: (Boolean) -> Unit,
  targets: List<Target>,
  saveTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  deactivateTargets: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    Switch(
      enabled = prefs.mock.enabled || module.type != ModuleType.DUMMY,
      checked = detecting,
      onCheckedChange = {
        if (it) {
          updateModalState(ModalState.Targets)
        } else {
          deactivateTargets()
          if (module is Module.ModuleBeta) {
            enqueue(MessageMeasUeCfg(MeasUeCfg.Repeatedly))
          } else if (module is Module.ModuleAlpha) {
            module.funcPara?.let { para ->
              postEvent("Switch to capturing mode")
              enqueue(
                MessageAlpha(
                  RecvPktType.RecvFunctionPara,
                  para.copy(
                    controlRange = MessageRecvFunctionPara.ControlRange.Blacklist,
                    controlMode = MessageRecvFunctionPara.ControlMode.Repeatedly,
                  ),
                ),
              )
              enqueue(
                MessageAlpha(
                  RecvPktType.RecvNowPara,
                  MessageRecvNowPara(nowType = RecvPktType.RecvFunctionPara),
                ),
              )
            }
          }
          toggleDetecting(false)
        }
      },
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    Text(
      text =
        if (detecting) {
          stringResource(MR.strings.enum_function_mode_detect)
        } else {
          stringResource(MR.strings.enum_function_mode_capture)
        },
    )
    Spacer(modifier = Modifier.weight(1.0f))

    TargetsInvoker(
      module = module,
      enqueue = enqueue,
      postEvent = postEvent,
      targets = targets,
      updateTarget = saveTarget,
      deleteTarget = deleteTarget,
      modalState = modalState,
      updateModalState = updateModalState,
    )
  }
}
