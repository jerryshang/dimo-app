package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvUpdateImsiLib
import com.wanontech.dimo.module.beta.MeasUeCfg
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import com.wanontech.dimo.ui.FormDialog
import compose.icons.TablerIcons
import compose.icons.tablericons.Trash
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun MetricsActionsSection(
  module: Module,
  ein: Ein,
  updateEin: (String) -> Unit,
  enqueue: (MessageContent) -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  postEvent: (String) -> Unit,
  prefs: UserPreferences,
  clearMetrics: () -> Unit,
  tracking: Boolean,
  toggleTracking: (Boolean) -> Unit,
  capturing: Boolean,
  toggleCapturing: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
) {
  var currentEin by remember(modalState, ein) {
    mutableStateOf(if (modalState is ModalState.Targets) modalState.ein else ein.ein)
  }

  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    Switch(
      enabled = prefs.mock.enabled || module.type != ModuleType.DUMMY,
      checked = tracking,
      onCheckedChange = {
        if (it) {
          updateModalState(ModalState.Targets(ein.ein))
        } else {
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
          updateEin("")
          toggleTracking(false)
        }
      },
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    Text(
      text =
        if (tracking) {
          stringResource(MR.strings.enum_function_mode_tracking)
        } else {
          stringResource(
            MR.strings.enum_function_mode_capturing,
          )
        },
    )
    Spacer(modifier = Modifier.weight(1.0f))

    IconButton(onClick = clearMetrics) {
      Icon(
        imageVector = TablerIcons.Trash,
        contentDescription = null,
        modifier = Modifier.size(24.dp),
      )
    }

//    IconButton(onClick = { toggleCapturing(!capturing) }) {
//      Icon(
//        imageVector = if (capturing) TablerIcons.Eye else TablerIcons.EyeOff,
//        contentDescription = null,
//        modifier = Modifier.size(24.dp),
//      )
//    }
  }

  var showDialog by remember(modalState) { mutableStateOf(modalState is ModalState.Targets) }
  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(MR.strings.title_dialog_targets),
      initial = ein.ein,
      action = {
        showDialog = false

        if (module is Module.ModuleBeta) {
          postEvent("beta:: Update blacklist $currentEin")
          enqueue(MessageMeasUeCfg(MeasUeCfg(currentEin)))
        } else if (module is Module.ModuleAlpha) {
          module.funcPara?.let { para ->
            enqueue(
              MessageAlpha(
                RecvPktType.RecvFunctionPara,
                para.copy(
                  controlRange = MessageRecvFunctionPara.ControlRange.Blacklist,
                  controlMode = MessageRecvFunctionPara.ControlMode.Default,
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
          postEvent("Update imsi to: $currentEin")
          enqueue(
            MessageAlpha(
              RecvPktType.RecvUpdateImsiLib,
              MessageRecvUpdateImsiLib(listOf(currentEin)),
            ),
          )
        }

        updateEin(currentEin)
      },
      cancel = {
        showDialog = false
        updateModalState(ModalState.None)
      },
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(MR.strings.label_imsi),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          modifier = Modifier.weight(1.0f),
          placeholder = {},
          value = currentEin,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          onValueChange = { currentEin = it },
          singleLine = true,
        )
      }
    }
  }
}
