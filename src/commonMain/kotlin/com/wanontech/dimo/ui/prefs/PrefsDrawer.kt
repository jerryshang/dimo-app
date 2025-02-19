package com.wanontech.dimo.ui.prefs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_board
import com.wanontech.dimo.resources.label_prefs_cloud_data
import com.wanontech.dimo.resources.label_prefs_engineering
import com.wanontech.dimo.resources.label_prefs_function
import com.wanontech.dimo.resources.label_prefs_info
import com.wanontech.dimo.resources.label_prefs_map
import com.wanontech.dimo.resources.label_prefs_security
import com.wanontech.dimo.resources.label_prefs_ui
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.FocusableIconButton
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ButtonSize
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.Typography.heading04
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

data class DrawerTab(
  val title: StringResource,
  val icon: String,
  val content: @Composable () -> Unit,
)

@Composable
fun PrefsDrawer(modifier: Modifier = Modifier) {
  val modal = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current
  val drawerWidthDp = 540.dp
  val density = LocalDensity.current

  val sections =
    remember {
      listOf(
        DrawerTab(Res.string.label_prefs_ui, "row") { UiPrefsEdit() },
        DrawerTab(Res.string.label_prefs_board, "chip") { BoardPrefsEdit() },
        DrawerTab(Res.string.label_prefs_security, "security") { SecurityPrefsEdit() },
        DrawerTab(Res.string.label_prefs_map, "map") { MapPrefsEdit() },
        DrawerTab(Res.string.label_prefs_cloud_data, "cloud--upload") { CloudPrefsEdit() },
        DrawerTab(Res.string.label_prefs_function, "development") { FunctionPrefsEdit() },
        DrawerTab(Res.string.label_prefs_engineering, "debug") { EngineeringPrefsEdit() },
        DrawerTab(Res.string.label_prefs_info, "information") { AppInfo() },
      )
    }
  var selectedTabIndex by remember { mutableStateOf(0) }

  AnimatedVisibility(
    visible = modal == Modal.Prefs,
    enter = slideInHorizontally(initialOffsetX = { with(density) { drawerWidthDp.roundToPx() } }),
    exit = slideOutHorizontally(targetOffsetX = { with(density) { drawerWidthDp.roundToPx() } }),
  ) {
    Box(
      modifier = modifier.fillMaxSize().clickable(enabled = false) {},
      contentAlignment = Alignment.CenterEnd,
    ) {
      Row(
        modifier =
          Modifier
            .width(drawerWidthDp)
            .fillMaxHeight()
            .background(Color.Black.copy(alpha = 0.9f)),
      ) {
        Column(modifier = Modifier.padding(vertical = 8.dp)) {
          sections.forEachIndexed { index, tab ->
            FocusableIconButton(
              icon = tab.icon,
              onClick = { selectedTabIndex = index },
              active = selectedTabIndex == index,
              size = ButtonSize.Medium,
            )
//            SvgIcon(name = tab.icon)
//            Tab(
//              selected = selectedTabIndex == index,
//              onClick = { selectedTabIndex = index },
//              text = { Text(stringResource(tab.title)) },
//            )
          }
        }
        VerticalDivider(
          thickness = 1.dp,
          color = Color.Gray,
          modifier = Modifier,
        )
        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(8.dp),
//            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(sections[selectedTabIndex].title),
              size = ButtonSize.Large,
              style = heading04,
              color = textPrimary,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1.0f),
            )
            MonoIconButton(
              onClick = { updateUi(Modal.None) },
              icon = "close",
              size = ButtonSize.Large,
            )
          }
          HorizontalDivider(thickness = 1.dp, color = Color.Gray)

          // Content
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(8.dp),
          ) {
            sections[selectedTabIndex].content()
          }
        }
      }
    }
  }
}
