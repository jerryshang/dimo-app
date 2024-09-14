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
import androidx.compose.material3.MaterialTheme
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
import com.wanontech.dimo.resources.label_prefs_cloud
import com.wanontech.dimo.resources.label_prefs_cloud_token
import com.wanontech.dimo.resources.label_prefs_cloud_url
import com.wanontech.dimo.resources.label_prefs_upload_enabled
import com.wanontech.dimo.resources.prompt_prefs_upload_enabled
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.Checks
import org.jetbrains.compose.resources.stringResource

@Composable
fun CloudPrefsEdit(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.semantics { contentDescription = "cloud" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    PrefsSectionHeader(text = stringResource(Res.string.label_prefs_cloud))

    PrefCloudUrl(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())

    PrefCloudToken(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())

    Column {
      Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "enable upload" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(
          text = stringResource(Res.string.label_prefs_upload_enabled),
        )
        Switch(
          checked = prefs.cloud.uploadEnabled,
          onCheckedChange = {
            updatePrefs(prefs.copy(cloud = prefs.cloud.copy(uploadEnabled = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_upload_enabled),
      )
    }

    // TODO sync config
  }
}

@Composable
fun PrefCloudUrl(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val (cloudApi, setCloudApi) = remember(prefs.cloud.cloudUrl) { mutableStateOf(prefs.cloud.cloudUrl) }

  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    PrefLabel(
      text = stringResource(Res.string.label_prefs_cloud_url),
    )
    SlimTextField(
      value = cloudApi,
      onValueChange = { setCloudApi(it) },
      modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
    )
    IconButton(
      onClick = {
        updatePrefs(prefs.copy(cloud = prefs.cloud.copy(cloudUrl = cloudApi)))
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
  var cloudToken by remember(prefs.cloud.cloudToken) { mutableStateOf(prefs.cloud.cloudToken) }
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    PrefLabel(
      text = stringResource(Res.string.label_prefs_cloud_token),
    )
    SlimTextField(
      value = cloudToken,
      onValueChange = { cloudToken = it },
      modifier = Modifier.weight(1.0f).padding(horizontal = 8.dp),
      visualTransformation = PasswordVisualTransformation(),
    )
    IconButton(
      onClick = {
        updatePrefs(prefs.copy(cloud = prefs.cloud.copy(cloudToken = cloudToken)))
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
