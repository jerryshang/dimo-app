package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_cloud_data_credential
import com.wanontech.dimo.resources.label_prefs_cloud_data_enabled
import com.wanontech.dimo.resources.label_prefs_cloud_data_endpoint
import com.wanontech.dimo.resources.label_prefs_cloud_data_subject
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import dev.tireless.meh.InputWithSave
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun CloudPrefsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  Column(
    modifier = modifier.verticalScroll(rememberScrollState(0)),
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Toggle(
      checked = prefs.cloudData.enabled,
      onCheckedChange = { updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(enabled = it))) },
      label = stringResource(Res.string.label_prefs_cloud_data_enabled),
    )

    InputWithSave(
      value = prefs.cloudData.endpoint,
      updateValue = {
        updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(endpoint = it)))
      },
      label = stringResource(Res.string.label_prefs_cloud_data_endpoint),
    )

    InputWithSave(
      value = prefs.cloudData.subject,
      updateValue = {
        updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(subject = it)))
      },
      label = stringResource(Res.string.label_prefs_cloud_data_subject),
    )

    InputWithSave(
      value = prefs.cloudData.credential,
      updateValue = {
        updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(credential = it)))
      },
      label = stringResource(Res.string.label_prefs_cloud_data_credential),
      visualTransformation = PasswordVisualTransformation(),
    )

    Spacer(MehTheme.outline then Modifier.size(MehTheme.spacing.spacing09))
  }
}
