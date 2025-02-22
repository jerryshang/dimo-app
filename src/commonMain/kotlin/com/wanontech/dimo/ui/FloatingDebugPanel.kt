package com.wanontech.dimo.ui

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.Black
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.board.MockMode
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_purge_metrics
import com.wanontech.dimo.resources.title_purge_metrics
import dev.tireless.meh.ConfirmationModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.ToggleIconButton
import dev.tireless.meh.theme.ControlSize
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
            color = Black.copy(alpha = 0.3f),
            shape = CircleShape,
          ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceAround,
    ) {
      // vacuum data
      val showConfirm = remember { MutableTransitionState(false) }
      MonoIconButton(
        onClick = { showConfirm.targetState = true },
        icon = "clean",
        size = ControlSize.Medium,
        gap = GapSize.Compact,
      )
      ConfirmationModal(
        visible = showConfirm.targetState,
        title = stringResource(Res.string.title_purge_metrics),
        content = stringResource(Res.string.prompt_purge_metrics),
        onDismiss = { showConfirm.targetState = false },
        onConfirm = vm::vacuum,
        danger = true,
      )

      ToggleIconButton(
        onClick = {
          updateBoardConfig(boardConfig.copy(mockMode = it))
        },
        state = boardConfig.mockMode,
        on = Pair(MockMode.Demonstration, "stop"),
        off = Pair(MockMode.Disabled, "play"),
        gap = GapSize.Compact,
      )

      ToggleIconButton(
        onClick = {
          updatePrefs(prefs.copy(cloudData = prefs.cloudData.copy(enabled = !prefs.cloudData.enabled)))
        },
        state = prefs.cloudData.enabled,
        on = Pair(true, "cloud--offline"),
        off = Pair(false, "cloud"),
        gap = GapSize.Compact,
      )

      ToggleIconButton(
        onClick = {
          updatePrefs(prefs.copy(ui = prefs.ui.copy(showOutline = !prefs.ui.showOutline)))
        },
        state = prefs.ui.showOutline,
        on = Pair(true, "border--full"),
        off = Pair(false, "border--none"),
        gap = GapSize.Compact,
      )
    }
  }
}
