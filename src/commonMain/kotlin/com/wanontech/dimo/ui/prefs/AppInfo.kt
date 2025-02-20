package com.wanontech.dimo.ui.prefs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.buildInfo
import com.wanontech.dimo.defaults
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_quit
import com.wanontech.dimo.resources.copyright
import com.wanontech.dimo.resources.label_prefs_about
import com.wanontech.dimo.resources.label_prefs_build
import com.wanontech.dimo.resources.label_prefs_copyright
import com.wanontech.dimo.shutdown
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import compose.icons.TablerIcons
import compose.icons.tablericons.Power
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.Colors.textSecondary
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.Typography.label02
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import java.util.concurrent.atomic.AtomicInteger

@Composable
fun AppInfo(modifier: Modifier = Modifier) {
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current
  val threshold = 5
  val timeWindow = 2000L
  val clickCounter = remember { AtomicInteger(0) }
  val coroutineScope = rememberCoroutineScope()
  val job = remember { mutableStateOf<Job?>(null) }

  Column(
    modifier = modifier.semantics { contentDescription = "app info" },
    verticalArrangement = Arrangement.spacedBy(space = Sizes.rowGutter),
  ) {
    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      PrefsSectionHeader(text = stringResource(Res.string.label_prefs_about))
    }
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_build),
        size = ControlSize.Small,
        style = label02,
        color = textPrimary,
      )
      Text(
        text = buildInfo(),
        size = ControlSize.Small,
        style = label02,
        color = textSecondary,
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

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(
        text = stringResource(Res.string.label_prefs_copyright),
        size = ControlSize.Small,
        style = label02,
        color = textPrimary,
      )
      Text(
        text = stringResource(Res.string.copyright),
        size = ControlSize.Small,
        style = label02,
        color = textSecondary,
      )
    }

    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.End,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.clickable { shutdown() },
      ) {
        Icon(
          imageVector = TablerIcons.Power,
          contentDescription = null,
          tint = Colors.error,
          modifier = Modifier.padding(Sizes.colGutter).size(Sizes.icon),
        )
        Text(
          text = stringResource(Res.string.action_quit),
          style = Types.bold,
          color = Colors.error,
        )
      }
    }
  }
}
