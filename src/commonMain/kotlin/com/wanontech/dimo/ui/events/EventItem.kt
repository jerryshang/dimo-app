package com.wanontech.dimo.ui.events

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Badge
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wanontech.dimo.Event
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types
import com.wanontech.helper.ts

@Composable
fun EventItem(
  event: Event,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.padding(horizontal = Sizes.colGutter, vertical = Sizes.rowGutter),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val targetColor = event.level.color()
    Text(
      text = event.t.ts,
      color = targetColor,
      style = Types.body,
      textAlign = TextAlign.Start,
//      lineHeight = 12.sp,
      letterSpacing = 0.sp,
      fontFamily = FontFamily.Monospace,
      modifier = Modifier.requiredWidth(120.dp),
    )

    Spacer(Modifier.width(Sizes.colGutter))

    Text(
      text = event.message,
      color = targetColor,
      style = Types.body,
//      lineHeight = 12.sp,
      fontFamily = FontFamily.SansSerif,
    )

    Spacer(Modifier.width(Sizes.colGutter))

    if (event.repeats > 1) {
      Badge(containerColor = Colors.tag) {
        Text(text = event.repeats.toString())
      }
    }
  }
}
