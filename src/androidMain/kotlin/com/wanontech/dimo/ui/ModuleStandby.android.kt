package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MountableType
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_no_module
import org.jetbrains.compose.resources.stringResource

@Composable
actual fun ModuleStandby(
  updateModuleType: (MountableType) -> Unit,
  modifier: Modifier,
) {
  Text(
    text = stringResource(Res.string.prompt_no_module),
    color = MaterialTheme.colorScheme.outline,
    modifier = Modifier.width(120.dp),
  )
}
