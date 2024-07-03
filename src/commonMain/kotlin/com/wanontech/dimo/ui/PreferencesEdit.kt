package com.wanontech.dimo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.buildInfo
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.desc_prefs
import com.wanontech.dimo.resources.event_switch_mock_module
import com.wanontech.dimo.resources.label_prefs_build
import com.wanontech.dimo.resources.label_prefs_data
import com.wanontech.dimo.resources.label_prefs_data_auto_mission
import com.wanontech.dimo.resources.label_prefs_data_auto_vacuum
import com.wanontech.dimo.resources.label_prefs_data_cloud
import com.wanontech.dimo.resources.label_prefs_data_cloud_api
import com.wanontech.dimo.resources.label_prefs_data_cloud_token
import com.wanontech.dimo.resources.label_prefs_enable_engineering
import com.wanontech.dimo.resources.label_prefs_enable_estimate
import com.wanontech.dimo.resources.label_prefs_enable_mock
import com.wanontech.dimo.resources.label_prefs_enable_new_ui
import com.wanontech.dimo.resources.label_prefs_experimental
import com.wanontech.dimo.resources.label_prefs_general
import com.wanontech.dimo.resources.label_prefs_module
import com.wanontech.dimo.resources.label_prefs_module_auto_tracking_targets
import com.wanontech.dimo.resources.label_prefs_payload_position
import com.wanontech.dimo.resources.label_prefs_theme
import com.wanontech.dimo.resources.label_prefs_vibration
import com.wanontech.dimo.resources.prompt_prefs_data_auto_mission
import com.wanontech.dimo.resources.prompt_prefs_data_auto_vacuum
import com.wanontech.dimo.resources.prompt_prefs_data_cloud
import com.wanontech.dimo.resources.prompt_prefs_enable_engineering
import com.wanontech.dimo.resources.prompt_prefs_enable_estimate
import com.wanontech.dimo.resources.prompt_prefs_module_auto_tracking_targets
import com.wanontech.dimo.resources.prompt_prefs_vibration
import com.wanontech.dimo.resources.title_dialog_prefs
import com.wanontech.dimo.ui.components.FormDialog
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.device.stringRes
import compose.icons.TablerIcons
import compose.icons.tablericons.Checks
import compose.icons.tablericons.Settings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import java.util.concurrent.atomic.AtomicInteger

@Composable
fun PreferencesEdit(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  postEvent: (Event.Type, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton(
    onClick = { showDialog.targetState = true },
    modifier = modifier,
  ) {
    Icon(
      imageVector = TablerIcons.Settings,
      contentDescription = stringResource(Res.string.desc_prefs),
      modifier = Modifier.size(24.dp),
      tint = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }

  AnimatedVisibility(showDialog) {
    PreferencesDialog(
      hideDialog = { showDialog.targetState = false },
      prefs = prefs,
      updatePrefs = updatePrefs,
      postEvent = postEvent,
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesDialog(
  hideDialog: () -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  postEvent: (Event.Type, String) -> Unit,
) {
  val threshold = 5
  val timeWindow = 2000L
  val clickCounter = remember { AtomicInteger(0) }
  val coroutineScope = rememberCoroutineScope()
  val job = remember { mutableStateOf<Job?>(null) }

  val (cloudApi, setCloudApi) = remember(prefs.data.cloudApi) { mutableStateOf(prefs.data.cloudApi) }

  FormDialog(
    title = stringResource(Res.string.title_dialog_prefs),
    initial = prefs,
    action = {},
    cancel = {
      hideDialog()
      setCloudApi(prefs.data.cloudApi)
    },
    modifier = Modifier,
    instantly = true,
  ) {
    // common info
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_build),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Text(
        text = buildInfo(),
        modifier =
          Modifier
            .padding(horizontal = 8.dp)
            .clickable(enabled = !prefs.experimental.enableEngineering) {
              val count = clickCounter.incrementAndGet()

              job.value?.cancel()

              job.value =
                coroutineScope.launch {
                  delay(timeWindow)
                  clickCounter.set(0)
                }

              if (count >= threshold) {
                updatePrefs(prefs.copy(experimental = prefs.experimental.copy(enableEngineering = true)))
                clickCounter.set(0)
                job.value?.cancel()
              }
            },
        style = MaterialTheme.typography.labelSmall,
      )
    }

    // general
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(vertical = 16.dp)
          .semantics { contentDescription = "general settings" },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_general),
        style = MaterialTheme.typography.titleMedium,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(Res.string.label_prefs_theme),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
        UserPreferences.ThemeMode.entries.forEachIndexed { index, selected ->
          SegmentedButton(
            selected = prefs.general.themeMode == selected,
            onClick = { updatePrefs(prefs.copy(general = prefs.general.copy(themeMode = selected))) },
            shape =
              SegmentedButtonDefaults.itemShape(
                index = index,
                count = UserPreferences.ThemeMode.entries.size,
              ),
          ) {
            Text(text = stringResource(selected.stringRes()))
          }
        }
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(Res.string.label_prefs_payload_position),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
        PayloadPosition.entries.forEachIndexed { index, selected ->
          SegmentedButton(
            selected = prefs.module.payloadPosition == selected,
            onClick = { updatePrefs(prefs.copy(module = prefs.module.copy(payloadPosition = selected))) },
            shape =
              SegmentedButtonDefaults.itemShape(
                index = index,
                count = PayloadPosition.entries.size,
              ),
          ) {
            Text(text = stringResource(selected.stringRes()))
          }
        }
      }
    }

    Row(
      modifier =
        Modifier.fillMaxWidth().semantics {
          contentDescription = "vibration"
        },
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_vibration),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Switch(
        checked = prefs.general.enableVibration,
        onCheckedChange = {
          updatePrefs(prefs.copy(general = prefs.general.copy(enableVibration = it)))
        },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Text(
        text = stringResource(Res.string.prompt_prefs_vibration),
        style = MaterialTheme.typography.labelSmall,
      )
    }

    // module function
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(vertical = 16.dp)
          .semantics { contentDescription = "module config" },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_module),
        style = MaterialTheme.typography.titleMedium,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(Res.string.label_prefs_module_auto_tracking_targets),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Switch(
        checked = prefs.module.autoTargeting,
        onCheckedChange = {
          updatePrefs(prefs.copy(module = prefs.module.copy(autoTargeting = it)))
        },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Text(
        text = stringResource(Res.string.prompt_prefs_module_auto_tracking_targets),
        style = MaterialTheme.typography.labelSmall,
      )
    }

    // data
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(vertical = 8.dp)
          .semantics { contentDescription = "data settings" },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_data),
        style = MaterialTheme.typography.titleMedium,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(Res.string.label_prefs_data_auto_mission),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Switch(
        checked = prefs.data.autoMission,
        onCheckedChange = {
          updatePrefs(prefs.copy(data = prefs.data.copy(autoMission = it)))
        },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Text(
        text = stringResource(Res.string.prompt_prefs_data_auto_mission),
        style = MaterialTheme.typography.labelSmall,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(Res.string.label_prefs_data_auto_vacuum),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Switch(
        checked = prefs.data.autoVacuum,
        onCheckedChange = {
          updatePrefs(prefs.copy(data = prefs.data.copy(autoVacuum = it)))
        },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Text(
        text = stringResource(Res.string.prompt_prefs_data_auto_vacuum),
        style = MaterialTheme.typography.labelSmall,
      )
    }

    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(Res.string.label_prefs_data_cloud),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Switch(
        checked = prefs.data.cloudEnabled,
        onCheckedChange = {
          updatePrefs(prefs.copy(data = prefs.data.copy(cloudEnabled = it)))
        },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Text(
        text = stringResource(Res.string.prompt_prefs_data_cloud),
        style = MaterialTheme.typography.labelSmall,
      )
    }

    PrefCloudApi(cloudApi, setCloudApi, prefs, updatePrefs)

    PrefCloudToken(prefs, updatePrefs)

    // experimental
    Row(
      modifier =
        Modifier
          .fillMaxWidth()
          .padding(vertical = 8.dp)
          .semantics { contentDescription = "internal function" },
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_experimental),
        style = MaterialTheme.typography.titleMedium,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth().semantics { contentDescription = "mock mode" },
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_enable_mock),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      ModuleType.selectableForMock.forEach {
        val msg = stringResource(Res.string.event_switch_mock_module, it.name)
        RadioButton(
          selected = it == prefs.internal.mockModuleType,
          onClick = {
            postEvent(Event.Type.Info, msg)
            updatePrefs(prefs.copy(internal = prefs.internal.copy(mockModuleType = it)))
          },
        )
        Text(text = it.name)
      }
    }

    Row(
      modifier = Modifier.fillMaxWidth().semantics { contentDescription = "estimate mode" },
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_enable_estimate),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Switch(
        checked = prefs.experimental.enableEstimate,
        onCheckedChange = {
          updatePrefs(prefs.copy(experimental = prefs.experimental.copy(enableEstimate = it)))
        },
        modifier = Modifier.padding(horizontal = 8.dp),
      )
      Text(
        text = stringResource(Res.string.prompt_prefs_enable_estimate),
        style = MaterialTheme.typography.labelSmall,
      )
    }
    if (prefs.experimental.enableEngineering) {
      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = stringResource(Res.string.label_prefs_enable_engineering),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleSmall,
        )
        Switch(
          checked = prefs.experimental.enableEngineering,
          onCheckedChange = {
            updatePrefs(prefs.copy(experimental = prefs.experimental.copy(enableEngineering = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
        Text(
          text = stringResource(Res.string.prompt_prefs_enable_engineering),
          style = MaterialTheme.typography.labelSmall,
        )
      }

      Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = stringResource(Res.string.label_prefs_enable_new_ui),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleSmall,
        )
        Switch(
          checked = prefs.experimental.enableNewUi,
          onCheckedChange = {
            updatePrefs(prefs.copy(experimental = prefs.experimental.copy(enableNewUi = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
    }
  }
  Spacer(Modifier.requiredHeight(16.dp))
}

@Composable
fun PrefCloudApi(
  cloudApi: String,
  setCloudApi: (String) -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(
      text = stringResource(Res.string.label_prefs_data_cloud_api),
      modifier = Modifier.requiredWidth(120.dp),
      style = MaterialTheme.typography.titleSmall,
    )
    SlimTextField(
      value = cloudApi,
      onValueChange = { setCloudApi(it) },
      modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = {
        updatePrefs(prefs.copy(data = prefs.data.copy(cloudApi = cloudApi)))
      },
      modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
      enabled = cloudApi.isNotBlank(),
    ) {
      Icon(
        imageVector = TablerIcons.Checks,
        contentDescription = null,
        modifier = Modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun PrefCloudToken(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  var cloudToken by remember(prefs.data.cloudToken) { mutableStateOf(prefs.data.cloudToken) }
  Row(modifier = modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Text(
      text = stringResource(Res.string.label_prefs_data_cloud_token),
      modifier = Modifier.requiredWidth(120.dp),
      style = MaterialTheme.typography.titleSmall,
    )
    SlimTextField(
      value = cloudToken,
      onValueChange = { cloudToken = it },
      modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
      visualTransformation = PasswordVisualTransformation(),
    )
    IconButton(
      onClick = {
        updatePrefs(prefs.copy(data = prefs.data.copy(cloudToken = cloudToken)))
      },
      modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
      enabled = cloudToken.isNotBlank(),
    ) {
      Icon(
        imageVector = TablerIcons.Checks,
        contentDescription = null,
        modifier = Modifier.size(24.dp),
        tint = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
