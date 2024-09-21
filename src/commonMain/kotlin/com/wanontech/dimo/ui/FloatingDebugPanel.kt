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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Preset
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.jsonSerde
import com.wanontech.dimo.readJsonFile
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.ClearAll
import compose.icons.tablericons.CloudOff
import compose.icons.tablericons.CloudUpload
import compose.icons.tablericons.FileUpload
import compose.icons.tablericons.Hexagon
import compose.icons.tablericons.HexagonOff
import kotlinx.coroutines.launch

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

  val scope = rememberCoroutineScope()

  // vacuum data
  Row(
    modifier =
      modifier
        .background(
          color = Colors.container,
          shape = MaterialTheme.shapes.extraSmall,
        ).border(
          width = 1.dp,
          color = Color.White,
          shape = MaterialTheme.shapes.extraSmall,
        ).padding(horizontal = Sizes.blockPadding),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceAround,
  ) {
    SlimIconButton(
      onClick = { actions.vacuumData() },
      icon = TablerIcons.ClearAll,
      tooltip = "Vacuum data",
    )

//    SlimIconButton(
//      onClick = { actions.sendHex("ffeeddccbbaa") },
//      icon = TablerIcons.FoldUp,
//      tooltip = "Send hex",
//    )

//    SlimIconButton(
//      onClick = {
//        events.post(Event.Level.Info, "hello world", mergeable = true)
//      },
//      icon = TablerIcons.MessageReport,
//      tooltip = "Post event",
//    )

    // toggle simulation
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
              imageVector = TablerIcons.HexagonOff,
              contentDescription = null,
              tint = Colors.idle,
            )
          } else {
            Icon(
              modifier = Modifier.size(Sizes.icon),
              imageVector = TablerIcons.Hexagon,
              contentDescription = null,
              tint = Colors.active,
            )
          }
        }
      }
    }

    // toggle upload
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

//    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Sizes.interactive) {
//      IconButton(
//        onClick = {
//          updateUiState(if (uiState.modal != Modal.Events) Modal.Events else Modal.None)
//        },
//        modifier =
//          Modifier.size(Sizes.interactive).background(
//            color = if (uiState.modal != Modal.Events) Color.Unspecified else Colors.background,
//            shape = RectangleShape,
//          ),
//      ) {
//        Crossfade(targetState = uiState.modal == Modal.Events) { enabled ->
//          if (enabled) {
//            Icon(
//              modifier = Modifier.size(Sizes.icon),
//              imageVector = TablerIcons.ReceiptOff,
//              contentDescription = null,
//              tint = Colors.active,
//            )
//          } else {
//            Icon(
//              modifier = Modifier.size(Sizes.icon),
//              imageVector = TablerIcons.Receipt,
//              contentDescription = null,
//              tint = Colors.idle,
//            )
//          }
//        }
//      }
//    }

    SlimIconButton(
      onClick = {
        scope.launch {
          val preset = jsonSerde.decodeFromString<Preset>(readJsonFile("preset"))
          events.notify(message = "$preset")
        }
      },
      icon = TablerIcons.FileUpload,
      tooltip = "load predefined",
    )
  }
}
