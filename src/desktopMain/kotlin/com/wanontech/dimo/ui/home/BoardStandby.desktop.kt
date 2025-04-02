package com.wanontech.dimo.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalSetBoardType
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.prefs.string
import dev.tireless.meh.Button
import dev.tireless.meh.ButtonType
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun BoardStandby(modifier: Modifier) {
  val setBoardType = LocalSetBoardType.current
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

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
