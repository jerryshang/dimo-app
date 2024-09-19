package com.wanontech.dimo.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.MountableType

@Composable
expect fun ModuleStandby(
  updateModuleType: (MountableType) -> Unit,
  modifier: Modifier = Modifier,
)
