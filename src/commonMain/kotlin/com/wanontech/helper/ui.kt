@file:Suppress("ktlint:standard:filename")

import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

fun Modifier.bottomSeparator(): Modifier =
  drawWithContent {
    drawContent()
    val borderWidth: Dp = 1.dp
    val inset = 4.dp

    drawLine(
      color = Color.DarkGray,
      start = Offset(x = inset.toPx(), y = size.height - borderWidth.toPx()),
      end = Offset(x = size.width - inset.toPx(), y = size.height - borderWidth.toPx()),
      strokeWidth = borderWidth.toPx(),
    )
  }
