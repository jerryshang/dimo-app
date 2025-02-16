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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_alpha_ssi_source
import com.wanontech.dimo.resources.label_prefs_auto_targeting
import com.wanontech.dimo.resources.label_prefs_board
import com.wanontech.dimo.resources.label_prefs_payload_position
import com.wanontech.dimo.resources.label_prefs_ssi_scale
import com.wanontech.dimo.resources.prompt_prefs_alpha_ssi_source
import com.wanontech.dimo.resources.prompt_prefs_auto_targeting
import com.wanontech.dimo.resources.prompt_prefs_payload_position
import com.wanontech.dimo.resources.prompt_prefs_ssi_scale
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.home.stringRes
import com.wanontech.dimo.ui.theme.Sizes
import org.jetbrains.compose.resources.stringResource

@Composable
fun BoardPrefsEdit(
//  prefs: UserPreferences,
//  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  Column(
    modifier = modifier.semantics { contentDescription = "board" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_board))
    }
    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_payload_position))
        SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
          PayloadPosition.selectable().forEachIndexed { index, item ->
            SegmentedButton(
              selected = prefs.board.payloadPosition == item,
              onClick = { updatePrefs(prefs.copy(board = prefs.board.copy(payloadPosition = item))) },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = PayloadPosition.selectable().size,
                  baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                ),
              modifier = Modifier.width(100.dp),
            ) {
              Text(text = stringResource(item.stringRes()))
            }
          }
        }
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_payload_position),
      )
    }

    Column {
      Row(
        modifier =
          Modifier.fillMaxWidth().semantics {
            contentDescription = "auto targeting"
          },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(
          text = stringResource(Res.string.label_prefs_auto_targeting),
        )
        Switch(
          checked = prefs.board.autoTargeting,
          onCheckedChange = {
            updatePrefs(prefs.copy(board = prefs.board.copy(autoTargeting = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_auto_targeting),
      )
    }

    Column {
      Row(
        modifier =
          Modifier.fillMaxWidth().semantics {
            contentDescription = "scale"
          },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(
          text = stringResource(Res.string.label_prefs_ssi_scale),
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
          UserPreferences.SsiScale.entries.forEachIndexed { index, item ->
            SegmentedButton(
              selected = prefs.board.ssiScale == item,
              onClick = { updatePrefs(prefs.copy(board = prefs.board.copy(ssiScale = item))) },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = UserPreferences.SsiScale.entries.size,
                  baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                ),
              modifier = Modifier.width(100.dp),
            ) {
              Text(text = item.max.toString())
            }
          }
        }
      }
      PrefPrompt(
        text = stringResource(Res.string.prompt_prefs_ssi_scale),
      )
    }

    if (prefs.engineering.engineeringEnabled) {
      Column {
        Row(
          modifier =
            Modifier.fillMaxWidth().semantics {
              contentDescription = "alpha"
            },
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          PrefLabel(
            text = stringResource(Res.string.label_prefs_alpha_ssi_source),
          )
          SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
            UserPreferences.SsiSource.entries.forEachIndexed { index, item ->
              SegmentedButton(
                selected = prefs.board.alpha.ssiSource == item,
                onClick = {
                  updatePrefs(
                    prefs.copy(
                      board =
                        prefs.board.copy(
                          alpha =
                            prefs.board.alpha.copy(
                              ssiSource = item,
                            ),
                        ),
                    ),
                  )
                },
                shape =
                  SegmentedButtonDefaults.itemShape(
                    index = index,
                    count = UserPreferences.SsiScale.entries.size,
                    baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                  ),
                modifier = Modifier.width(100.dp),
              ) {
                Text(text = stringResource(item.stringRes()))
              }
            }
          }
        }
        PrefPrompt(
          text = stringResource(Res.string.prompt_prefs_alpha_ssi_source),
        )
      }
    }
    // TODO max ssis
  }
}
