package com.wanontech.dimo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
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
import com.wanontech.dimo.domain.Ein
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.FunctionMode
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvUpdateImsiLib
import com.wanontech.dimo.module.beta.MeasUeCfg
import com.wanontech.dimo.module.beta.WorkMode
import com.wanontech.dimo.module.beta.lmt.MessageMeasUeCfg
import com.wanontech.helper.log
import compose.icons.TablerIcons
import compose.icons.tablericons.ChartArcs3
import compose.icons.tablericons.DeviceMobileVibration

@Composable
fun FunctionModePanel(
  module: Module,
  ein: Ein,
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
          if (module.funcPara?.controlMode == MessageRecvFunctionPara.ControlMode.Default) {
            FunctionMode.Tracking
          } else {
            FunctionMode.Capturing
          }

        else -> FunctionMode.Unknown
      }
    }
  var checked by remember(ein) {
    mutableStateOf(ein.measure > 0 || functionMode == FunctionMode.Tracking)
  }
  Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
    val showDialog = remember { MutableTransitionState(false) }
    AnimatedVisibility(showDialog) {
      TrackingTargetDialog(
        targetEin = ein.ein,
        updateTrackingTarget = updateEin,
        action = {
          log("AppViewModel.updateEin", "ein: $ein")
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
            }
            enqueue(
              MessageAlpha(RecvPktType.RecvUpdateImsiLib, MessageRecvUpdateImsiLib(listOf(ein.ein))),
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
      enabled = module.type != ModuleType.DUMMY,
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
                  para.copy(
                    controlRange = MessageRecvFunctionPara.ControlRange.Blacklist,
                    controlMode = MessageRecvFunctionPara.ControlMode.Repeatedly,
                  ),
                ),
              )
            }
          }
        }
        checked = it
      },
      thumbContent = {
        if (checked) {
          if (ein.measure < 0) {
            Icon(
              imageVector = TablerIcons.DeviceMobileVibration,
              contentDescription = null,
            )
          } else {
            Text(
              text = ein.measure.toString(),
              modifier = Modifier.background(color = Color.Unspecified, shape = CircleShape),
              style = MaterialTheme.typography.bodySmall,
            )
          }
        } else {
          Icon(
            imageVector = TablerIcons.ChartArcs3,
            contentDescription = null,
//              modifier = Modifier.size(SwitchDefaults.IconSize),
          )
        }
      },
      modifier = Modifier.padding(horizontal = 4.dp),
    )
    if (ein == Ein.Nil || !checked) {
      Text(text = "", Modifier.requiredWidth(160.dp))
    } else {
      Text(
        text = ein.ein,
        modifier = Modifier.requiredWidth(160.dp).padding(4.dp),
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.Monospace,
      )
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
          .padding(vertical = 8.dp),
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
