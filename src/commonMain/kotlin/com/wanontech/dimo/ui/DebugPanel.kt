package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ui.theme.spacing03
import compose.icons.TablerIcons
import compose.icons.tablericons.ClearAll

@Composable
fun DebugPanel(modifier: Modifier = Modifier) {
  val actions = LocalActions.current
  Box(
    modifier =
      modifier
        .padding(spacing03)
        .background(
          color = Color.Black.copy(alpha = 0.3f),
          shape = MaterialTheme.shapes.extraSmall,
        ).border(
          width = 1.dp,
          color = Color.White,
          shape = MaterialTheme.shapes.extraSmall,
        ),
    contentAlignment = Alignment.Center,
  ) {
    IconButton(
      onClick = { actions.vacuumData() },
    ) {
      Icon(
        imageVector = TablerIcons.ClearAll,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.inverseOnSurface,
      )
    }
  }
}
