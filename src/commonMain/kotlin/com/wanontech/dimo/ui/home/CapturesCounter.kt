package com.wanontech.dimo.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.ui.LocalSwitchScreen
import com.wanontech.dimo.ui.ScreenState

@Composable
fun CapturesCounter(
  captures: List<EinSummary>,
  modifier: Modifier = Modifier,
) {
  val switchScreen = LocalSwitchScreen.current

  Row(
    modifier =
      modifier
        .requiredHeight(28.dp)
        .clickable { switchScreen(ScreenState.History(true)) },
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.End,
  ) {
    Text(
      text = captures.size.toString(),
      style = MaterialTheme.typography.titleSmall,
      fontFamily = FontFamily.SansSerif,
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = "/",
      color = MaterialTheme.colorScheme.onSurface,
    )
    Text(
      text = captures.fold(0) { acc, s -> acc + s.total }.toString(),
      style = MaterialTheme.typography.titleSmall,
      fontFamily = FontFamily.SansSerif,
      color = MaterialTheme.colorScheme.onSurface,
    )
  }
}
