package com.wanontech.dimo.ui.components

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes

@Composable
fun ScreenModal(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  val updateUi = LocalUpdateUiState.current
  Dialog(
    onDismissRequest = { updateUi(Modal.None) },
    properties =
      DialogProperties(
        dismissOnBackPress = true,
        dismissOnClickOutside = true,
        usePlatformDefaultWidth = false,
      ),
  ) {
    Surface(
      modifier =
        modifier
          .widthIn(max = Sizes.dialogMaxWidth)
          .heightIn(max = Sizes.dialogMaxHeight),
      shape = RectangleShape,
      color = Colors.dialog,
    ) {
      content()
    }
  }
}
