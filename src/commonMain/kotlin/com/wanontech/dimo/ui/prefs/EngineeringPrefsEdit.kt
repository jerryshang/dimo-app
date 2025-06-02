package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_board_type
import com.wanontech.dimo.resources.label_prefs_engineering_enabled
import com.wanontech.dimo.resources.label_prefs_floating_enabled
import com.wanontech.dimo.resources.label_prefs_mock_mode
import com.wanontech.dimo.resources.label_prefs_verbose_logging
import com.wanontech.dimo.resources.prompt_prefs_board_type
import com.wanontech.dimo.resources.prompt_prefs_engineering_enabled
import com.wanontech.dimo.resources.prompt_prefs_floating_enabled
import com.wanontech.dimo.resources.prompt_prefs_mock_mode
import com.wanontech.dimo.resources.prompt_prefs_verbose_logging
import com.wanontech.dimo.ui.LocalBoardConfig
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateBoardConfig
import com.wanontech.dimo.ui.LocalUpdatePrefs
import dev.tireless.meh.Radio
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun EngineeringPrefsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val boardConfig = LocalBoardConfig.current
  val updateBoardConfig = LocalUpdateBoardConfig.current

  Column(
    modifier = modifier.verticalScroll(rememberScrollState(0)),
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Toggle(
      checked = prefs.engineering.engineeringEnabled,
      onCheckedChange = {
        updatePrefs(
          prefs.copy(
            engineering =
              prefs.engineering.copy(
                engineeringEnabled = it,
              ),
          ),
        )
      },
      label = stringResource(Res.string.label_prefs_engineering_enabled),
      helper = stringResource(Res.string.prompt_prefs_engineering_enabled),
    )

    Radio(
      value = MockMode.selectable.indexOf(boardConfig.mockMode),
      onValueChange = { updateBoardConfig(boardConfig.copy(mockMode = MockMode.selectable[it])) },
      values = MockMode.selectable.map { stringResource(it.stringRes()) },
      label = stringResource(Res.string.label_prefs_mock_mode),
      helper = stringResource(Res.string.prompt_prefs_mock_mode),
    )

    Radio(
      value = MountableType.mockable.indexOf(prefs.engineering.mockBoardType),
      onValueChange = { updatePrefs(prefs.copy(engineering = prefs.engineering.copy(mockBoardType = MountableType.mockable[it]))) },
      values = MountableType.mockable.map { stringResource(it.stringForMock()) },
      label = stringResource(Res.string.label_prefs_board_type),
      helper = stringResource(Res.string.prompt_prefs_board_type),
    )

    Toggle(
      checked = prefs.engineering.floatingEnabled,
      onCheckedChange = {
        updatePrefs(
          prefs.copy(
            engineering =
              prefs.engineering.copy(
                floatingEnabled = it,
              ),
          ),
        )
      },
      label = stringResource(Res.string.label_prefs_floating_enabled),
      helper = stringResource(Res.string.prompt_prefs_floating_enabled),
    )

    Toggle(
      checked = prefs.engineering.verboseLogging,
      onCheckedChange = {
        updatePrefs(
          prefs.copy(
            engineering =
              prefs.engineering.copy(
                verboseLogging = it,
              ),
          ),
        )
      },
      label = stringResource(Res.string.label_prefs_verbose_logging),
      helper = stringResource(Res.string.prompt_prefs_verbose_logging),
    )

    Spacer(MehTheme.outline then Modifier.size(MehTheme.spacing.spacing09))
  }
}
