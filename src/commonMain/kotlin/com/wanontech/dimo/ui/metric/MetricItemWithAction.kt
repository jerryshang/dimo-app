package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_subject_note_null
import com.wanontech.helper.time
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.Colors.textSecondary
import dev.tireless.meh.theme.LocalBorder
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource

@Composable
fun MetricItemWithAction(
  metric: Metric,
  onClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.clickable { onClick() },
    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03.dp),
    verticalAlignment = Alignment.Top,
  ) {
    Text(text = metric.t.time, style = Typography.label02, color = textPrimary)

    Column(modifier = LocalBorder.current then modifier.weight(1.0f)) {
      Text(text = metric.ein, style = Typography.label02, color = textPrimary)
      metric.subject?.let {
        Box(modifier = Modifier.size(Spacing.spacing02.dp))
        Text(
          text =
            if (it.note.isNullOrBlank()
            ) {
              stringResource(Res.string.label_subject_note_null)
            } else {
              it.note
            },
          style =
            if (it.note.isNullOrBlank()) {
              Typography.label01.copy(fontStyle = FontStyle.Italic)
            } else {
              Typography.label01
            },
          color = textSecondary,
        )
      }
    }
  }
}
