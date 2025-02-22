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
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.theme.Colors
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.Spacing

@Composable
fun TopBar(modifier: Modifier = Modifier) {
  Row(
    modifier = modifier.background(Colors.Dark.background, shape = RectangleShape),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    val prefs = LocalPrefs.current
    val updateUi = LocalUpdateUiState.current

    if (prefs.ui.layout == UserPreferences.Layout.Default) {
      MainMenu(modifier = Modifier.width(200.dp))
    } else {
      ClockBar(modifier = Modifier)
    }

    // 768-200-160-120 = 288
    BoardIndicator(
      modifier = Modifier.weight(1.0f).padding(horizontal = Spacing.spacing02.dp),
    )

    Row(
      horizontalArrangement = Arrangement.End,
      verticalAlignment = Alignment.CenterVertically,
//      modifier = Modifier.padding(horizontal = Sizes.blockPadding),
    ) {
      UpdaterInvoker(modifier = Modifier)

      DeviceIndicator(modifier = Modifier)

      CloudIndicator(modifier = Modifier.padding(horizontal = Spacing.spacing03.dp))

      if (prefs.ui.layout == UserPreferences.Layout.Default) {
        VerticalDivider(
          thickness = 1.dp,
          color = Colors.divider,
          modifier = Modifier.height(28.dp).padding(horizontal = Spacing.spacing02.dp),
        )

        ClockBar(modifier = Modifier)
      }

      VerticalDivider(
        thickness = 1.dp,
        color = Colors.divider,
        modifier = Modifier.height(28.dp).padding(horizontal = Spacing.spacing02.dp),
      )

      if (prefs.ui.layout == UserPreferences.Layout.Next) {
        MonoIconButton(
          onClick = { updateUi(Modal.Prefs) },
          icon = "overflow-menu--horizontal",
          iconSize = IconSize.Expressive,
          gap = GapSize.Compact,
        )
      }
    }
  }
}
