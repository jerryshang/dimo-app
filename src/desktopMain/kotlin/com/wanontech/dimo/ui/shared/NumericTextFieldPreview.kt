package com.wanontech.dimo.ui.shared

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Preview
@Composable
fun NumericTextFieldPreview() {
  NumericTextField(
    value = "numeric text field",
    onValueChange = {},
    modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outline).padding(8.dp),
  )
}
