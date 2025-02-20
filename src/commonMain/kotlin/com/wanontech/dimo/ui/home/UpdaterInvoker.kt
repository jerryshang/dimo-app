package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_update
import com.wanontech.dimo.resources.title_updater
import com.wanontech.dimo.ui.LocalReleaseState
import com.wanontech.dimo.ui.LocalUpdateReleaseState
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.update.ReleaseProgress
import dev.tireless.meh.ConfirmationModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.IconSize
import org.jetbrains.compose.resources.stringResource

@Composable
fun UpdaterInvoker(modifier: Modifier = Modifier) {
  val release = LocalReleaseState.current
  val updateRelease = LocalUpdateReleaseState.current

  var showIndicator by remember(release) {
    mutableStateOf(release.file != null && release.progress == ReleaseProgress.None)
  }
  var showConfirm by remember { mutableStateOf(false) }

  if (showIndicator) {
    Row(
      modifier = modifier.padding(horizontal = Sizes.barPadding),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(Sizes.colGutter),
    ) {
      MonoIconButton(
        onClick = {
          showConfirm = true
        },
        icon = "update-now",
        iconSize = IconSize.Expressive,
        gap = GapSize.Dense,
      )
    }
  }

  ConfirmationModal(
    visible = showConfirm,
    title = stringResource(Res.string.title_updater),
    content = stringResource(Res.string.prompt_update, release.file?.name ?: ""),
    onDismiss = {
      showIndicator = false
      showConfirm = false
    },
    onConfirm = {
      showIndicator = false
      showConfirm = false
      updateRelease(release.copy(progress = ReleaseProgress.Ready))
    },
    danger = false,
  )
}
