package com.wanontech.dimo.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.UserPreferences
import compose.icons.TablerIcons
import compose.icons.tablericons.Settings
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun PreferencesEdit(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton(
    {
      showDialog.targetState = true
    },
    modifier = modifier,
  ) {
    Icon(
      imageVector = TablerIcons.Settings,
      contentDescription = stringResource(MR.strings.desc_prefs),
      modifier = Modifier.size(24.dp),
      tint = MaterialTheme.colorScheme.onPrimary,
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

@Composable
fun PreferencesDialog(
  hideDialog: () -> Unit,
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
) {
  FormDialog(
    title = stringResource(MR.strings.title_dialog_prefs),
    initial = prefs,
    action = {},
    cancel = hideDialog,
    modifier = Modifier,
    instantly = true,
  ) {
    // mock
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(MR.strings.label_prefs_mock),
        style = MaterialTheme.typography.titleMedium,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(MR.strings.label_prefs_mock_enabled),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Switch(
        checked = prefs.mock.enabled,
        onCheckedChange = {
          updatePrefs(prefs.copy(mock = prefs.mock.copy(enabled = it)))
        },
      )
    }

    // module function
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(MR.strings.label_prefs_module),
        style = MaterialTheme.typography.titleMedium,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(MR.strings.label_prefs_module_auto_tracking_targets),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Column {
        Switch(
          checked = prefs.module.autoTargeting,
          onCheckedChange = {
            updatePrefs(prefs.copy(module = prefs.module.copy(autoTargeting = it)))
          },
        )
        Text(
          text = stringResource(MR.strings.prompt_prefs_module_auto_tracking_targets),
          style = MaterialTheme.typography.labelSmall,
        )
      }
    }

    // module function
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Start,
    ) {
      Text(
        text = stringResource(MR.strings.label_prefs_data),
        style = MaterialTheme.typography.titleMedium,
      )
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(MR.strings.label_prefs_data_auto_mission),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Column {
        Switch(
          checked = prefs.data.autoMission,
          onCheckedChange = {
            updatePrefs(prefs.copy(data = prefs.data.copy(autoMission = it)))
          },
        )
        Text(
          text = stringResource(MR.strings.prompt_prefs_data_auto_mission),
          style = MaterialTheme.typography.labelSmall,
        )
      }
    }
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
      Text(
        text = stringResource(MR.strings.label_prefs_data_auto_vacuum),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleSmall,
      )
      Column {
        Switch(
          checked = prefs.data.autoVacuum,
          onCheckedChange = {
            updatePrefs(prefs.copy(data = prefs.data.copy(autoVacuum = it)))
          },
        )
        Text(
          text = stringResource(MR.strings.prompt_prefs_data_auto_vacuum),
          style = MaterialTheme.typography.labelSmall,
        )
      }
    }
  }
}
