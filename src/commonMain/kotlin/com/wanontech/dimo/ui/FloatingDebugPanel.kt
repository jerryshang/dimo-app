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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.cloud.CloudService
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.ui.components.ComboInput
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.ClearAll
import compose.icons.tablericons.CloudOff
import compose.icons.tablericons.CloudUpload
import compose.icons.tablericons.Hexagon
import compose.icons.tablericons.HexagonOff
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock

@Composable
fun FloatingDebugPanel(
  vm: AppViewModel,
  modifier: Modifier = Modifier,
) {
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

    SlimIconButton(
      onClick = {
        val cloudService = CloudService.withToken(prefs.cloud.cloudToken)
        scope.launch {
          cloudService.client.post("${prefs.cloud.cloudUrl}/cloud/metrics") {
            contentType(ContentType.Application.Json)
            setBody(listOf(Metric.None.copy(t = Clock.System.now())))
          }
        }
      },
      icon = TablerIcons.CloudUpload,
      tooltip = "Upload a metric",
    )

    var value by remember { mutableStateOf("1") }
    ComboInput(
      value = value,
      onValueChange = { value = it },
      options = listOf("1", "2", "3"),
      enabled = true,
    )
  }
}
