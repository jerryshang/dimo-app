package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import com.wanontech.dimo.board.ModuleExt
import com.wanontech.dimo.board.Operator
import com.wanontech.dimo.domain.Imsi
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.helper.positiveOrEmpty
import com.wanontech.dimo.jsonSerde
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_subject_note_null
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.stringRes
import com.wanontech.helper.dummyEarfcn
import com.wanontech.helper.time
import dev.tireless.meh.Text
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource
import kotlin.math.roundToInt
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun MetricItemWithAction(
  metric: Metric,
  onClick: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val prefs = LocalPrefs.current
  Row(
    modifier = modifier.clickable { onClick() },
    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
    verticalAlignment = Alignment.Top,
  ) {
    Text(text = metric.t.time, style = Typography.label02, color = MehTheme.colors.textPrimary)

    Column(
      verticalArrangement = Arrangement.spacedBy(Spacing.spacing02),
      modifier = MehTheme.outline then modifier.weight(1.0f),
    ) {
      Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        Text(text = metric.ein, style = Typography.label02, color = MehTheme.colors.textPrimary)
        Text(
          text = stringResource(Operator.of(Imsi.of(metric.ein)).stringRes()),
          style = Typography.label01,
          color = MehTheme.colors.textSecondary,
        )
      }
      metric.subject?.let {
        Text(
          text =
            if (it.note.isNullOrBlank()) {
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
          color = MehTheme.colors.textSecondary,
        )
      }

      Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
        metric.boardExt?.let {
          val ext = jsonSerde.decodeFromString<ModuleExt>(it)
          if (ext.type == MountableType.Gamma) {
            Text(
              text = "通道 ${ext.cellId + 1}",
              style = Typography.label02,
              color = MehTheme.colors.textSecondary,
            )

            Text(
              text = if (ext.earfcn != dummyEarfcn) ext.earfcn.toString() else " ",
              style = Typography.label01,
              color = MehTheme.colors.textSecondary,
            )
            Text(
              text = (metric.ssi * prefs.board.ssiScale.max).roundToInt().positiveOrEmpty(),
              style = Typography.label01,
              color = MehTheme.colors.textSecondary,
            )
          }
        } ?: Text(
          text = " ",
          style = Typography.label01,
          color = MehTheme.colors.textSecondary,
        )
      }
    }
  }
}
