package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.alpha.updateAlphaTargets
import com.wanontech.dimo.module.beta.updateBetaTargets
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.enum_function_mode_capture
import com.wanontech.dimo.resources.enum_function_mode_detect
import com.wanontech.dimo.resources.prompt_trigger_capturing
import com.wanontech.helper.log
import org.jetbrains.compose.resources.stringResource

@Composable
fun FunctionModeSwitch(
  prefs: UserPreferences,
  module: Module,
  detecting: Boolean,
  toggleDetecting: (Boolean) -> Unit,
  updateModalState: (ModalState) -> Unit,
  deactivateTargets: () -> Unit,
  enqueue: (MessageContent) -> Unit,
  postEvent: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prompt = stringResource(Res.string.prompt_trigger_capturing)
  Switch(
    enabled = prefs.internal.mockModuleType != ModuleType.Unspecified || module.type != ModuleType.DUMMY,
    checked = detecting,
    onCheckedChange = {
      if (it) {
        updateModalState(ModalState.Targets)
      } else {
        deactivateTargets()
        when (module) {
          is Module.ModuleBeta -> {
            updateBetaTargets(listOf(), enqueue)
          }

          is Module.ModuleAlpha -> {
            updateAlphaTargets(listOf(), module.funcPara, enqueue)
          }

          else -> {
            log("FunctionModeSwitch", "no module, ignore targets change")
          }
        }
        toggleDetecting(false)
        postEvent(prompt)
      }
    },
    modifier = modifier.padding(horizontal = 4.dp),
    colors =
      SwitchDefaults.colors(
        checkedThumbColor = MaterialTheme.colorScheme.tertiary,
        checkedTrackColor = MaterialTheme.colorScheme.tertiaryContainer,
        uncheckedThumbColor = MaterialTheme.colorScheme.primary,
        uncheckedTrackColor = MaterialTheme.colorScheme.primaryContainer,
        uncheckedBorderColor = MaterialTheme.colorScheme.primaryContainer,
      ),
  )

  Text(
    text =
      if (detecting) {
        stringResource(Res.string.enum_function_mode_detect)
      } else {
        stringResource(Res.string.enum_function_mode_capture)
      },
    color = MaterialTheme.colorScheme.onSurface,
  )
}
