package com.wanontech.dimo.ui.home

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.ui.LocalPrefs
import com.wanontech.dimo.ui.LocalSetBoardType
import com.wanontech.dimo.ui.LocalUpdatePrefs
import com.wanontech.dimo.ui.prefs.string
import com.wanontech.dimo.ui.theme.Colors
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors.borderSubtle01
import dev.tireless.meh.theme.Colors.textPrimary
import dev.tireless.meh.theme.Typography
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun BoardStandby(modifier: Modifier) {
  val setBoardType = LocalSetBoardType.current
  val prefs = LocalPrefs.current
  val updatePrefs = LocalUpdatePrefs.current

  SingleChoiceSegmentedButtonRow(modifier = modifier) {
    MountableType.selectable.forEachIndexed { index, selected ->
      SegmentedButton(
        selected = false,
        onClick = {
          setBoardType(selected)
          updatePrefs(prefs.copy(engineering = prefs.engineering.copy(mockBoardType = selected)))
        },
        shape =
          SegmentedButtonDefaults.itemShape(
            index = index,
            count = MountableType.selectable.size,
            baseShape = MaterialTheme.shapes.extraSmall,
          ),
        colors =
          SegmentedButtonDefaults.colors().copy(
            activeContainerColor = Colors.widget,
            activeContentColor = Colors.Dark.emphasized,
            inactiveContainerColor = Color.Transparent,
            inactiveContentColor = Colors.Dark.idle,
          ),
        border = SegmentedButtonDefaults.borderStroke(color = borderSubtle01),
      ) {
        Text(
          text = stringResource(selected.string()),
          style = Typography.body01,
          color = textPrimary,
        )
      }
    }
  }
}
