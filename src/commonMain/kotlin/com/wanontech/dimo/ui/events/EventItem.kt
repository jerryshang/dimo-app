package com.wanontech.dimo.ui.events

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wanontech.dimo.Event
import com.wanontech.helper.ts

@Composable
fun EventItem(
  event: Event,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val targetColor = event.type.color()
    Text(
      text = event.t.ts,
      color = targetColor,
      style = MaterialTheme.typography.labelSmall,
      textAlign = TextAlign.Start,
      lineHeight = 12.sp,
      letterSpacing = 0.sp,
      fontFamily = FontFamily.Monospace,
      modifier = Modifier.requiredWidth(84.dp),
    )

    Spacer(Modifier.requiredWidth(4.dp))
    Text(
      text = event.message,
      color = targetColor,
      style = MaterialTheme.typography.labelSmall,
      lineHeight = 12.sp,
      fontFamily = FontFamily.SansSerif,
    )

    Spacer(Modifier.weight(1.0f))
    if (event.repeats > 1) {
      Badge(containerColor = MaterialTheme.colorScheme.surfaceContainer) { Text(text = event.repeats.toString()) }
    }
  }
}
