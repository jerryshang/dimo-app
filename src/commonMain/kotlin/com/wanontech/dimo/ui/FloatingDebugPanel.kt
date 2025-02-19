package com.wanontech.dimo.ui

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_purge_metrics
import com.wanontech.dimo.resources.title_purge_metrics
import dev.tireless.meh.DangerModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.ButtonSize
import dev.tireless.meh.theme.LocalTheme
import dev.tireless.meh.theme.MehTheme
import org.jetbrains.compose.resources.stringResource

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

  CompositionLocalProvider(LocalTheme provides MehTheme) {
    Row(
      modifier =
        modifier
          .background(
            color = Color.Black.copy(alpha = 0.6f),
            shape = RectangleShape,
          ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceAround,
    ) {
      // vacuum data
      val showConfirm = remember { MutableTransitionState(false) }
      MonoIconButton(
        onClick = { showConfirm.targetState = true },
        icon = "clean",
        size = ButtonSize.Medium,
        gap = GapSize.Dense,
      )
      DangerModal(
        isOpen = showConfirm.targetState,
        title = stringResource(Res.string.title_purge_metrics),
        onDismiss = { showConfirm.targetState = false },
        onConfirm = vm::vacuum,
      ) {
        Text(
          text = stringResource(Res.string.prompt_purge_metrics),
          style = MehTheme.typography.body01,
        )
      }

      ToggleIconButton(
        onClick = {
          updateBoardConfig(boardConfig.copy(mockMode = it))
        },
        state = boardConfig.mockMode,
        on = Pair(MockMode.Demonstration, "stop"),
        off = Pair(MockMode.Disabled, "play"),
        gap = GapSize.Dense,
      )

      ToggleIconButton(
        onClick = {
          updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(enabled = !prefs.cloudData.enabled)))
        },
        state = prefs.cloudData.enabled,
        on = Pair(true, "cloud"),
        off = Pair(false, "cloud--offline"),
        gap = GapSize.Dense,
      )
    }
  }
}
