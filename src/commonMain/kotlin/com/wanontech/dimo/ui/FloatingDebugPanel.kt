package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.board.MockMode
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.ButtonSize
import dev.tireless.meh.theme.CarbonTheme
import dev.tireless.meh.theme.LocalTheme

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

  CompositionLocalProvider(LocalTheme provides CarbonTheme) {
    // vacuum data
    Row(
      modifier =
        modifier
          .background(
            color = Color.Black.copy(alpha = 0.6f),
            shape = RectangleShape,
          ),
//        .padding(horizontal = Sizes.blockPadding)
      //        .border(
//          width = 1.dp,
//          color = Color.White,
//          shape = MaterialTheme.shapes.extraSmall,
//        ).padding(horizontal = Sizes.blockPadding)
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceAround,
    ) {
      MonoIconButton(
        onClick = { actions.vacuumData() },
        icon = "clean",
        size = ButtonSize.Medium,
        dense = true,
//      modifier = Modifier.size(36.dp),
      )

      ToggleIconButton(
        onClick = {
          updateBoardConfig(boardConfig.copy(mockMode = it))
        },
        state = boardConfig.mockMode,
        on = Pair(MockMode.Demonstration, "stop"),
        off = Pair(MockMode.Disabled, "play"),
//      modifier = Modifier.border(1.dp, Color.Blue),
        dense = true,
      )

      ToggleIconButton(
        onClick = {
          updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(enabled = !prefs.cloudData.enabled)))
        },
        state = prefs.cloudData.enabled,
        on = Pair(true, "cloud"),
        off = Pair(false, "cloud--offline"),
//      modifier = Modifier.border(1.dp, Color.Blue),
        dense = true,
      )
    }
  }
}
