package com.wanontech.dimo.ui.home

import DevicePanel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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

@Composable
fun MainMenu(modifier: Modifier = Modifier) {
  val duration = 300
  val updateUi = LocalUpdateUiState.current
  var expanded by remember { mutableStateOf(false) }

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
        tint = Color.White,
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
        SlimIconButton(TablerIcons.Settings, tint = Colors.Dark.active) {
          expanded = false
          updateUi(Modal.Prefs)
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
      DevicePanel(modifier = Modifier.requiredWidth(160.dp))
    }
  }
}
