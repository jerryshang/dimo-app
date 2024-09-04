package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.module.MockMode
import com.wanontech.dimo.module.ModuleProvider
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_engineering
import com.wanontech.dimo.resources.label_prefs_engineering_enabled
import com.wanontech.dimo.resources.label_prefs_floating_enabled
import com.wanontech.dimo.resources.label_prefs_mock_mode
import com.wanontech.dimo.resources.label_prefs_simulation
import com.wanontech.dimo.resources.prompt_prefs_engineering_enabled
import com.wanontech.dimo.resources.prompt_prefs_floating_enabled
import com.wanontech.dimo.resources.prompt_prefs_mock_mode
import com.wanontech.dimo.resources.prompt_prefs_simulation
import com.wanontech.dimo.ui.LocalModuleConfig
import com.wanontech.dimo.ui.LocalUnlimit
import com.wanontech.dimo.ui.LocalUpdateModuleConfig
import com.wanontech.dimo.ui.theme.spacing02
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import java.util.concurrent.atomic.AtomicInteger

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EngineeringPrefsEdit(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val threshold = 7
  val timeWindow = 2000L
  val clickCounter = remember { AtomicInteger(0) }
  val coroutineScope = rememberCoroutineScope()
  val job = remember { mutableStateOf<Job?>(null) }
  val unlimit = LocalUnlimit.current

  val moduleConfig = LocalModuleConfig.current
  val updateModuleConfig = LocalUpdateModuleConfig.current

  Column(
    modifier = modifier.semantics { contentDescription = "engineering" },
    verticalArrangement = Arrangement.spacedBy(spacing02),
  ) {
    PrefsSectionHeader(text = stringResource(Res.string.label_prefs_engineering))

    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(
          text = stringResource(Res.string.label_prefs_engineering_enabled),
          modifier =
            Modifier
              .clickable(
                interactionSource = MutableInteractionSource(),
                indication = null,
              ) {
                val count = clickCounter.incrementAndGet()

                job.value?.cancel()

                job.value =
                  coroutineScope.launch {
                    delay(timeWindow)
                    clickCounter.set(0)
                  }

                if (count >= threshold) {
                  unlimit()
                  clickCounter.set(0)
                  job.value?.cancel()
                }
              },
        )
        Switch(
          checked = prefs.engineering.engineeringEnabled,
          onCheckedChange = {
            updatePrefs(prefs.copy(engineering = prefs.engineering.copy(engineeringEnabled = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
      PrefPrompt(text = stringResource(Res.string.prompt_prefs_engineering_enabled))
    }

    Row(
      modifier = Modifier.fillMaxWidth().semantics { contentDescription = "mock mode" },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      PrefLabel(text = stringResource(Res.string.label_prefs_mock_mode))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
        MockMode.entries.forEachIndexed { index, item ->
          SegmentedButton(
            selected = moduleConfig.mock == item,
            onClick = { updateModuleConfig(moduleConfig.copy(mock = item)) },
            shape =
              SegmentedButtonDefaults.itemShape(
                index = index,
                count = MockMode.entries.size,
                baseShape = RoundedCornerShape(size = spacing02),
              ),
            modifier = Modifier.width(100.dp),
          ) {
            Text(text = stringResource(item.stringRes()))
          }
        }
      }
    }
    PrefPrompt(text = stringResource(Res.string.prompt_prefs_mock_mode))
  }

  Column {
    Row(
      modifier = Modifier.fillMaxWidth().semantics { contentDescription = "module mode" },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      PrefLabel(text = stringResource(Res.string.label_prefs_simulation))

      SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
        ModuleProvider.mockable.forEachIndexed { index, item ->
          SegmentedButton(
            enabled = moduleConfig.mock != MockMode.Disabled,
            selected = prefs.engineering.moduleProvider == item,
            onClick = {
              updatePrefs(prefs.copy(engineering = prefs.engineering.copy(moduleProvider = item)))
            },
            shape =
              SegmentedButtonDefaults.itemShape(
                index = index,
                count = ModuleType.selectableForMock.size,
                baseShape = RoundedCornerShape(size = spacing02),
              ),
            modifier = Modifier.width(100.dp),
          ) {
            Text(text = stringResource(item.stringRes()))
          }
        }
      }
    }
    PrefPrompt(text = stringResource(Res.string.prompt_prefs_simulation))
  }

  Column {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      PrefLabel(
        text = stringResource(Res.string.label_prefs_floating_enabled),
      )
      Switch(
        checked = prefs.engineering.floatingEnabled,
        onCheckedChange = {
          updatePrefs(prefs.copy(engineering = prefs.engineering.copy(floatingEnabled = it)))
        },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
    }
    PrefPrompt(text = stringResource(Res.string.prompt_prefs_floating_enabled))
  }
}
