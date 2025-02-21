package com.wanontech.dimo.ui.home.widget

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.wanontech.dimo.domain.EinCount
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Screen
import com.wanontech.dimo.ui.theme.Sizes
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Typography.heading04

@Composable
fun CapturesIndicator(
  einCount: EinCount,
  style: TextStyle = heading04,
  modifier: Modifier = Modifier,
) {
  val updateUi = LocalUpdateUiState.current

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
    )
    Text(
      text = "/",
      style = style,
      modifier = Modifier.padding(Sizes.blockPadding),
    )
    Text(
      text = einCount.count.toString(),
      style = style,
    )
  }
}
