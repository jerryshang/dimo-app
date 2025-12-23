package com.wanontech.dimo.ui.home.tab

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.title_events
import com.wanontech.dimo.resources.title_mission_metrics
import com.wanontech.dimo.resources.title_subjects
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalNavigator
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography.heading02
import dev.tireless.meh.theme.Typography.label01
import org.jetbrains.compose.resources.stringResource

data class FunctionDef(
  val title: String,
  val content: @Composable () -> Unit,
  val label: String? = null,
  val actions: @Composable () -> Unit = {},
)

val tabHeight = 240.dp

@Composable
fun FunctionTabs(modifier: Modifier = Modifier) {
  val navigator = LocalNavigator.current
  val eventsHolder = LocalEventsHolder.current
  var autoScroll by remember { mutableStateOf(true) }
  var eventsAutoScroll by remember { mutableStateOf(true) }

  val functions =
    listOf(
      "archive" to
        FunctionDef(
          title = stringResource(Res.string.title_mission_metrics),
          label = null,
          content = {
            MetricsTab(autoScroll) { autoScroll = it }
          },
          actions = {
            MonoIconButton(
              onClick = { autoScroll = true },
              icon = "down-to-bottom",
              iconSize = IconSize.Small,
              size = ControlSize.Medium,
              gap = GapSize.Compact,
            )

            MonoIconButton(
              onClick = { navigator.openHistory(true, true) },
              icon = "launch",
              iconSize = IconSize.Small,
              size = ControlSize.Medium,
              gap = GapSize.Compact,
            )
          },
        ),
      "identification" to
        FunctionDef(
          title = stringResource(Res.string.title_subjects),
          label = null,
          content = { SubjectsTab() },
          actions = {
            MonoIconButton(
              onClick = navigator.openSubjects,
              icon = "list",
              iconSize = IconSize.Small,
              size = ControlSize.Medium,
              gap = GapSize.Compact,
            )

            MonoIconButton(
              onClick = { navigator.openHistory(true, true) },
              icon = "launch",
              iconSize = IconSize.Small,
              size = ControlSize.Medium,
              gap = GapSize.Compact,
            )
          },
        ),
      "result" to
        FunctionDef(
          title = stringResource(Res.string.title_events),
          label = null,
          content = { EventsTab(eventsAutoScroll) { eventsAutoScroll = it } },
          actions = {
            MonoIconButton(
              onClick = { eventsAutoScroll = true },
              icon = "down-to-bottom",
              iconSize = IconSize.Small,
              size = ControlSize.Medium,
              gap = GapSize.Compact,
            )

            MonoIconButton(
              onClick = { eventsHolder.reset() },
              icon = "trash-can",
              iconSize = IconSize.Small,
              size = ControlSize.Medium,
              gap = GapSize.Compact,
            )
          },
        ),
    )
  var activeTab by remember { mutableStateOf(-1) }

  Row(modifier = MehTheme.outline then modifier) {
    Column(
      modifier = MehTheme.outline then Modifier.background(color = MehTheme.colors.layer01OnMap),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      functions.forEachIndexed { idx, item ->
        Row {
          Box(
            modifier =
              Modifier
                .height(if (activeTab == idx) tabHeight - ControlSize.Medium.dp * (functions.size - 1) else ControlSize.Medium.dp)
                .width(3.dp)
                .background(if (activeTab == idx) MehTheme.colors.borderInteractive else Color.Transparent),
          )
          Column(
            modifier =
              Modifier
                .height(if (activeTab == idx) tabHeight - ControlSize.Medium.dp * (functions.size - 1) else ControlSize.Medium.dp),
            verticalArrangement = Arrangement.Center,
          ) {
            MonoIconButton(
              onClick = {
                activeTab = if (activeTab == idx) -1 else idx
              },
              icon = item.first,
              size = ControlSize.Medium,
              iconSize = IconSize.Expressive,
              gap = GapSize.Compact,
              color = if (activeTab == idx) MehTheme.colors.iconPrimary else MehTheme.colors.iconSecondary,
            )
          }
        }
      }
    }

    AnimatedVisibility(activeTab >= 0) {
      if (activeTab >= 0) {
        FunctionTab(
          visible = true,
          onDismiss = { activeTab = -1 },
          title = functions[activeTab].second.title,
          modifier = Modifier.width(280.dp).height(tabHeight).background(color = MehTheme.colors.layer02OnMap),
          actions = { functions[activeTab].second.actions() },
        ) {
          functions[activeTab].second.content()
        }
      }
    }
  }
}

@Composable
fun FunctionTab(
  visible: Boolean,
  onDismiss: () -> Unit,
  title: String,
  modifier: Modifier = Modifier,
  label: String? = null,
  actions: @Composable () -> Unit = {},
  content: @Composable () -> Unit,
) {
  AnimatedVisibility(visible) {
    Column(modifier = MehTheme.outline then modifier) {
      // header
      Box(modifier = MehTheme.outline) {
        Column(
          horizontalAlignment = Alignment.Start,
          modifier =
            MehTheme.outline then
              Modifier
                .fillMaxWidth()
                .padding(
                  top = Spacing.spacing04, // smaller than normal modal
                  start = Spacing.spacing04,
                  end = Spacing.spacing04,
                ),
        ) {
          Text(
            text = title,
            style = heading02,
            color = MehTheme.colors.textPrimary,
          )
          label?.let {
            Box(modifier = MehTheme.outline then Modifier.size(Spacing.spacing02))
            Text(
              text = label,
              style = label01,
              color = MehTheme.colors.textSecondary,
            )
          }
        }

        Row(modifier = MehTheme.outline then Modifier.align(Alignment.TopEnd)) {
          actions()

          MonoIconButton(
            onClick = onDismiss,
            icon = "chevron--left",
            iconSize = IconSize.Small,
            size = ControlSize.Medium,
            gap = GapSize.Compact,
          )
        }
      }

      Spacer(MehTheme.outline then Modifier.size(Spacing.spacing04))

      Column(modifier = Modifier.weight(1.0f)) {
        content()
      }
      Spacer(MehTheme.outline then Modifier.size(Spacing.spacing07))
    }
  }
}
