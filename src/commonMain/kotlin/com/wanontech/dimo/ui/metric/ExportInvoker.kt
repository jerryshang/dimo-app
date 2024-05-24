package com.wanontech.dimo.ui.metric

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Metric

@Composable
expect fun ExportInvoker(
  metrics: () -> List<Metric>,
  modifier: Modifier = Modifier,
)
