package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.PayloadPosition
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_alpha_ssi_source
import com.wanontech.dimo.resources.label_prefs_auto_targeting
import com.wanontech.dimo.resources.label_prefs_payload_position
import com.wanontech.dimo.resources.label_prefs_ssi_scale
import com.wanontech.dimo.resources.prompt_prefs_alpha_ssi_source
import com.wanontech.dimo.resources.prompt_prefs_auto_targeting
import com.wanontech.dimo.resources.prompt_prefs_payload_position
import com.wanontech.dimo.resources.prompt_prefs_ssi_scale
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.home.stringRes
import dev.tireless.meh.Radio
import dev.tireless.meh.Toggle
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import org.jetbrains.compose.resources.stringResource

@Composable
fun BoardPrefsEdit(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  Column(
    modifier = modifier.verticalScroll(rememberScrollState(0)),
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Radio(
      value = PayloadPosition.selectable().indexOf(prefs.board.payloadPosition),
      onValueChange = { updatePrefs(prefs.copy(board = prefs.board.copy(payloadPosition = PayloadPosition.selectable()[it]))) },
      values = PayloadPosition.selectable().map { stringResource(it.stringRes()) },
      label = stringResource(Res.string.label_prefs_payload_position),
      helper = stringResource(Res.string.prompt_prefs_payload_position),
    )

    Toggle(
      checked = prefs.board.autoTargeting,
      onCheckedChange = { updatePrefs(prefs.copy(board = prefs.board.copy(autoTargeting = it))) },
      label = stringResource(Res.string.label_prefs_auto_targeting),
      helper = stringResource(Res.string.prompt_prefs_auto_targeting),
    )

    Radio(
      value = UserPreferences.SsiScale.entries.indexOf(prefs.board.ssiScale),
      onValueChange = { updatePrefs(prefs.copy(board = prefs.board.copy(ssiScale = UserPreferences.SsiScale.entries[it]))) },
      values = UserPreferences.SsiScale.entries.map { it.max.toString() },
      label = stringResource(Res.string.label_prefs_ssi_scale),
      helper = stringResource(Res.string.prompt_prefs_ssi_scale),
    )

    if (prefs.engineering.engineeringEnabled) {
      Radio(
        value = UserPreferences.SsiSource.entries.indexOf(prefs.board.alpha.ssiSource),
        onValueChange = {
          updatePrefs(
            prefs.copy(
              board =
                prefs.board.copy(
                  alpha =
                    prefs.board.alpha.copy(
                      ssiSource = UserPreferences.SsiSource.entries[it],
                    ),
                ),
            ),
          )
        },
        values = UserPreferences.SsiSource.entries.map { stringResource(it.stringRes()) },
        label = stringResource(Res.string.label_prefs_alpha_ssi_source),
        helper = stringResource(Res.string.prompt_prefs_alpha_ssi_source),
      )
    }

    Spacer(MehTheme.outline then Modifier.size(MehTheme.spacing.spacing09))
  }
}
