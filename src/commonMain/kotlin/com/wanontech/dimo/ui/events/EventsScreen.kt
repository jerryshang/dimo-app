package com.wanontech.dimo.ui.events

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.title_events
import com.wanontech.dimo.ui.LocalEvents
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.components.ScreenDialog
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Sizes.dialogBarHeight
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.ClipboardList
import compose.icons.tablericons.Trash
import compose.icons.tablericons.X
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EventsScreen() {
  val dialog = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current
  val events = LocalEvents.current
  val eventsHolder = LocalEventsHolder.current

  val clipboardManager = LocalClipboardManager.current

  AnimatedVisibility(dialog == Modal.Events) {
    ScreenDialog {
      Column(
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(color = Colors.Dark.background)
              .requiredHeight(dialogBarHeight)
              .semantics {
                contentDescription = "events screen header"
              },
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Spacer(Modifier.width(Sizes.colGutter))
          Icon(
            imageVector = TablerIcons.ClipboardList,
            contentDescription = null,
            tint = Colors.Dark.active,
            modifier = Modifier.size(Sizes.icon),
          )
          Spacer(Modifier.width(Sizes.colGutter))
          Text(
            text = stringResource(Res.string.title_events),
            style = Types.bold,
            color = Colors.Dark.active,
          )
          Spacer(Modifier.weight(1.0f))

          SlimIconButton(
            onClick = { eventsHolder.reset() },
            icon = TablerIcons.Trash,
            tint = Colors.Dark.idle,
          )
          SlimIconButton(
            onClick = { updateUi(Modal.None) },
            icon = TablerIcons.X,
            tint = Colors.Dark.idle,
          )
        }

        HorizontalDivider(
          thickness = 1.dp,
        )

        LazyColumn(
          modifier = Modifier.fillMaxSize().padding(Sizes.containerPadding),
          verticalArrangement = Arrangement.spacedBy(Sizes.rowGutter),
        ) {
          items(events) { event ->
            EventItem(
              event = event,
              modifier =
                Modifier
                  .fillMaxWidth()
                  .combinedClickable(
                    onLongClick = {
                      clipboardManager.setText(
                        annotatedString =
                          buildAnnotatedString {
                            append(text = event.message)
                          },
                      )
                      eventsHolder.post(Event.Level.Info, "copied to clipboard")
                    },
                  ) {},
            )
          }
        }
      }
    }
  }
}
