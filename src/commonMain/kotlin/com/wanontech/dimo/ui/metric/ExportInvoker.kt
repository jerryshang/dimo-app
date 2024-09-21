package com.wanontech.dimo.ui.metric

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.ui.history.HistoryViewModel

@Composable
expect fun ExportInvoker(
  vm: HistoryViewModel,
  modifier: Modifier = Modifier,
)
