package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_show_outline
import com.wanontech.dimo.resources.label_prefs_ui
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.theme.Sizes
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.ToggleSize
import org.jetbrains.compose.resources.stringResource

@Composable
fun UiPrefsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  Column(
    modifier = LocalBorder.current then modifier.semantics { contentDescription = "ui" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_ui))
    }

    Toggle(
      checked = prefs.ui.showOutline,
      onCheckedChange = {
        updatePrefs(prefs.copy(ui = prefs.ui.copy(showOutline = it)))
      },
      size = ToggleSize.Default,
      label = stringResource(Res.string.label_prefs_show_outline),
    )

//    if (defaults.featEngineering && prefs.engineering.engineeringEnabled) {
//
//    }

//    Row(
//      modifier = Modifier.fillMaxWidth(),
//      verticalAlignment = Alignment.CenterVertically,
//      horizontalArrangement = Arrangement.SpaceBetween,
//    ) {
//      PrefLabel(text = stringResource(Res.string.label_prefs_theme))
//      SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
//        UserPreferences.Theme.entries.forEachIndexed { index, selected ->
//          SegmentedButton(
//            selected = prefs.ui.theme == selected,
//            onClick = { updatePrefs(prefs.copy(ui = prefs.ui.copy(theme = selected))) },
//            shape =
//              SegmentedButtonDefaults.itemShape(
//                index = index,
//                count = UserPreferences.Theme.entries.size,
//                baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
//              ),
//          ) {
//            Text(text = stringResource(selected.stringRes()))
//          }
//        }
//      }
//    }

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
