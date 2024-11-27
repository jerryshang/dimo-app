package com.wanontech.dimo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import io.github.aakira.napier.Napier

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComboInput(
  value: String,
  onValueChange: (String) -> Unit,
  options: List<String>,
  modifier: Modifier = Modifier,
  enabled: Boolean = true,
  filter: Boolean = false,
) {
  var expanded by remember { mutableStateOf(false) }
  var textFieldFocused by remember { mutableStateOf(false) }

  Box(modifier = modifier) {
    ExposedDropdownMenuBox(
      expanded = expanded,
      onExpandedChange = {
        if (enabled) {
          expanded = !expanded
        }
      },
    ) {
      SlimTextField(
        value = value,
        onValueChange = { newValue ->
          Napier.d("onValueChange: $newValue")
          onValueChange(newValue)
          if (!expanded) {
            expanded = true
          }
        },
        modifier =
          Modifier
            .menuAnchor(MenuAnchorType.PrimaryEditable, enabled)
            .fillMaxWidth()
//            .onFocusChanged { focusState ->
//              textFieldFocused = focusState.isFocused
//            }
            .onFocusChanged { focusState ->
              // Reset to default value if the field is empty and loses focus
              if (!focusState.isFocused && value.trim().isEmpty()) {
                onValueChange(value)
              }
            },
        enabled = enabled,
      )

      ExposedDropdownMenu(
        expanded = expanded,
        onDismissRequest = { expanded = false },
        modifier =
          Modifier
            .background(MaterialTheme.colorScheme.surface),
      ) {
        options
          .filter {
            !filter || it.contains(value, ignoreCase = true)
          }.forEach { option ->
            DropdownMenuItem(
              text = { Text(option) },
              onClick = {
                onValueChange(option)
                expanded = false
              },
            )
          }
      }
    }
  }
}
