package com.wanontech.dimo.ui

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MountableType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
actual fun ModuleStandby(
  updateModuleType: (MountableType) -> Unit,
  modifier: Modifier,
) {
  val types = setOf(MountableType.Tdd, MountableType.Fdd, MountableType.Beta)
  SingleChoiceSegmentedButtonRow(modifier = modifier) {
    types.forEachIndexed { index, selected ->
      SegmentedButton(
        selected = false,
        onClick = { updateModuleType(selected) },
        shape =
          SegmentedButtonDefaults.itemShape(
            index = index,
            count = types.size,
            baseShape = MaterialTheme.shapes.extraSmall,
          ),
        colors =
          SegmentedButtonDefaults.colors().copy(
            activeContainerColor = MaterialTheme.colorScheme.inverseSurface,
            inactiveContainerColor = MaterialTheme.colorScheme.inversePrimary,
          ),
        border = SegmentedButtonDefaults.borderStroke(color = MaterialTheme.colorScheme.outline),
      ) {
        Text(text = selected.name, color = MaterialTheme.colorScheme.onPrimaryContainer)
      }
    }
  }
}
