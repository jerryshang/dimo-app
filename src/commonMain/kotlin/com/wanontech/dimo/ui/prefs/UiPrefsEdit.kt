package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_theme
import com.wanontech.dimo.resources.label_prefs_ui
import com.wanontech.dimo.ui.theme.spacing02
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UiPrefsEdit(
  prefs: UserPreferences,
  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier.semantics { contentDescription = "ui" },
    verticalArrangement = Arrangement.spacedBy(spacing02),
  ) {
    PrefsSectionHeader(text = stringResource(Res.string.label_prefs_ui))

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      PrefLabel(text = stringResource(Res.string.label_prefs_theme))
      SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
        UserPreferences.Theme.entries.forEachIndexed { index, selected ->
          SegmentedButton(
            selected = prefs.ui.theme == selected,
            onClick = { updatePrefs(prefs.copy(ui = prefs.ui.copy(theme = selected))) },
            shape =
              SegmentedButtonDefaults.itemShape(
                index = index,
                count = UserPreferences.Theme.entries.size,
                baseShape = RoundedCornerShape(size = spacing02),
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

    // TODO layout
  }
}
