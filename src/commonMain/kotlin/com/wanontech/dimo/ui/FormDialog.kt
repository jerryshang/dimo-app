package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
fun <T> FormDialog(
  title: String,
  oldValue: T,
  action: (T) -> Unit,
  cancel: () -> Unit,
  toggle: (Boolean) -> Unit,
  modifier: Modifier = Modifier,
  content: @Composable (oldValue: T, update: (T) -> Unit) -> Unit,
) {
  var value by remember { mutableStateOf(oldValue) }
  Dialog(
    onDismissRequest = {
      cancel()
      toggle(false)
    },
    properties =
      DialogProperties(
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        usePlatformDefaultWidth = false,
      ),
  ) {
    Surface(
      shape = MaterialTheme.shapes.small,
      modifier = modifier.width(640.dp).heightIn(min = 240.dp, max = 400.dp),
    ) {
//      Box(
//        contentAlignment = Alignment.Center,
//      ) {
      Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // dialog title
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .requiredHeight(48.dp)
              .padding(vertical = 8.dp)
              .semantics {
//                  contentDescription = ctx.getString("")
              },
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
//              text = stringResource(R.string.title_records_criteria),
            text = title,
            style = MaterialTheme.typography.titleLarge,
          )
        }
        // form
        Column(
          modifier =
            Modifier.verticalScroll(rememberScrollState())
              .weight(1.0f),
        ) {
          content(value) { v -> value = v }
        }
        // action buttons
        Row(
          modifier =
            Modifier.fillMaxWidth()
              .requiredHeight(60.dp)
              .padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.End,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          TextButton(
            onClick = {
              cancel()
              toggle(false)
            },
            shape = MaterialTheme.shapes.extraSmall,
          ) {
//              Text(stringResource(R.string.action_reset))
            Text("Cancel")
          }
          Spacer(modifier = Modifier.weight(1.0f))
          TextButton(
            onClick = { value = oldValue },
            shape = MaterialTheme.shapes.extraSmall,
          ) {
//              Text(stringResource(R.string.action_reset))
            Text("Reset")
          }
          TextButton(
            onClick = {
              action(value)
              toggle(false)
            },
            shape = MaterialTheme.shapes.extraSmall,
          ) {
//              Text(text = stringResource(R.string.action_apply))
            Text("Apply")
          }
        }
      }
//      }
    }
  }
}
