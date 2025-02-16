package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_cloud_data
import com.wanontech.dimo.resources.label_prefs_cloud_data_credential
import com.wanontech.dimo.resources.label_prefs_cloud_data_enabled
import com.wanontech.dimo.resources.label_prefs_cloud_data_endpoint
import com.wanontech.dimo.resources.label_prefs_cloud_data_subject
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.Checks
import org.jetbrains.compose.resources.stringResource

@Composable
fun CloudPrefsEdit(
//  prefs: UserPreferences,
//  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  Column(
    modifier = modifier.semantics { contentDescription = "cloudData" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_cloud_data))
    }
    Column {
      Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "enable upload" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(
          text = stringResource(Res.string.label_prefs_cloud_data_enabled),
        )
        Switch(
          checked = prefs.cloudData.enabled,
          onCheckedChange = {
            updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(enabled = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
    }

    PrefCloudEndpoint(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())

    PrefCloudSubject(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())

    PrefCloudCredential(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())
  }
}

@Composable
fun PrefCloudEndpoint(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val (endpoint, setEndpoint) = remember(prefs.cloudData.endpoint) { mutableStateOf(prefs.cloudData.endpoint) }

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    PrefLabel(
      text = stringResource(Res.string.label_prefs_cloud_data_endpoint),
    )
    SlimTextField(
      value = endpoint,
      onValueChange = { setEndpoint(it) },
      modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = {
        updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(endpoint = endpoint)))
      },
      modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
      enabled = endpoint != prefs.cloudData.endpoint,
    ) {
      Icon(
        imageVector = TablerIcons.Checks,
        contentDescription = null,
        modifier = Modifier.size(24.dp),
//        tint = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun PrefCloudSubject(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val (subject, setSubject) = remember(prefs.cloudData.subject) { mutableStateOf(prefs.cloudData.subject) }

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    PrefLabel(
      text = stringResource(Res.string.label_prefs_cloud_data_subject),
    )
    SlimTextField(
      value = subject,
      onValueChange = { setSubject(it) },
      modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = {
        updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(subject = subject)))
      },
      modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
      enabled = subject != prefs.cloudData.subject,
    ) {
      Icon(
        imageVector = TablerIcons.Checks,
        contentDescription = null,
        modifier = Modifier.size(24.dp),
//        tint = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun PrefCloudCredential(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  var credential by remember(prefs.cloudData.credential) { mutableStateOf(prefs.cloudData.credential) }
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    PrefLabel(
      text = stringResource(Res.string.label_prefs_cloud_data_credential),
    )
    SlimTextField(
      value = credential,
      onValueChange = { credential = it },
      modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
      visualTransformation = PasswordVisualTransformation(),
    )
    IconButton(
      onClick = {
        updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(credential = credential)))
      },
      modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
      enabled = credential != prefs.cloudData.credential,
    ) {
      Icon(
        imageVector = TablerIcons.Checks,
        contentDescription = null,
        modifier = Modifier.size(24.dp),
//        tint = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}
