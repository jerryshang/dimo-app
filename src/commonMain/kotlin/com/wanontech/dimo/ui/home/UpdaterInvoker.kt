package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.wanontech.dimo.resources.action_update_download
import com.wanontech.dimo.resources.label_update_build_type
import com.wanontech.dimo.resources.label_update_none
import com.wanontech.dimo.resources.label_update_released_at
import com.wanontech.dimo.resources.label_update_size
import com.wanontech.dimo.resources.prompt_update_select
import com.wanontech.dimo.resources.title_updater
import com.wanontech.dimo.ui.LocalReleaseState
import com.wanontech.dimo.ui.LocalUpdateReleaseState
import com.wanontech.dimo.update.ReleaseProgress
import com.wanontech.dimo.update.ReleaseState
import com.wanontech.dimo.update.UpdateInfo
import dev.tireless.meh.Button
import dev.tireless.meh.ButtonType
import dev.tireless.meh.CheckOption
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.PassiveModal
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import dev.tireless.meh.theme.sizeModalFit
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.ExperimentalTime

@Composable
fun UpdaterInvoker(modifier: Modifier = Modifier) {
  val release = LocalReleaseState.current
  val updateRelease = LocalUpdateReleaseState.current
  var showDialog by remember { mutableStateOf(false) }

  val shouldShow = release.available.isNotEmpty() || release.progress !is ReleaseProgress.Idle

  if (shouldShow) {
    MonoIconButton(
      onClick = { showDialog = true },
      icon = "update-now",
      iconSize = IconSize.Expressive,
      gap = GapSize.Compact,
      modifier = modifier,
    )
  }

  UpdateChooserModal(
    visible = showDialog && release.available.isNotEmpty(),
    release = release,
    onDismiss = { showDialog = false },
    onConfirm = { selection ->
      showDialog = false
      updateRelease(
        release.copy(
          selected = selection,
          progress = ReleaseProgress.Ready,
        ),
      )
    },
  )
}

@Composable
private fun UpdateChooserModal(
  visible: Boolean,
  release: ReleaseState,
  onDismiss: () -> Unit,
  onConfirm: (UpdateInfo) -> Unit,
) {
  if (!visible) {
    return
  }

  var selection by remember(release) {
    mutableStateOf(release.selected ?: release.available.firstOrNull())
  }

  PassiveModal(
    visible = visible,
    title = stringResource(Res.string.title_updater),
    label = stringResource(Res.string.prompt_update_select),
    onDismiss = {
      selection = release.selected ?: release.available.firstOrNull()
      onDismiss()
    },
    scroll = false,
    modifier = Modifier.width(sizeModalFit),
  ) {
    if (release.available.isEmpty()) {
      Text(
        text = stringResource(Res.string.label_update_none),
        style = Typography.body01,
        color = MehTheme.colors.textSecondary,
      )
      return@PassiveModal
    }

    LazyColumn(
      modifier = Modifier.fillMaxWidth().requiredHeightIn(min = 120.dp, max = 240.dp),
      verticalArrangement = Arrangement.spacedBy(Spacing.spacing03),
    ) {
      items(release.available, key = { it.versionName }) { info ->
        UpdateOptionRow(
          info = info,
          selected = selection?.versionName == info.versionName,
          onSelect = { selection = info },
        )
      }
    }

    Spacer(modifier = Modifier.height(Spacing.spacing05))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(Spacing.spacing04),
    ) {
      Button(
        text = stringResource(Res.string.action_abort),
        onClick = { onDismiss() },
        buttonType = ButtonType.Secondary,
        size = ControlSize.Large,
        modifier = Modifier.weight(1f),
      )
      Button(
        text = stringResource(Res.string.action_update_download),
        onClick = {
          selection?.let { onConfirm(it) }
        },
        buttonType = ButtonType.Primary,
        size = ControlSize.Large,
        modifier = Modifier.weight(1f),
        enabled = selection != null,
      )
    }
  }
}

@Composable
private fun UpdateOptionRow(
  info: UpdateInfo,
  selected: Boolean,
  onSelect: () -> Unit,
) {
  Row(
    modifier =
      Modifier
        .fillMaxWidth()
        .background(if (selected) MehTheme.colors.layer02 else MehTheme.colors.layer01)
        .clickable { onSelect() }
        .padding(vertical = Spacing.spacing03),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    CheckOption(
      isSelected = selected,
      onClick = onSelect,
      color = MehTheme.colors.iconPrimary,
      modifier = Modifier.padding(horizontal = Spacing.spacing04),
    )

    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = info.versionName,
        style = Typography.heading04,
        color = MehTheme.colors.textPrimary,
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing04),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = "${stringResource(Res.string.label_update_build_type)} ${info.buildType.uppercase()}",
          style = Typography.label02,
          color = MehTheme.colors.textSecondary,
        )
        Text(
          text = "${stringResource(Res.string.label_update_size)} ${formatSizeLabel(info)}",
          style = Typography.label02,
          color = MehTheme.colors.textSecondary,
        )
      }
      Text(
        text = "${stringResource(Res.string.label_update_released_at)} ${formatTimestampLabel(info)}",
        style = Typography.label02,
        color = MehTheme.colors.textHelper,
      )
    }
  }
}

private fun formatSizeLabel(info: UpdateInfo): String {
  val sizeBytes = info.sizeBytes ?: return "-"
  if (sizeBytes <= 0) return "-"
  val mb = sizeBytes / 1024.0 / 1024.0
  val rounded = (mb * 10).roundToInt() / 10.0
  return if (rounded % 1.0 == 0.0) {
    "${rounded.toInt()} MB"
  } else {
    "$rounded MB"
  }
}

@OptIn(ExperimentalTime::class)
private fun formatTimestampLabel(info: UpdateInfo): String {
  val epoch = info.lastModifiedEpochMillis ?: return "-"
  if (epoch <= 0) return "-"
  val local = Instant.fromEpochMilliseconds(epoch).toLocalDateTime(TimeZone.currentSystemDefault())
  val month = local.monthNumber.pad2()
  val day = local.dayOfMonth.pad2()
  val hour = local.hour.pad2()
  val minute = local.minute.pad2()
  return "${local.year}-$month-$day $hour:$minute"
}

private fun Int.pad2(): String = toString().padStart(2, '0')
