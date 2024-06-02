package com.wanontech.dimo.ui.metric

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.ui.components.SlimTextField
import compose.icons.TablerIcons
import compose.icons.tablericons.Cloud
import compose.icons.tablericons.DeviceFloppy
import compose.icons.tablericons.Inbox
import compose.icons.tablericons.UserX

@Composable
fun TargetEdit(
  target: Target,
  saveTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  maxExceeded: Boolean,
  modifier: Modifier = Modifier,
) {
  val pattern = remember { Regex("^\\d*\$") }
  var current by remember { mutableStateOf(target) }
  var dirty by remember { mutableStateOf(false) }

  Row(
    modifier = modifier.fillMaxWidth().padding(4.dp),
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Icon(
      imageVector =
        if (target.source == Target.TargetSource.Managed) {
          TablerIcons.Cloud
        } else {
          TablerIcons.Inbox
        },
      contentDescription = null,
      modifier = Modifier.requiredSize(24.dp),
      tint = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Spacer(modifier = Modifier.requiredWidth(4.dp))
    SlimTextField(
      value = current.ein,
      onValueChange = {
        if (it.matches(pattern)) {
          current = current.copy(ein = it)
          dirty = true
        }
      },
      modifier = Modifier.requiredWidth(240.dp),
      readOnly = current.source == Target.TargetSource.Managed,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    SlimTextField(
      value = current.note ?: "",
      onValueChange = {
        current = current.copy(note = it)
        dirty = true
      },
      modifier = Modifier.weight(1.0f),
    )

    Checkbox(
      checked = current.active,
      onCheckedChange = {
        current = current.copy(active = it)
        saveTarget(current)
      },
      modifier = Modifier.requiredSize(32.dp),
      enabled = current.active || !maxExceeded,
    )

    IconButton(
      onClick = {
        saveTarget(current)
        dirty = false
      },
      modifier = Modifier.requiredSize(32.dp),
      enabled = dirty,
    ) {
      Icon(imageVector = TablerIcons.DeviceFloppy, contentDescription = null)
    }
    IconButton(
      onClick = {
        dirty = false
        deleteTarget(current)
      },
      modifier = Modifier.requiredSize(32.dp),
      enabled = current.source != Target.TargetSource.Managed,
    ) {
      Icon(imageVector = TablerIcons.UserX, contentDescription = null)
    }
  }
}
