package com.wanontech.dimo.ui.prefs

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_prefs_board
import com.wanontech.dimo.resources.label_prefs_cloud_data
import com.wanontech.dimo.resources.label_prefs_engineering
import com.wanontech.dimo.resources.label_prefs_frame_offsets
import com.wanontech.dimo.resources.label_prefs_function
import com.wanontech.dimo.resources.label_prefs_info
import com.wanontech.dimo.resources.label_prefs_map
import com.wanontech.dimo.resources.label_prefs_security
import com.wanontech.dimo.resources.label_prefs_ui
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.FocusableIconButton
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography.heading03
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

data class DrawerTab(
  val title: StringResource,
  val icon: String,
  val content: @Composable () -> Unit,
)

@Composable
fun PrefsDrawer(modifier: Modifier = Modifier) {
  val engineeringEnabled = LocalPrefs.current.engineering.engineeringEnabled
  val modal = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current
  val drawerWidthDp = 400.dp
  val density = LocalDensity.current

  val sections =
    remember(engineeringEnabled) {
      listOf(
        DrawerTab(Res.string.label_prefs_info, "information") { AppInfo() },
        DrawerTab(Res.string.label_prefs_ui, "row") { UiPrefsEdit() },
        DrawerTab(Res.string.label_prefs_board, "chip") { BoardPrefsEdit() },
        DrawerTab(Res.string.label_prefs_frame_offsets, "chart--win-loss") { FrameOffsetsEdit() },
        DrawerTab(Res.string.label_prefs_security, "security") { SecurityPrefsEdit() },
        DrawerTab(Res.string.label_prefs_map, "map") { MapPrefsEdit() },
        DrawerTab(Res.string.label_prefs_cloud_data, "cloud--upload") { CloudPrefsEdit() },
        DrawerTab(Res.string.label_prefs_function, "development") { FunctionPrefsEdit() },
      ) +
        if (engineeringEnabled) {
          listOf(DrawerTab(Res.string.label_prefs_engineering, "debug") { EngineeringPrefsEdit() })
        } else {
          emptyList()
        }
    }
  var selectedTabIndex by remember(engineeringEnabled) { mutableStateOf(0) }

  AnimatedVisibility(
    visible = modal == Modal.Prefs,
    enter = slideInHorizontally(initialOffsetX = { with(density) { drawerWidthDp.roundToPx() } }),
    exit = slideOutHorizontally(targetOffsetX = { with(density) { drawerWidthDp.roundToPx() } }),
  ) {
    Row(
      modifier = modifier.fillMaxSize(),
    ) {
      Row(
        modifier =
          Modifier.weight(1.0f).fillMaxHeight().clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
          ) {
            updateUi(Modal.None)
          },
      ) {}
      Row(
        modifier =
          Modifier
            .width(drawerWidthDp)
            .fillMaxHeight()
            .background(MehTheme.colors.layer01OnMap),
      ) {
        Column(modifier = Modifier.padding(vertical = Spacing.spacing03)) {
          sections.forEachIndexed { index, tab ->
            FocusableIconButton(
              icon = tab.icon,
              onClick = { selectedTabIndex = index },
              active = selectedTabIndex == index,
              size = ControlSize.Medium,
            )
          }
        }
        Spacer(Modifier.width(1.dp).background(MehTheme.colors.borderInverse))

        Column(modifier = Modifier.fillMaxSize()) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .padding(Spacing.spacing03),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(sections[selectedTabIndex].title),
              size = ControlSize.Large,
              style = heading03,
              color = MehTheme.colors.textPrimary,
              textAlign = TextAlign.Center,
              modifier = Modifier.weight(1.0f),
            )
            MonoIconButton(
              onClick = { updateUi(Modal.None) },
              icon = "close",
              size = ControlSize.Large,
            )
          }
          // Content
          Box(
            modifier =
              Modifier
                .fillMaxSize()
                .padding(Spacing.spacing03),
          ) {
            sections[selectedTabIndex].content()
          }
        }
      }
    }
  }
}
