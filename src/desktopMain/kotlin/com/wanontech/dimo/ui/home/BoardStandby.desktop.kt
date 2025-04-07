package com.wanontech.dimo.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalSetBoardType
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.prefs.string
import dev.tireless.meh.Button
import dev.tireless.meh.ButtonType
import dev.tireless.meh.theme.Spacing
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun BoardStandby(modifier: Modifier) {
  val setBoardType = LocalSetBoardType.current
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(Spacing.spacing01),
    modifier = modifier,
  ) {
    MountableType.mockable.forEachIndexed { _, selected ->
      Button(
        text = stringResource(selected.string()),
        buttonType = ButtonType.Secondary,
        onClick = {
          setBoardType(selected)
          updatePrefs(prefs.copy(engineering = prefs.engineering.copy(mockBoardType = selected)))
        },
      )
    }
  }
}
