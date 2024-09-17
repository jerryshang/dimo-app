package com.wanontech.dimo.ui

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.ModuleType
import com.wanontech.dimo.json
import com.wanontech.dimo.module.MockMode
import com.wanontech.dimo.module.ModuleExt
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.helper.dummyEin
import com.wanontech.helper.dummyOlcString8
import com.wanontech.helper.dummyUuid
import com.wanontech.helper.id
import compose.icons.TablerIcons
import compose.icons.tablericons.ClearAll
import compose.icons.tablericons.CloudOff
import compose.icons.tablericons.CloudUpload
import compose.icons.tablericons.CreditCard
import compose.icons.tablericons.CreditCardOff
import compose.icons.tablericons.Message
import compose.icons.tablericons.MessageReport
import compose.icons.tablericons.Receipt
import compose.icons.tablericons.ReceiptOff
import compose.icons.tablericons.Wifi
import kotlinx.datetime.Clock.System.now
import kotlinx.serialization.encodeToString

@Composable
fun FloatingDebugPanel(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  val boardConfig = LocalBoardConfig.current
  val updateBoardConfig = LocalUpdateBoardConfig.current

  val uiState = LocalUiState.current
  val updateUiState = LocalUpdateUiState.current

  val events = LocalEventsHolder.current

  val actions = LocalActions.current

  var seq by remember { mutableStateOf(0) }
  Row(
    modifier =
      modifier
        .background(
          color = Colors.bar,
          shape = MaterialTheme.shapes.extraSmall,
        ).border(
          width = 1.dp,
          color = Color.White,
          shape = MaterialTheme.shapes.extraSmall,
        ).padding(horizontal = Sizes.widgetPadding),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceAround,
  ) {
    SlimIconButton(
      onClick = { actions.vacuumData() },
      icon = TablerIcons.ClearAll,
      tooltip = "Vacuum data",
    )

    SlimIconButton(
      onClick = { actions.sendHex("ffeeddccbbaa") },
      icon = TablerIcons.Message,
      tooltip = "Send hex",
    )

    SlimIconButton(
      onClick = {
        val level = Event.Level.entries.random()
        events.post(Event.Level.Info, "hello world", mergeable = true)
      },
      icon = TablerIcons.MessageReport,
      tooltip = "Post event",
    )

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Sizes.interactive) {
      IconButton(
        onClick = {
          updateBoardConfig(
            boardConfig.copy(
              mockMode =
                if (boardConfig.mockMode == MockMode.Disabled) {
                  MockMode.Demonstration
                } else {
                  MockMode.Disabled
                },
            ),
          )
        },
        modifier =
          Modifier
            .size(Sizes.interactive)
            .background(
              color = if (boardConfig.mockMode == MockMode.Disabled) Color.Unspecified else Colors.background,
              shape = RectangleShape,
            ),
      ) {
        Crossfade(targetState = boardConfig.mockMode) { mode ->
          if (mode == MockMode.Disabled) {
            Icon(
              modifier = Modifier.size(Sizes.icon),
              imageVector = TablerIcons.ReceiptOff,
              contentDescription = null,
              tint = Colors.idle,
            )
          } else {
            Icon(
              modifier = Modifier.size(Sizes.icon),
              imageVector = TablerIcons.Receipt,
              contentDescription = null,
              tint = Colors.active,
            )
          }
        }
      }
    }

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Sizes.interactive) {
      IconButton(
        onClick = {
          updatePrefs(prefs.copy(cloud = prefs.cloud.copy(uploadEnabled = !prefs.cloud.uploadEnabled)))
        },
        modifier =
          Modifier
            .size(Sizes.interactive)
            .background(
              color = if (!prefs.cloud.uploadEnabled) Color.Unspecified else Colors.background,
              shape = RectangleShape,
            ),
      ) {
        Crossfade(targetState = prefs.cloud.uploadEnabled) { enabled ->
          if (enabled) {
            Icon(
              modifier = Modifier.size(Sizes.icon),
              imageVector = TablerIcons.CloudUpload,
              contentDescription = null,
              tint = Colors.active,
            )
          } else {
            Icon(
              modifier = Modifier.size(Sizes.icon),
              imageVector = TablerIcons.CloudOff,
              contentDescription = null,
              tint = Colors.idle,
            )
          }
        }
      }
    }

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Sizes.interactive) {
      IconButton(
        onClick = {
          updateUiState(if (uiState.modal != Modal.Events) Modal.Events else Modal.None)
        },
        modifier =
          Modifier.size(Sizes.interactive).background(
            color = if (uiState.modal != Modal.Events) Color.Unspecified else Colors.background,
            shape = RectangleShape,
          ),
      ) {
        Crossfade(targetState = uiState.modal == Modal.Events) { enabled ->
          if (enabled) {
            Icon(
              modifier = Modifier.size(Sizes.icon),
              imageVector = TablerIcons.CreditCardOff,
              contentDescription = null,
              tint = Colors.active,
            )
          } else {
            Icon(
              modifier = Modifier.size(Sizes.icon),
              imageVector = TablerIcons.CreditCard,
              contentDescription = null,
              tint = Colors.idle,
            )
          }
        }
      }
    }

    SlimIconButton(
      onClick = {
        actions.saveMetric(
          Metric(
            id = id(),
            missionId = dummyUuid,
            t = now(),
            latitude = Float.NaN,
            longitude = Float.NaN,
            altitude = Float.NaN,
            olc = dummyOlcString8,
            ein = dummyEin,
            ssi = Float.NaN,
            moduleExt =
              json.encodeToString(
                ModuleExt(
                  type = ModuleType.Mock,
                  earfcn = 1650,
                  ssi = Float.NaN,
                ),
              ),
          ),
        )
      },
      icon = TablerIcons.Wifi,
      tooltip = "Create metric",
    )
  }
}
