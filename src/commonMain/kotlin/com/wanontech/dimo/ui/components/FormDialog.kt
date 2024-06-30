package com.wanontech.dimo.ui.components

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_abort
import com.wanontech.dimo.resources.action_apply
import com.wanontech.dimo.resources.action_reset
import org.jetbrains.compose.resources.stringResource

@Composable
fun <T> FormDialog(
  title: String,
  initial: T,
  action: (T) -> Unit,
  cancel: () -> Unit,
  modifier: Modifier = Modifier,
  instantly: Boolean = false,
  content: @Composable (v: T) -> Unit,
) {
  var current by remember { mutableStateOf(initial) }
  Dialog(
    onDismissRequest = {
      cancel()
    },
    properties =
      DialogProperties(
        dismissOnBackPress = instantly,
        dismissOnClickOutside = instantly,
        usePlatformDefaultWidth = false,
      ),
  ) {
    Surface(
      shape = MaterialTheme.shapes.small,
      color = MaterialTheme.colorScheme.surfaceContainer,
      modifier = modifier.width(640.dp).heightIn(min = 240.dp, max = 400.dp),
    ) {
      Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        // dialog title
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .requiredHeight(48.dp)
              .padding(vertical = 8.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
          )
        }
        // form
        Column(
          modifier =
            Modifier
              .verticalScroll(rememberScrollState())
              .weight(1.0f),
        ) {
          content(current)
        }
        if (!instantly) {
          // action buttons
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .requiredHeight(60.dp)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            TextButton(
              onClick = {
                cancel()
              },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Text(stringResource(Res.string.action_abort))
            }
            Spacer(modifier = Modifier.weight(1.0f))
            TextButton(
              onClick = { current = initial },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Text(stringResource(Res.string.action_reset))
            }
            TextButton(
              onClick = {
                action(current)
                cancel()
              },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Text(stringResource(Res.string.action_apply))
            }
          }
        }
      }
    }
  }
}
