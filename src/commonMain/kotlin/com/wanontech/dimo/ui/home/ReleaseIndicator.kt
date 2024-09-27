package com.wanontech.dimo.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_abort
import com.wanontech.dimo.resources.action_confirm
import com.wanontech.dimo.resources.prompt_update
import com.wanontech.dimo.resources.title_updater
import com.wanontech.dimo.ui.LocalReleaseState
import com.wanontech.dimo.ui.LocalUpdateReleaseState
import com.wanontech.dimo.ui.components.ScreenModal
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Sizes.dialogBarHeight
import com.wanontech.dimo.ui.theme.Types
import com.wanontech.dimo.update.ReleaseProgress
import compose.icons.TablerIcons
import compose.icons.tablericons.Windmill
import compose.icons.tablericons.X
import org.jetbrains.compose.resources.stringResource

@Composable
fun ReleaseIndicator(modifier: Modifier = Modifier) {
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
      SlimIconButton(
        icon = TablerIcons.Windmill,
        tint = Colors.information,
        tooltip = "new version",
        onClick = {
          showConfirm = true
        },
      )
    }
  }

  AnimatedVisibility(showIndicator && showConfirm) {
    ScreenModal(modifier = Modifier.height(160.dp)) {
      Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
      ) {
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .background(color = Colors.Dark.background)
              .requiredHeight(dialogBarHeight),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            imageVector = TablerIcons.Windmill,
            contentDescription = null,
            tint = Colors.Dark.active,
            modifier = Modifier.padding(Sizes.colGutter).size(Sizes.icon),
          )
          Text(
            text = stringResource(Res.string.title_updater),
            style = Types.dialog,
            color = Colors.Dark.active,
            modifier = Modifier.padding(Sizes.colGutter),
          )

          Spacer(Modifier.weight(1.0f))

          SlimIconButton(
            onClick = {
              showConfirm = false
            },
            icon = TablerIcons.X,
            tint = Colors.Dark.idle,
          )
        }

        HorizontalDivider(
          thickness = 1.dp,
        )

        Column(modifier = Modifier.fillMaxSize().padding(Sizes.containerPadding)) {
          Row(
            modifier = Modifier.fillMaxWidth().weight(1.0f),
            verticalAlignment = Alignment.Top,
          ) {
            Text(
              text = stringResource(Res.string.prompt_update, release.file?.name ?: ""),
              modifier = Modifier.fillMaxWidth(),
              style = MaterialTheme.typography.titleMedium,
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(onClick = {
              showIndicator = false
              showConfirm = false
            }) {
              Text(text = stringResource(Res.string.action_abort))
            }
            TextButton(onClick = {
              showIndicator = false
              showConfirm = false
              updateRelease(release.copy(progress = ReleaseProgress.Ready))
            }) {
              Text(text = stringResource(Res.string.action_confirm))
            }
          }
        }
      }
    }
  }
}
