package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_function
import com.wanontech.dimo.resources.label_prefs_probability
import com.wanontech.dimo.resources.label_prefs_vibration
import com.wanontech.dimo.resources.prompt_prefs_probability
import com.wanontech.dimo.resources.prompt_prefs_vibration
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.theme.Sizes
import org.jetbrains.compose.resources.stringResource

@Composable
fun FunctionPrefsEdit(
//  prefs: UserPreferences,
//  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  Column(
    modifier = modifier.semantics { contentDescription = "function" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_function))
    }
    Column {
      Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "vibration" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_vibration))

        Switch(
          checked = prefs.function.vibrationEnabled,
          onCheckedChange = {
            updatePrefs(prefs.copy(function = prefs.function.copy(vibrationEnabled = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_vibration),
      )
    }

    // TODO sound

    Column {
      Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "probability mode" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_probability), experimental = true)
        Switch(
          checked = prefs.function.probabilityEnabled,
          onCheckedChange = {
            updatePrefs(prefs.copy(function = prefs.function.copy(probabilityEnabled = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_probability),
      )
    }

    // TODO Suggestion
  }
}
