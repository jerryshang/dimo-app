package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_vacuum_mode
import com.wanontech.dimo.resources.prompt_prefs_vacuum_mode
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import dev.tireless.meh.Radio
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun SecurityPrefsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  Column(
    modifier = modifier.semantics { contentDescription = "security" },
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Radio(
      value = UserPreferences.VacuumMode.entries.indexOf(prefs.security.vacuumMode),
      onValueChange = { updatePrefs(prefs.copy(security = prefs.security.copy(vacuumMode = UserPreferences.VacuumMode.entries[it]))) },
      values = UserPreferences.VacuumMode.entries.map { stringResource(it.stringRes()) },
      label = stringResource(Res.string.label_prefs_vacuum_mode),
      helper = stringResource(Res.string.prompt_prefs_vacuum_mode),
    )

    // TODO obscuration

    // TODO passcode

    Spacer(MehTheme.outline then Modifier.size(MehTheme.spacing.spacing09))
  }
}
