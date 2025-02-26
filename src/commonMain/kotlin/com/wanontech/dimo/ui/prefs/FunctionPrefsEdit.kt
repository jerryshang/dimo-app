package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_probability
import com.wanontech.dimo.resources.label_prefs_vibration
import com.wanontech.dimo.resources.prompt_prefs_probability
import com.wanontech.dimo.resources.prompt_prefs_vibration
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun FunctionPrefsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  Column(
    modifier = modifier.semantics { contentDescription = "function" },
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Toggle(
      checked = prefs.function.vibrationEnabled,
      onCheckedChange = { updatePrefs(prefs.copy(function = prefs.function.copy(vibrationEnabled = it))) },
      label = stringResource(Res.string.label_prefs_vibration),
      helper = stringResource(Res.string.prompt_prefs_vibration),
    )

    // TODO sound

    Toggle(
      checked = prefs.function.probabilityEnabled,
      onCheckedChange = { updatePrefs(prefs.copy(function = prefs.function.copy(probabilityEnabled = it))) },
      label = stringResource(Res.string.label_prefs_probability),
      helper = stringResource(Res.string.prompt_prefs_probability),
    )

    // TODO Suggestion

    Spacer(MehTheme.outline then Modifier.size(MehTheme.spacing.spacing09))
  }
}
