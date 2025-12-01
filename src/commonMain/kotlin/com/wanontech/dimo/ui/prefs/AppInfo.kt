package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.wanontech.dimo.buildInfo
import com.wanontech.dimo.defaults
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_quit
import com.wanontech.dimo.resources.copyright
import com.wanontech.dimo.resources.label_prefs_build
import com.wanontech.dimo.resources.label_prefs_copyright
import com.wanontech.dimo.shutdown
import com.wanontech.dimo.ui.LocalCheckForUpdates
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import dev.tireless.meh.FormLabel
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography.body01
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import java.util.concurrent.atomic.AtomicInteger

@Composable
fun AppInfo(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val updateUiState = LocalUpdateUiState.current
  val checkForUpdates = LocalCheckForUpdates.current
  val threshold = 5
  val timeWindow = 2000L
  val clickCounter = remember { AtomicInteger(0) }
  val coroutineScope = rememberCoroutineScope()
  val job = remember { mutableStateOf<Job?>(null) }

  Column(
    modifier = modifier.semantics { contentDescription = "app info" },
    verticalArrangement = Arrangement.spacedBy(Spacing.spacing07),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth(),
    ) {
      FormLabel(text = stringResource(Res.string.label_prefs_build))
      Spacer(Modifier.height(Spacing.spacing03))
      Text(
        text = buildInfo(),
        size = ControlSize.Small,
        style = body01,
        color = MehTheme.colors.textSecondary,
        modifier =
          Modifier
            .clickable(enabled = defaults.featEngineering && !prefs.engineering.engineeringEnabled) {
              val count = clickCounter.incrementAndGet()

              job.value?.cancel()

              job.value =
                coroutineScope.launch {
                  delay(timeWindow)
                  clickCounter.set(0)
                }

              if (count >= threshold) {
                updatePrefs(prefs.copy(engineering = prefs.engineering.copy(engineeringEnabled = true)))
                clickCounter.set(0)
                job.value?.cancel()
              }
            },
      )
    }

    Column(
      modifier = Modifier.fillMaxWidth(),
    ) {
      FormLabel(text = stringResource(Res.string.label_prefs_copyright))
      Spacer(Modifier.height(Spacing.spacing03))
      Text(
        text = stringResource(Res.string.copyright),
        size = ControlSize.Small,
        style = body01,
        color = MehTheme.colors.textSecondary,
      )
    }

    Spacer(Modifier.weight(1.0f))

    Row(
      modifier = Modifier.fillMaxWidth().height(ControlSize.Medium.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.End,
    ) {
      if (defaults.updater.featEnabled) {
        MonoIconButton(
          onClick = {
            updateUiState(Modal.None)
            checkForUpdates()
          },
          icon = "update-now",
          iconSize = IconSize.Expressive,
          size = ControlSize.Medium,
          gap = GapSize.Compact,
        )
        Spacer(Modifier.size(Spacing.spacing04))
      }
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { shutdown() },
      ) {
        SvgIcon(
          name = "power",
          size = IconSize.Small,
          tint = MehTheme.colors.supportError,
        )
        Spacer(Modifier.size(Spacing.spacing02))
        Text(
          text = stringResource(Res.string.action_quit),
          style = MehTheme.typography.label02,
          color = MehTheme.colors.supportError,
        )
      }
    }
  }
}
