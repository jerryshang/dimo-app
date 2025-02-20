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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_board_type
import com.wanontech.dimo.resources.label_prefs_engineering
import com.wanontech.dimo.resources.label_prefs_engineering_enabled
import com.wanontech.dimo.resources.label_prefs_floating_enabled
import com.wanontech.dimo.resources.label_prefs_layout
import com.wanontech.dimo.resources.label_prefs_mock_mode
import com.wanontech.dimo.resources.label_prefs_show_outline
import com.wanontech.dimo.resources.prompt_prefs_board_type
import com.wanontech.dimo.resources.prompt_prefs_engineering_enabled
import com.wanontech.dimo.resources.prompt_prefs_floating_enabled
import com.wanontech.dimo.resources.prompt_prefs_mock_mode
import com.wanontech.dimo.ui.LocalBoardConfig
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateBoardConfig
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.theme.Sizes
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.ToggleSize
import dev.tireless.meh.theme.Typography.label02
import kotlinx.coroutines.Job
import org.jetbrains.compose.resources.stringResource
import java.util.concurrent.atomic.AtomicInteger

@Composable
fun EngineeringPrefsEdit(
//  prefs: UserPreferences,
//  updatePrefs: (UserPreferences) -> Unit,
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val threshold = 7
  val timeWindow = 2000L
  val clickCounter = remember { AtomicInteger(0) }
  val coroutineScope = rememberCoroutineScope()
  val job = remember { mutableStateOf<Job?>(null) }

  val boardConfig = LocalBoardConfig.current
  val updateBoardConfig = LocalUpdateBoardConfig.current

  Column(
    modifier = modifier.semantics { contentDescription = "engineering" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_engineering))
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      dev.tireless.meh.Text(
        text = stringResource(Res.string.label_prefs_layout),
        size = ControlSize.Small,
        style = label02,
        color = textPrimary,
      )

      SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
        UserPreferences.Layout.entries.forEachIndexed { index, selected ->
          SegmentedButton(
            selected = prefs.ui.layout == selected,
            onClick = { updatePrefs(prefs.copy(ui = prefs.ui.copy(layout = selected))) },
            shape =
              SegmentedButtonDefaults.itemShape(
                index = index,
                count = UserPreferences.Layout.entries.size,
                baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
              ),
          ) {
            dev.tireless.meh.Text(
              text = stringResource(selected.stringRes()),
              style = label02,
              color = textPrimary,
            )
          }
        }
      }
    }

    Toggle(
      checked = prefs.ui.showOutline,
      onCheckedChange = {
        updatePrefs(prefs.copy(ui = prefs.ui.copy(showOutline = it)))
      },
      size = ToggleSize.Default,
      label = stringResource(Res.string.label_prefs_show_outline),
    )

    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_engineering_enabled))
        Switch(
          checked = prefs.engineering.engineeringEnabled,
          onCheckedChange = {
            updatePrefs(prefs.copy(engineering = prefs.engineering.copy(engineeringEnabled = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
      PrefPrompt(text = stringResource(Res.string.prompt_prefs_engineering_enabled))
    }

    Column {
      Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "mock mode" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_mock_mode))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
          MockMode.entries.forEachIndexed { index, item ->
            SegmentedButton(
              selected = boardConfig.mockMode == item,
              onClick = { updateBoardConfig(boardConfig.copy(mockMode = item)) },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = MockMode.entries.size,
                  baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                ),
              modifier = Modifier.width(100.dp),
            ) {
              Text(text = stringResource(item.stringRes()))
            }
          }
        }
      }
      PrefPrompt(text = stringResource(Res.string.prompt_prefs_mock_mode))
    }

    Column {
      Row(
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "mock board" },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(text = stringResource(Res.string.label_prefs_board_type))

        SingleChoiceSegmentedButtonRow(modifier = Modifier.padding(horizontal = 8.dp)) {
          MountableType.selectable.forEachIndexed { index, item ->
            SegmentedButton(
              selected = prefs.engineering.mockBoardType == item,
              onClick = {
                updatePrefs(prefs.copy(engineering = prefs.engineering.copy(mockBoardType = item)))
              },
              shape =
                SegmentedButtonDefaults.itemShape(
                  index = index,
                  count = MountableType.selectable.size,
                  baseShape = RoundedCornerShape(size = Sizes.cornerRadius),
                ),
              modifier = Modifier.width(100.dp),
            ) {
              Text(text = stringResource(item.stringForMock()))
            }
          }
        }
      }
      PrefPrompt(text = stringResource(Res.string.prompt_prefs_board_type))
    }

    Column {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        PrefLabel(
          text = stringResource(Res.string.label_prefs_floating_enabled),
        )
        Switch(
          checked = prefs.engineering.floatingEnabled,
          onCheckedChange = {
            updatePrefs(prefs.copy(engineering = prefs.engineering.copy(floatingEnabled = it)))
          },
          modifier = Modifier.padding(horizontal = 8.dp),
        )
      }
      PrefPrompt(text = stringResource(Res.string.prompt_prefs_floating_enabled))
    }
  }
}
