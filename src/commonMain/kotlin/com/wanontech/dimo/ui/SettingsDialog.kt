package com.wanontech.dimo.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.WindowClose

@Composable
fun SettingsDialog(
  hideDialog: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Dialog(
    properties = DialogProperties(usePlatformDefaultWidth = true),
    onDismissRequest = hideDialog,
  ) {
    Surface(
      shape = RoundedCornerShape(16.dp),
      color = Color.White,
    ) {
      Box(
        contentAlignment = Alignment.Center,
      ) {
        Column(modifier = Modifier.padding(20.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Popup",
              style =
                TextStyle(
                  fontSize = 24.sp,
                  fontFamily = FontFamily.Default,
                  fontWeight = FontWeight.Bold,
                ),
            )
            Icon(
              imageVector = FontAwesomeIcons.Solid.WindowClose,
              contentDescription = "",
              modifier =
                Modifier
                  .width(32.dp)
                  .height(32.dp)
                  .clickable { hideDialog() },
            )
          }

          Box(modifier = Modifier.padding(horizontal = 48.dp)) {
            Button(
              onClick = hideDialog,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(text = "Close")
            }
          }
        }
      }
    }
  }
}
