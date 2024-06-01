package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.EinSummary
import nl.jacobras.humanreadable.HumanReadable

@Composable
fun CapturingItem(
  summary: EinSummary,
  action: (EinSummary) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier =
      modifier.pointerInput(Unit) {
        detectTapGestures(
          onLongPress = { action(summary) },
        )
      },
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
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
        style = MaterialTheme.typography.titleMedium,
        fontFamily = FontFamily.SansSerif,
        modifier = Modifier.padding(4.dp),
        color = MaterialTheme.colorScheme.onSurface,
      )
    }

    Text(
      text = HumanReadable.timeAgo(summary.lastLocation.t),
      style = MaterialTheme.typography.bodyMedium,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
