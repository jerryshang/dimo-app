package com.wanontech.dimo.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.ModuleType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun ModuleStandby(
  updateModuleType: (ModuleType) -> Unit,
  modifier: Modifier,
) {
  val types = setOf(ModuleType.ALPHA, ModuleType.BETA)
  SingleChoiceSegmentedButtonRow(modifier = modifier) {
    types.forEachIndexed { index, selected ->
      SegmentedButton(
        shape = SegmentedButtonDefaults.itemShape(index = index, count = types.size),
        onClick = { updateModuleType(selected) },
        selected = false,
      ) {
        Text(text = selected.name)
      }
    }
  }
}
