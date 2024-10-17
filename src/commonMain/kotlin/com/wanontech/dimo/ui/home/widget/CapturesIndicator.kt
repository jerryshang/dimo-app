package com.wanontech.dimo.ui.home.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Screen
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Types

@Composable
fun CapturesIndicator(
  einCount: EinCount,
  einSummaries: List<EinSummary>,
  style: TextStyle = Types.hud,
  modifier: Modifier = Modifier,
) {
  val updateUi = LocalUpdateUiState.current
//  val total = remember(einSummaries) { einSummaries.size }
//  val count = remember(einSummaries) { einSummaries.fold(0) { acc, s -> acc + s.total } }

  Row(
    modifier =
      modifier
        .clickable { updateUi(Screen.History(true)) }
        .padding(horizontal = Sizes.colGutter),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.Center,
  ) {
    Text(
      text = einCount.total.toString(),
      style = style,
      fontFamily = FontFamily.SansSerif,
      color = Colors.Dark.emphasized,
    )
    Text(
      text = "/",
      color = Colors.Dark.emphasized,
      modifier = Modifier.padding(Sizes.blockPadding),
    )
    Text(
      text = einCount.count.toString(),
      style = style,
      fontFamily = FontFamily.SansSerif,
      color = Colors.Dark.emphasized,
    )
  }
}
