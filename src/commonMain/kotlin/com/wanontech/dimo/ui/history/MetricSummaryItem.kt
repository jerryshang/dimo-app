package com.wanontech.dimo.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.EinSummaryWithNote
import com.wanontech.dimo.patternDatetime
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_subject_note_null
import com.wanontech.helper.dummyEin
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.Colors.textSecondary
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.stringResource
import java.time.format.DateTimeFormatter

@Composable
fun MetricSummaryItem(
  summary: EinSummaryWithNote,
  saveAsSubject: (String) -> Unit,
  selected: Boolean,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier.clickable {
        if (selected) onSelect(dummyEin) else onSelect(summary.ein)
      },
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Spacer(Modifier.size(Spacing.spacing04.dp))
    Text(
      text =
        DateTimeFormatter
          .ofPattern(patternDatetime)
          .format(
            summary.lastSeen.toLocalDateTime(TimeZone.currentSystemDefault()).toJavaLocalDateTime(),
          ),
      style = Typography.body01,
    )
    Spacer(Modifier.size(Spacing.spacing03.dp))

    Column(modifier = LocalBorder.current then Modifier.weight(1.0f)) {
      Text(text = summary.ein, style = Typography.body01, color = textPrimary)
      summary.note?.let {
        Box(modifier = Modifier.size(Spacing.spacing02.dp))
        Text(
          text =
            it.ifBlank {
              stringResource(Res.string.label_subject_note_null)
            },
          style =
            if (it.isBlank()) {
              Typography.label01.copy(fontStyle = FontStyle.Italic)
            } else {
              Typography.label01
            },
          color = textSecondary,
        )
      }
    }

    Spacer(Modifier.size(Spacing.spacing03.dp))

    Row(modifier = Modifier.width(36.dp)) {
      AnimatedVisibility(selected) {
        if (summary.note == null) {
          MonoIconButton(
            onClick = { saveAsSubject(summary.ein) },
            icon = "page--first",
            iconSize = IconSize.Expressive,
            size = ControlSize.Medium,
            gap = GapSize.Compact,
          )
        } else {
          Spacer(Modifier.width(IconSize.Expressive.dp + GapSize.Compact.dp * 2))
        }
      }
      AnimatedVisibility(!selected) {
        Text(
          text = summary.total.toString(),
          style = Typography.label01,
          modifier = Modifier.requiredWidth(36.dp),
        )
      }
    }
  }
}
