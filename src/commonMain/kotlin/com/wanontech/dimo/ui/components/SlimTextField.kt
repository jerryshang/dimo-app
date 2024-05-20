package com.wanontech.dimo.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SlimTextField(
  value: Any?,
  onValueChange: (String) -> Unit,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  readOnly: Boolean = false,
  keyboardOptions: KeyboardOptions = KeyboardOptions(),
) {
  val interactionSource = remember { MutableInteractionSource() }
  BasicTextField(
    value = value?.toString() ?: "",
    onValueChange = onValueChange,
    modifier = modifier.padding(4.dp),
    enabled = enabled,
    readOnly = readOnly,
    textStyle = MaterialTheme.typography.bodyMedium,
    keyboardOptions = keyboardOptions,
    singleLine = true,
  ) { innerTextField ->
    OutlinedTextFieldDefaults.DecorationBox(
      value = value?.toString() ?: "",
      visualTransformation = VisualTransformation.None,
      innerTextField = innerTextField,
      singleLine = false,
      enabled = true,
      interactionSource = interactionSource,
      contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
      colors =
        OutlinedTextFieldDefaults.colors(
          errorBorderColor = Color.Red,
          focusedBorderColor = Color.Gray,
          unfocusedBorderColor = Color.LightGray,
        ),
    )
  }
}
