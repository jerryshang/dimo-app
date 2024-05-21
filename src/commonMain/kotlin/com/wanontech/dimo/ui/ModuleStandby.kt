package com.wanontech.dimo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.ModuleType

@Composable
expect fun ModuleStandby(
  updateModuleType: (ModuleType) -> Unit,
  modifier: Modifier = Modifier,
)
