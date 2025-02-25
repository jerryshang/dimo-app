package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_theme
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.theme.Sizes
import dev.tireless.meh.Radio
import dev.tireless.meh.theme.MehTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun UiPrefsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  Column(
    modifier = MehTheme.outline then modifier.semantics { contentDescription = "ui" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Radio(
        value = UserPreferences.Theme.entries.indexOf(prefs.ui.theme),
        onValueChange = { updatePrefs(prefs.copy(ui = prefs.ui.copy(theme = UserPreferences.Theme.entries[it]))) },
        values = UserPreferences.Theme.entries.map { stringResource(it.stringRes) },
        label = stringResource(Res.string.label_prefs_theme),
      )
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

    // TODO layout
  }
}
