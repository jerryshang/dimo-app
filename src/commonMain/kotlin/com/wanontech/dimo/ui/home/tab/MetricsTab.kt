package com.wanontech.dimo.ui.home.tab

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ui.LocalMetrics
import com.wanontech.dimo.ui.metric.MetricItemWithAction
import dev.tireless.meh.AutoScrollList
import dev.tireless.meh.theme.Spacing

@Composable
fun MetricsTab(
  autoScroll: Boolean = true,
  updateAutoScroll: (Boolean) -> Unit = {},
) {
  val items = LocalMetrics.current

  AutoScrollList(
    items = items,
    itemContent = { item, onItemClick ->
      MetricItemWithAction(
        metric = item,
        onClick = onItemClick,
      )
    },
    modifier = Modifier.padding(horizontal = Spacing.spacing04.dp),
    autoScroll = autoScroll,
    updateAutoScroll = updateAutoScroll,
  )
}
