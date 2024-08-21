package com.wanontech.dimo.ui.history

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MetricWithSubjectSummary
import com.wanontech.dimo.patternTimeOnly
import compose.icons.TablerIcons
import compose.icons.tablericons.UserPlus
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toJavaLocalDateTime
import kotlinx.datetime.toLocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun MetricSummaryItem(
  summary: MetricWithSubjectSummary,
  saveAsSubject: (String) -> Unit,
  onSelect: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier.clickable {
        onSelect(summary.ein)
      },
    horizontalArrangement = Arrangement.spacedBy(4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text =
        DateTimeFormatter
          .ofPattern(patternTimeOnly)
          .format(
            summary.lastT.toLocalDateTime(TimeZone.currentSystemDefault()).toJavaLocalDateTime(),
          ),
      style = MaterialTheme.typography.bodyLarge,
      color = MaterialTheme.colorScheme.onSurface,
    )

    BadgedBox(
      badge = {
        Badge(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
          Text(
            text = summary.total.toString(),
            modifier = Modifier,
          )
        }
      },
    ) {
      Text(
        text = summary.ein,
        style = MaterialTheme.typography.bodyLarge,
        fontFamily = FontFamily.SansSerif,
        modifier = Modifier.padding(4.dp),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
    Spacer(Modifier.weight(1f))
    if (summary.subject == null) {
      Icon(
        imageVector = TablerIcons.UserPlus,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurface,
        modifier =
          Modifier
            .size(20.dp)
            .clickable {
              saveAsSubject(summary.ein)
            },
      )
    }
  }
}
