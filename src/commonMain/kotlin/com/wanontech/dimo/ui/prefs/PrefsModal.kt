package com.wanontech.dimo.ui.prefs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.defaults
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_close
import com.wanontech.dimo.resources.desc_prefs
import com.wanontech.dimo.resources.title_dialog_prefs
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Sizes.dialogBarHeight
import com.wanontech.dimo.ui.theme.Spacings
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.Settings
import compose.icons.tablericons.X
import org.jetbrains.compose.resources.stringResource

@Composable
fun PrefsModal() {
  val modal = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current
  val prefs = LocalPrefs.current

  AnimatedVisibility(modal == Modal.Prefs && prefs.ui.layout == UserPreferences.Layout.Default) {
    Dialog(
      onDismissRequest = { updateUi(Modal.None) },
      properties =
        DialogProperties(
          dismissOnBackPress = true,
          dismissOnClickOutside = true,
          usePlatformDefaultWidth = false,
        ),
    ) {
      Column(
        modifier = Modifier.background(color = Color.Black.copy(alpha = 0.9f)),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(color = Colors.Dark.background)
              .requiredHeight(dialogBarHeight)
              .semantics {
                contentDescription = "prefs screen header"
              },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = TablerIcons.Settings,
            contentDescription = stringResource(Res.string.desc_prefs),
            tint = Colors.Dark.active,
            modifier = Modifier.padding(Sizes.colGutter).size(Sizes.icon),
          )
          Text(
            text = stringResource(Res.string.title_dialog_prefs),
            style = Types.dialog,
            color = Colors.Dark.active,
            modifier = Modifier.padding(Sizes.colGutter),
          )
          Box(
            modifier =
              Modifier
                .size(0.dp)
                .focusable(enabled = true),
          )
          Spacer(Modifier.weight(1.0f))

          SlimIconButton(
            onClick = { updateUi(Modal.None) },
            icon = TablerIcons.X,
            tint = Colors.Dark.idle,
            tooltip = stringResource(Res.string.action_close),
          )
        }

        HorizontalDivider(
          thickness = 1.dp,
        )

        Column(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(Sizes.containerPadding)
              .verticalScroll(rememberScrollState())
              .weight(1.0f),
          verticalArrangement = Arrangement.spacedBy(Spacings.spacing05),
        ) {
//          if (defaults.featExperimental) {
//            UiPrefsEdit(modifier = Modifier.fillMaxWidth())
//          }
          BoardPrefsEdit(modifier = Modifier.fillMaxWidth())
          FunctionPrefsEdit(modifier = Modifier.fillMaxWidth())
          SecurityPrefsEdit(modifier = Modifier.fillMaxWidth())
          MapPrefsEdit(modifier = Modifier.fillMaxWidth())
          if (defaults.cloudData.featEnabled) {
            CloudPrefsEdit(modifier = Modifier.fillMaxWidth())
          }
          if (prefs.engineering.engineeringEnabled) {
            EngineeringPrefsEdit(modifier = Modifier.fillMaxWidth())
          }
          AppInfo(modifier = Modifier.fillMaxWidth())
        }
      }
    }
  }
}
