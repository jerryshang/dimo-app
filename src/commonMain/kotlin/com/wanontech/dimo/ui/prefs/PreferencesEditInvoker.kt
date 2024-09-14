package com.wanontech.dimo.ui.prefs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_close
import com.wanontech.dimo.resources.action_quit
import com.wanontech.dimo.resources.desc_prefs
import com.wanontech.dimo.resources.title_dialog_prefs
import com.wanontech.dimo.shutdown
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.theme.spacing02
import com.wanontech.dimo.ui.theme.spacing03
import com.wanontech.dimo.ui.theme.spacing05
import compose.icons.TablerIcons
import compose.icons.tablericons.Power
import compose.icons.tablericons.Settings
import compose.icons.tablericons.X
import org.jetbrains.compose.resources.stringResource

@Composable
fun PreferencesEditInvoker(modifier: Modifier = Modifier) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton(
    onClick = { showDialog.targetState = true },
    modifier = modifier,
  ) {
    Icon(
      imageVector = TablerIcons.Settings,
      contentDescription = stringResource(Res.string.desc_prefs),
      modifier = Modifier.size(24.dp),
      tint = MaterialTheme.colorScheme.onPrimaryContainer,
    )
  }

  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  AnimatedVisibility(showDialog) {
    Dialog(
      onDismissRequest = {
        showDialog.targetState = false
      },
      properties =
        DialogProperties(
          dismissOnBackPress = true,
          dismissOnClickOutside = true,
          usePlatformDefaultWidth = false,
        ),
    ) {
      Surface(
        modifier =
          Modifier
            .widthIn(max = maxWidth)
            .heightIn(max = maxHeight),
        shape = RectangleShape,
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 8.dp,
      ) {
        Column(
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .background(color = MaterialTheme.colorScheme.surfaceContainer)
                .padding(vertical = spacing03)
                .padding(start = spacing05)
                .requiredHeight(headerHeight),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector = TablerIcons.Settings,
              contentDescription = stringResource(Res.string.desc_prefs),
              modifier = Modifier.size(28.dp).padding(end = spacing02),
            )
            Text(
              text = stringResource(Res.string.title_dialog_prefs),
              style = MaterialTheme.typography.titleLarge,
            )
            Spacer(Modifier.weight(1.0f))
            IconButton(
              onClick = { showDialog.targetState = false },
            ) {
              Icon(
                imageVector = TablerIcons.X,
                contentDescription = stringResource(Res.string.action_close),
                modifier = Modifier.size(24.dp),
              )
            }
          }

          HorizontalDivider(
            thickness = 1.dp,
          )

          Column(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(spacing05)
                .verticalScroll(rememberScrollState())
                .weight(1.0f),
            verticalArrangement = Arrangement.spacedBy(spacing05),
          ) {
//            UiPrefsEdit(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())
            ModulePrefsEdit(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())
            FunctionPrefsEdit(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())
            SecurityPrefsEdit(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())
            CloudPrefsEdit(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())
            if (prefs.engineering.engineeringEnabled) {
              EngineeringPrefsEdit(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())
            }
            AppInfo(prefs, updatePrefs, modifier = Modifier.fillMaxWidth())

            HorizontalDivider()

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.Start,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier =
                  Modifier.clickable {
                    shutdown()
                  },
              ) {
                Icon(
                  imageVector = TablerIcons.Power,
                  contentDescription = null,
                )
                Text(
                  text = stringResource(Res.string.action_quit),
                )
              }
            }
          }
        }
      }
    }
  }
}
