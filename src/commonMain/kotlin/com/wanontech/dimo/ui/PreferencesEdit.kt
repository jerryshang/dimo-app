package com.wanontech.dimo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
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
import com.wanontech.dimo.resources.label_prefs_data_auto_mission
import com.wanontech.dimo.resources.label_prefs_data_auto_vacuum
import com.wanontech.dimo.resources.label_prefs_data_cloud
import com.wanontech.dimo.resources.label_prefs_data_cloud_api
import com.wanontech.dimo.resources.label_prefs_data_cloud_token
import com.wanontech.dimo.resources.label_prefs_data_exchange
import com.wanontech.dimo.resources.label_prefs_enable_engineering
import com.wanontech.dimo.resources.label_prefs_enable_estimate
import com.wanontech.dimo.resources.label_prefs_enable_mock
import com.wanontech.dimo.resources.label_prefs_experimental
import com.wanontech.dimo.resources.label_prefs_functional
import com.wanontech.dimo.resources.label_prefs_general
import com.wanontech.dimo.resources.label_prefs_module_auto_targeting
import com.wanontech.dimo.resources.label_prefs_payload_position
import com.wanontech.dimo.resources.label_prefs_theme
import com.wanontech.dimo.resources.label_prefs_vibration
import com.wanontech.dimo.resources.prompt_prefs_data_auto_mission
import com.wanontech.dimo.resources.prompt_prefs_data_auto_vacuum
import com.wanontech.dimo.resources.prompt_prefs_data_cloud
import com.wanontech.dimo.resources.prompt_prefs_enable_engineering
import com.wanontech.dimo.resources.prompt_prefs_enable_estimate
import com.wanontech.dimo.resources.prompt_prefs_module_auto_targeting
import com.wanontech.dimo.resources.prompt_prefs_vibration
import com.wanontech.dimo.resources.title_dialog_prefs
import com.wanontech.dimo.shutdown
import com.wanontech.dimo.ui.components.FormDialog
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.device.stringRes
import com.wanontech.dimo.ui.prefs.stringRes
import com.wanontech.dimo.ui.theme.spacing02
import com.wanontech.dimo.ui.theme.spacing03
import compose.icons.TablerIcons
import compose.icons.tablericons.Checks
import compose.icons.tablericons.Flask
import compose.icons.tablericons.Power
import compose.icons.tablericons.Settings
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import java.util.concurrent.atomic.AtomicInteger

val labelWidth = 140.dp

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
    )
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PreferencesDialog(
  hideDialog: () -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
) {
  val threshold = 5
  val timeWindow = 2000L
  val clickCounter = remember { AtomicInteger(0) }
  val coroutineScope = rememberCoroutineScope()
  val job = remember { mutableStateOf<Job?>(null) }

  val (cloudApi, setCloudApi) = remember(prefs.data.cloudApi) { mutableStateOf(prefs.data.cloudApi) }

  val eventsHolder = LocalEventsHolder.current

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
    Column(
      verticalArrangement = Arrangement.spacedBy(spacing03),
    ) {
      // common info
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_build))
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
          style = MaterialTheme.typography.labelLarge,
        )
        Spacer(Modifier.weight(1f))
        Icon(
          imageVector = TablerIcons.Power,
          contentDescription = null,
          modifier =
            Modifier.requiredSize(24.dp).clickable {
              shutdown()
            },
        )
      }

      Column(
        modifier =
          Modifier.fillMaxWidth().semantics {
            contentDescription = "general settings"
          },
        verticalArrangement = Arrangement.spacedBy(spacing02),
      ) {
        // general
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .semantics { contentDescription = "general settings section title" },
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Start,
        ) {
          Text(
            text = stringResource(Res.string.label_prefs_general),
            style = MaterialTheme.typography.titleMedium,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PrefLabel(text = stringResource(Res.string.label_prefs_theme))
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

//        Row(
//          modifier = Modifier.fillMaxWidth(),
//          verticalAlignment = Alignment.CenterVertically,
//        ) {
//          PrefLabel(text = stringResource(Res.string.label_prefs_lang))
//          SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
//            UserPreferences.Language.entries.forEachIndexed { index, selected ->
//              SegmentedButton(
//                selected = prefs.general.language == selected,
//                onClick = { updatePrefs(prefs.copy(general = prefs.general.copy(language = selected))) },
//                shape =
//                  SegmentedButtonDefaults.itemShape(
//                    index = index,
//                    count = UserPreferences.Language.entries.size,
//                  ),
//              ) {
//                Text(text = stringResource(selected.stringRes()))
//              }
//            }
//          }
//        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PrefLabel(text = stringResource(Res.string.label_prefs_payload_position))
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
          modifier = Modifier.fillMaxWidth().semantics { contentDescription = "vibration" },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PrefLabel(
            text = stringResource(Res.string.label_prefs_vibration),
            experimental = true,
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
      }

      Column(
        modifier =
          Modifier.fillMaxWidth().semantics {
            contentDescription = "functional settings"
          },
        verticalArrangement = Arrangement.spacedBy(spacing02),
      ) {
        // module function
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .semantics { contentDescription = "module config" },
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Start,
        ) {
          Text(
            text = stringResource(Res.string.label_prefs_functional),
            style = MaterialTheme.typography.titleMedium,
          )
        }
        Row(
          modifier =
            Modifier.fillMaxWidth().semantics {
              contentDescription = "auto tracking"
            },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PrefLabel(
            text = stringResource(Res.string.label_prefs_module_auto_targeting),
          )
          Switch(
            checked = prefs.module.autoTargeting,
            onCheckedChange = {
              updatePrefs(prefs.copy(module = prefs.module.copy(autoTargeting = it)))
            },
            modifier = Modifier.padding(horizontal = 8.dp),
          )
          Text(
            text = stringResource(Res.string.prompt_prefs_module_auto_targeting),
            style = MaterialTheme.typography.labelSmall,
          )
        }

        Row(
          modifier =
            Modifier.fillMaxWidth().semantics {
              contentDescription = "auto mission"
            },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PrefLabel(
            text = stringResource(Res.string.label_prefs_data_auto_mission),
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

        Row(
          modifier = Modifier.fillMaxWidth().semantics { contentDescription = "auto vacuum" },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PrefLabel(
            text = stringResource(Res.string.label_prefs_data_auto_vacuum),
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
      }

      // data exchange
      Column(
        modifier =
          Modifier.fillMaxWidth().semantics {
            contentDescription = "data exchange settings"
          },
        verticalArrangement = Arrangement.spacedBy(spacing02),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().semantics { contentDescription = "data exchange" },
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.Start,
        ) {
          Text(
            text = stringResource(Res.string.label_prefs_data_exchange),
            style = MaterialTheme.typography.titleMedium,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth().semantics { contentDescription = "enable cloud api" },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          PrefLabel(
            text = stringResource(Res.string.label_prefs_data_cloud),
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
      }

      // experimental
      Column(
        modifier =
          Modifier.fillMaxWidth().semantics {
            contentDescription = "other settings"
          },
        verticalArrangement = Arrangement.spacedBy(spacing02),
      ) {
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
            modifier = Modifier.requiredWidth(labelWidth),
            style = MaterialTheme.typography.titleSmall,
          )
          ModuleType.selectableForMock.forEach {
//            val msg = stringResource(Res.string.event_switch_mock_module)
            val name = stringResource(it.stringRes())
            RadioButton(
              selected = it == prefs.internal.mockModuleType,
              onClick = {
                eventsHolder.post(Event.Type.Info, Res.string.event_switch_mock_module, name)
//                postEvent(Event.Type.Info, msg, name)
                updatePrefs(prefs.copy(internal = prefs.internal.copy(mockModuleType = it)))
              },
            )
            Text(text = stringResource(it.stringRes()))
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth().semantics { contentDescription = "estimate mode" },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(Res.string.label_prefs_enable_estimate),
            modifier = Modifier.requiredWidth(labelWidth),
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
              modifier = Modifier.requiredWidth(labelWidth),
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
        }
      }
    }
  }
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
    PrefLabel(
      text = stringResource(Res.string.label_prefs_data_cloud_api),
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
    PrefLabel(
      text = stringResource(Res.string.label_prefs_data_cloud_token),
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

@Composable
fun PrefLabel(
  text: String,
  modifier: Modifier = Modifier,
  experimental: Boolean = false,
) {
  Row(modifier = modifier.requiredWidth(labelWidth), verticalAlignment = Alignment.Bottom) {
    Text(
      text = text,
      modifier = Modifier,
      style = MaterialTheme.typography.bodyLarge,
    )
    if (experimental) {
      Icon(
        imageVector = TablerIcons.Flask,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.outline,
        modifier = Modifier.requiredSize(16.dp),
      )
    }
  }
}
