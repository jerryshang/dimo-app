package com.wanontech.dimo.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.ui.theme.spacing03
import compose.icons.TablerIcons
import compose.icons.tablericons.ClearAll
import compose.icons.tablericons.Message

@Composable
fun DebugPanel(modifier: Modifier = Modifier) {
  val actions = LocalActions.current
  Row(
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
    IconButton(
      onClick = { actions.sendHex("ffeeddccbbaa") },
    ) {
      Icon(
        imageVector = TablerIcons.Message,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.inverseOnSurface,
      )
    }
  }
}
