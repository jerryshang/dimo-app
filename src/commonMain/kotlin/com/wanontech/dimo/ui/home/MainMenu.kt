package com.wanontech.dimo.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.defaults
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.title_app
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.Screen
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import compose.icons.TablerIcons
import compose.icons.tablericons.Database
import compose.icons.tablericons.Dots
import compose.icons.tablericons.DotsVertical
import compose.icons.tablericons.Receipt
import compose.icons.tablericons.Settings
import org.jetbrains.compose.resources.stringResource

@Composable
fun MainMenu(modifier: Modifier = Modifier) {
  val duration = 300
  val updateUi = LocalUpdateUiState.current
  var expanded by remember { mutableStateOf(false) }
  val prefs = LocalPrefs.current
  Row(
    modifier = modifier,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    IconButton(
      onClick = { expanded = !expanded },
    ) {
      Icon(
        imageVector = if (expanded) TablerIcons.Dots else TablerIcons.DotsVertical,
        contentDescription = "More options",
        tint = Colors.Dark.active,
      )
    }

    AnimatedVisibility(
      visible = expanded,
      enter = expandHorizontally(animationSpec = tween(duration)),
      exit = shrinkHorizontally(animationSpec = tween(duration)),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
      ) {
        if (prefs.ui.layout == UserPreferences.Layout.Default) {
          SlimIconButton(TablerIcons.Settings, tint = Colors.Dark.active) {
            expanded = false
            updateUi(Modal.Prefs)
          }
        }

//        SlimIconButton(icon = TablerIcons.Users) {
//          expanded = false
//          switch(ScreenState.Subjects)
//        }

        SlimIconButton(icon = TablerIcons.Database, tint = Colors.Dark.active) {
          expanded = false
          updateUi(Screen.History(currentOnly = false))
        }

        SlimIconButton(icon = TablerIcons.Receipt, tint = Colors.Dark.active) {
          expanded = false
          updateUi(Modal.Events)
        }
      }
    }

    AnimatedVisibility(
      visible = !expanded,
      enter = expandHorizontally(animationSpec = tween(duration)),
      exit = shrinkHorizontally(animationSpec = tween(duration)),
    ) {
      Text(
        text = defaults.appTitle ?: stringResource(Res.string.title_app),
        fontSize = 20.sp,
        fontWeight = FontWeight.Medium,
        color = Colors.Dark.active,
      )
    }
  }
}
