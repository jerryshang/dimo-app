package com.wanontech.dimo.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes

@Composable
fun TopBar(
  enqueueRaw: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.background(Colors.Dark.background, shape = RectangleShape),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    MainMenu(modifier = Modifier.width(200.dp))

    // 768-200-160-120 = 288
    BoardIndicator(
      enqueueRaw = enqueueRaw,
      modifier = Modifier.padding(horizontal = Sizes.blockPadding),
    )

    Row(
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.padding(horizontal = Sizes.blockPadding),
    ) {
      DeviceIndicator(modifier = Modifier)

      CloudIndicator(modifier = Modifier)

      VerticalDivider(
        thickness = 1.dp,
        color = Colors.divider,
        modifier = Modifier.height(28.dp).padding(start = Sizes.colGutter),
      )

      ClockBar(modifier = Modifier)

      ReleaseIndicator(modifier = Modifier)
    }
  }
}
