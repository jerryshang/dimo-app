package com.wanontech.dimo.ui.beta

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.EIN_EMPTY
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvUpdateImsiLib
import com.wanontech.dimo.module.beta.MeasUeCfg
import com.wanontech.dimo.module.beta.WorkMode
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import com.wanontech.dimo.ui.FormDialog
import com.wanontech.helper.log
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.Bullseye

@Composable
fun FunctionModePanel(
  module: Module,
  ein: String,
  updateEin: (String) -> Unit,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val functionMode =
    remember {
      when (module) {
        is Module.ModuleBeta ->
          if (module.workMode == WorkMode.Tracking) {
            FunctionMode.Tracking
          } else {
            FunctionMode.Capturing
          }

        is Module.ModuleAlpha ->
          if (module.funcPara?.controlMode == MessageRecvFunctionPara.ControlMode.Positioning) {
            FunctionMode.Tracking
          } else {
            FunctionMode.Capturing
          }

        else -> FunctionMode.Unknown
      }
    }
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    var checked by remember { mutableStateOf(functionMode == FunctionMode.Tracking) }
    val showDialog = remember { MutableTransitionState(false) }
    AnimatedVisibility(showDialog) {
      TrackingTargetDialog(
        targetEin = ein,
        updateTrackingTarget = updateEin,
        action = {
          log("AppViewModel.updateEin", "ein: $ein")
          if (module is Module.ModuleBeta) {
            enqueue(MessageMeasUeCfg(MeasUeCfg(ein)))
          } else if (module is Module.ModuleAlpha) {
            module.funcPara?.let { para ->
              enqueue(
                MessageAlpha(
                  RecvPktType.RecvFunctionPara,
                  para.copy(controlMode = MessageRecvFunctionPara.ControlMode.Positioning),
                ),
              )
            }
//            enqueue(
//              MessageAlpha(
//                RecvPktType.RecvUpdateImsiList,
//                MessageRecvUpdateImsiList(listOf(ein)),
//              ),
//            )
            enqueue(
              MessageAlpha(RecvPktType.RecvUpdateImsiLib, MessageRecvUpdateImsiLib(listOf(ein))),
            )
          }
        },
        cancel = { checked = false },
        toggleDialog = {
          showDialog.targetState = false
        },
      )
    }

    Switch(
      checked = checked,
      onCheckedChange = {
        if (it) {
          showDialog.targetState = true
        } else {
          // change the mode back
          if (module is Module.ModuleBeta) {
            enqueue(MessageMeasUeCfg(MeasUeCfg.Repeatedly))
          } else if (module is Module.ModuleAlpha) {
            module.funcPara?.let { para ->
              enqueue(
                MessageAlpha(
                  RecvPktType.RecvFunctionPara,
                  para.copy(controlMode = MessageRecvFunctionPara.ControlMode.Repeatedly),
                ),
              )
            }
          }
        }
        checked = it
      },
      thumbContent =
        if (checked) {
          {
            Icon(
              imageVector = FontAwesomeIcons.Solid.Bullseye,
              contentDescription = null,
              modifier = Modifier.size(SwitchDefaults.IconSize),
            )
          }
        } else {
          null
        },
    )
    Spacer(Modifier.width(6.dp))
    if (ein == EIN_EMPTY || !checked) {
      Text(text = "no target", Modifier.requiredWidth(160.dp))
    } else {
      Text(text = ein, Modifier.requiredWidth(160.dp))
    }
  }
}

@Composable
fun TrackingTargetDialog(
  targetEin: String,
  updateTrackingTarget: (String) -> Unit,
  action: (String) -> Unit,
  cancel: () -> Unit,
  modifier: Modifier = Modifier,
  toggleDialog: (Boolean) -> Unit = {},
) {
  FormDialog(
    "Tracking",
    targetEin,
    toggle = toggleDialog,
    action = action,
    cancel = cancel,
    modifier = modifier,
  ) { _, _ ->
    Row(
      modifier =
        Modifier.fillMaxWidth()
          .padding(vertical = 8.dp)
          .semantics { contentDescription = "imsi" },
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
//              text = stringResource(R.string.label_records_criteria_imsi),
        text = "IMSI",
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleMedium,
      )
      TextField(
        modifier = Modifier.weight(1.0f),
        placeholder = {
        },
        value = targetEin,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        onValueChange = updateTrackingTarget,
        singleLine = true,
      )
    }
  }
}
