package com.wanontech.dimo.ui.events

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.merged
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_event_copied
import com.wanontech.dimo.resources.prompt_events
import com.wanontech.dimo.resources.title_events
import com.wanontech.dimo.ui.LocalEvents
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUiState
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.PassiveModal
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.sizeModalFit
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun EventsModal() {
  val modal = LocalUiState.current.modal
  val updateUi = LocalUpdateUiState.current
  val events =
    LocalEvents.current
      .filter { it.mode != Event.Mode.Transient }
      .merged
      .sortedByDescending { it.id.toHexString() }
  val eventsHolder = LocalEventsHolder.current

  val clipboardManager = LocalClipboardManager.current

  PassiveModal(
    visible = modal == Modal.Events,
    title = stringResource(Res.string.title_events),
    onDismiss = { updateUi(Modal.None) },
    modifier = Modifier.width(sizeModalFit),
    label = stringResource(Res.string.prompt_events),
    headerActions = {
      MonoIconButton(
        onClick = { eventsHolder.reset() },
        icon = "trash-can",
        iconSize = IconSize.Small,
        size = ControlSize.Large,
        gap = GapSize.Dense,
      )
    },
    scroll = false,
  ) {
    LazyColumn(
      modifier =
        Modifier
          .requiredHeight(160.dp)
          .fillMaxWidth()
          .padding(horizontal = Spacing.spacing04.dp),
      verticalArrangement = Arrangement.Top,
    ) {
      items(events) { event ->
        EventItem(
          event = event,
          modifier =
            Modifier
              .fillMaxWidth()
              .height(ControlSize.XSmall.dp)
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
//  }
}
