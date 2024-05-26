package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.domain.ModuleType
import dev.icerock.moko.resources.compose.stringResource

@Composable
actual fun ModuleStandby(
  updateModuleType: (ModuleType) -> Unit,
  modifier: Modifier,
) {
  Text(
    text = stringResource(MR.strings.prompt_no_module),
    color = MaterialTheme.colorScheme.outline,
    modifier = Modifier.width(120.dp),
  )
}
