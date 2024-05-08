package com.wanontech.dimo.ui

import android.os.Bundle
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.Location
import com.wanontech.dimo.domain.Metric

@Composable
actual fun MainArea(
  metrics: List<Metric>,
  clearMetrics: () -> Unit,
  modalState: ModalState,
  updateModalState: (ModalState) -> Unit,
  movement: Pair<Location, Location>,
  terminalLocation: Location,
  modifier: Modifier,
  savedState: Any?,
) {
  val center by remember(terminalLocation) { mutableStateOf(terminalLocation) }

  Box(modifier = modifier) {
    Map(
      metrics = metrics,
      movement = movement,
      terminalLocation = center,
      modifier = Modifier.fillMaxSize(),
      savedState?.let { it as Bundle } ?: Bundle(),
    )

    val width = 280
    MetricsPanel(
      metrics = metrics,
      clearMetrics = clearMetrics,
      updateModalState = updateModalState,
      modifier =
        Modifier
          .requiredSize(width = width.dp, height = (240 + 10).dp)
          .offset(x = 20.dp, y = 40.dp)
          .background(Color(0x66FFFFFF), RoundedCornerShape(4.dp))
          .padding(horizontal = 8.dp),
    )
  }
}

@Preview
@Composable
fun PreviewMainArea() {
  MainArea(listOf(), {}, ModalState.None, {}, Pair(Location.None, Location.None), Location.None)
}
