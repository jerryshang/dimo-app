package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_security
import com.wanontech.dimo.resources.label_prefs_vacuum_mode
import com.wanontech.dimo.resources.prompt_prefs_vacuum_mode
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.theme.Sizes
import org.jetbrains.compose.resources.stringResource

@Composable
fun SecurityPrefsEdit(
//  prefs: UserPreferences,
//  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  Column(
    modifier = modifier.semantics { contentDescription = "security" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_security))
    }
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_vacuum_mode))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
          UserPreferences.VacuumMode.entries.forEachIndexed { index, selected ->
            SegmentedButton(
              selected = prefs.security.vacuumMode == selected,
              onClick = { updatePrefs(prefs.copy(security = prefs.security.copy(vacuumMode = selected))) },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = UserPreferences.VacuumMode.entries.size,
                  baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                ),
              modifier = Modifier.width(100.dp),
            ) {
              Text(
                text = stringResource(selected.stringRes()),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_vacuum_mode),
      )
    }

    // TODO obscuration

    // TODO passcode
  }
}
