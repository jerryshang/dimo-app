package com.wanontech.dimo.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.merged
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_event_copied
import com.wanontech.dimo.resources.title_events
import com.wanontech.dimo.resources.title_history
import com.wanontech.dimo.resources.title_subjects
import com.wanontech.dimo.ui.LocalEvents
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalFocusedEin
import com.wanontech.dimo.ui.LocalSubjects
import com.wanontech.dimo.ui.events.EventItem
import com.wanontech.dimo.ui.history.SubjectEdit
import com.wanontech.dimo.ui.history.SubjectSummaryItem
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors.borderInteractive
import dev.tireless.meh.theme.Colors.iconPrimary
import dev.tireless.meh.theme.Colors.iconSecondary
import dev.tireless.meh.theme.Colors.layer01OnMap
import dev.tireless.meh.theme.Colors.layer02OnMap
import dev.tireless.meh.theme.Colors.supportAccent
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.Colors.textSecondary
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.LocalBorder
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
  val functions =
    listOf(
      "archive" to
        FunctionDef(
          title = stringResource(Res.string.title_history),
          label = null,
          content = { MetricsTab() },
          actions = { },
        ),
      "identification" to
        FunctionDef(
          title = stringResource(Res.string.title_subjects),
          label = null,
          content = { SubjectsTab() },
          actions = { },
        ),
      "result" to
        FunctionDef(
          title = stringResource(Res.string.title_events),
          label = null,
          content = { EventsTab() },
          actions = { },
        ),
    )
  var activeTab by remember { mutableStateOf(-1) }

  Row(modifier = LocalBorder.current then modifier) {
    Column(
      modifier = LocalBorder.current then Modifier.background(color = layer01OnMap),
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
                .background(if (activeTab == idx) borderInteractive else Color.Transparent),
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
              color = if (activeTab == idx) iconPrimary else iconSecondary,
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
          modifier = Modifier.width(280.dp).height(tabHeight).background(color = layer02OnMap),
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
  content: @Composable () -> Unit,
) {
  AnimatedVisibility(visible) {
    Column(modifier = LocalBorder.current then modifier) {
      // header
      Box(modifier = LocalBorder.current) {
        Column(
          horizontalAlignment = Alignment.Start,
          modifier =
            LocalBorder.current then
              Modifier
                .fillMaxWidth()
                .padding(
                  top = Spacing.spacing04.dp, // smaller than normal modal
                  start = Spacing.spacing04.dp,
                  end = Spacing.spacing04.dp,
                ),
        ) {
          Text(
            text = title,
            style = heading02,
            color = textPrimary,
          )
          label?.let {
            Box(modifier = LocalBorder.current then Modifier.size(Spacing.spacing02.dp))
            Text(
              text = label,
              style = label01,
              color = textSecondary,
            )
          }
        }

        Box(modifier = LocalBorder.current then Modifier.align(Alignment.TopEnd)) {
          MonoIconButton(
            onClick = onDismiss,
            icon = "chevron--left",
            iconSize = IconSize.Small,
            size = ControlSize.Medium,
            gap = GapSize.Compact,
          )
        }
      }

      Box(modifier = LocalBorder.current then Modifier.size(Spacing.spacing04.dp))

      content()
    }
  }
}

@Composable
fun MetricsTab() {
  Column(modifier = LocalBorder.current then Modifier.padding(horizontal = Spacing.spacing04.dp)) {
    Text(text = "TBD", style = label01, color = supportAccent)
  }
}

@Composable
fun SubjectsTab() {
  val subjects = LocalSubjects.current

  val ein = LocalFocusedEin.current
  var editingSubject by remember { mutableStateOf(Subject.template()) }
  val showDialog = remember { MutableTransitionState(false) }

  SubjectEdit(
    isOpen = showDialog.targetState,
    subject = editingSubject,
    onDismiss = {
      showDialog.targetState = false
      editingSubject = Subject.template()
    },
    onConfirm = {
      showDialog.targetState = false
//      actions.saveSubject(it)
      editingSubject = Subject.template()
    },
  )
  Column(modifier = LocalBorder.current then Modifier.padding(horizontal = Spacing.spacing04.dp)) {
    LazyColumn(
      modifier =
        Modifier
          .fillMaxWidth(),
    ) {
      items(subjects) { subject ->
        SubjectSummaryItem(
          subject = subject,
          saveSubject = {},
          deleteSubject = {},
          editSubject = {
            editingSubject = subject
            showDialog.targetState = true
          },
          onSelect = {},
          modifier =
            Modifier
              .fillMaxWidth()
              .border(
                1.dp,
                color = if (subject.ein == ein) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                shape = MaterialTheme.shapes.extraSmall,
              ).padding(2.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EventsTab() {
  val events =
    LocalEvents.current
      .filter { it.mode != Event.Mode.Transient }
      .merged
      .sortedByDescending { it.id.toHexString() }
  val eventsHolder = LocalEventsHolder.current

  val clipboardManager = LocalClipboardManager.current
  Column(modifier = LocalBorder.current then Modifier.padding(horizontal = Spacing.spacing04.dp)) {
    LazyColumn(
      modifier =
        Modifier
          .fillMaxWidth(),
    ) {
      items(events) { event ->
        EventItem(
          event = event,
          modifier =
            Modifier
              .fillMaxWidth()
              .heightIn(min = ControlSize.XSmall.dp)
              .combinedClickable(
                onLongClick = {
                  clipboardManager.setText(
                    annotatedString =
                      buildAnnotatedString {
                        append(text = event.message)
                      },
                  )
                  eventsHolder.notify(message = Res.string.prompt_event_copied)
                },
              ) {},
        )
      }
    }
  }
}
