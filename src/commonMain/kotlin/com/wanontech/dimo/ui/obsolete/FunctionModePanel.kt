package com.wanontech.dimo.ui.obsolete

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvNowPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvUpdateImsiLib
import com.wanontech.dimo.module.beta.MeasUeCfg
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import com.wanontech.dimo.ui.FormDialog
import compose.icons.TablerIcons
import compose.icons.tablericons.ChartArcs3
import compose.icons.tablericons.DeviceMobileVibration
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun FunctionModePanel(
  module: Module,
  ein: Ein,
  updateEin: (String) -> Unit,
  lastSignal: Int,
  enqueue: (MessageContent) -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  postEvent: (String) -> Unit,
  prefs: UserPreferences,
  modifier: Modifier = Modifier,
) {
  var enabled by remember(ein, module) {
    mutableStateOf(
      (lastSignal > 0 || ein.ein.isNotEmpty()) ||
        module.functionMode == FunctionMode.Tracking,
    )
  }
  var currentEin by remember(modalState, ein) {
    mutableStateOf(if (modalState is ModalState.Targets) modalState.ein else ein.ein)
  }

  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    Switch(
      enabled = prefs.mock.enabled || module.type != ModuleType.DUMMY,
      checked = enabled,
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
          enabled = false
        }
      },
      thumbContent = {
        if (enabled) {
          if (lastSignal < 0) {
            Icon(imageVector = TablerIcons.DeviceMobileVibration, contentDescription = null)
          } else {
            Text(
              text = lastSignal.toString(),
              modifier = Modifier.background(color = Color.Unspecified, shape = CircleShape),
              style = MaterialTheme.typography.bodySmall,
            )
          }
        } else {
          Icon(imageVector = TablerIcons.ChartArcs3, contentDescription = null)
        }
      },
      modifier = Modifier.padding(horizontal = 4.dp),
    )

    Text(
      text = ein.ein,
      modifier = Modifier.requiredWidth(160.dp).padding(4.dp),
      style = MaterialTheme.typography.titleMedium,
      fontFamily = FontFamily.Monospace,
    )
  }

  var showDialog by remember(modalState) { mutableStateOf(modalState is ModalState.Targets) }
  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(MR.strings.title_dialog_targets),
      initial = ein.ein,
      action = {
        showDialog = false

        if (module is Module.ModuleBeta) {
          enqueue(MessageMeasUeCfg(MeasUeCfg(ein.ein)))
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
