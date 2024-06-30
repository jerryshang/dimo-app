package com.wanontech.dimo.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.wanontech.dimo.domain.Target
import com.wanontech.dimo.domain.TargetSummary
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_abort
import com.wanontech.dimo.resources.action_new
import com.wanontech.dimo.resources.action_save
import com.wanontech.dimo.resources.label_target_ein
import com.wanontech.dimo.resources.label_target_note
import com.wanontech.dimo.resources.prompt_no_data
import com.wanontech.dimo.resources.title_edit_target
import com.wanontech.dimo.resources.title_targets
import com.wanontech.dimo.ui.components.SlimTextField
import org.jetbrains.compose.resources.stringResource

@Composable
fun TargetsPane(
  targetSummaries: List<TargetSummary>,
  saveTarget: (Target) -> Unit,
  deleteTarget: (Target) -> Unit,
  onItemSelect: (String) -> Unit,
  currentEin: String,
  modifier: Modifier = Modifier,
) {
  var editingTarget by remember { mutableStateOf(Target.template()) }
  val showDialog = remember { MutableTransitionState(false) }
  AnimatedVisibility(showDialog) {
    TargetEdit(
      target = editingTarget,
      onDismiss = {
        showDialog.targetState = false
        editingTarget = Target.template()
      },
      onConfirm = {
        showDialog.targetState = false
        saveTarget(it)
        editingTarget = Target.template()
      },
    )
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Top,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier =
        Modifier
          .requiredHeight(36.dp)
          .padding(horizontal = 8.dp),
    ) {
      Text(
        text = stringResource(Res.string.title_targets),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.weight(1.0f))

      TextButton(onClick = {
        editingTarget = Target.template()
        showDialog.targetState = true
      }) {
        Text(
          text = stringResource(Res.string.action_new),
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
    }

    Spacer(
      modifier =
        Modifier
          .requiredHeight(2.dp)
          .fillMaxWidth()
          .background(MaterialTheme.colorScheme.surfaceContainerLowest),
    )

    if (targetSummaries.isNotEmpty()) {
      LazyColumn(
        modifier =
          Modifier
            .fillMaxWidth()
            .weight(1.0f)
            .padding(8.dp),
      ) {
        items(targetSummaries) { summary ->
          TargetSummaryItem(
            targetSummary = summary,
            saveTarget = saveTarget,
            deleteTarget = deleteTarget,
            editTarget = {
              editingTarget = summary.target
              showDialog.targetState = true
            },
            onSelect = onItemSelect,
            modifier =
              Modifier
                .fillMaxWidth()
                .border(
                  1.dp,
                  color = if (summary.target.ein == currentEin) MaterialTheme.colorScheme.surfaceContainerLowest else Color.Transparent,
                  shape = MaterialTheme.shapes.extraSmall,
                ).padding(2.dp),
          )
        }
      }
    } else {
      Text(
        text = stringResource(Res.string.prompt_no_data),
        color = MaterialTheme.colorScheme.outlineVariant,
      )
    }
  }
}

@Composable
fun TargetEdit(
  target: Target,
  onDismiss: () -> Unit,
  onConfirm: (Target) -> Unit,
  modifier: Modifier = Modifier,
) {
  val pattern = remember { Regex("^\\d*\$") }
  var current by remember { mutableStateOf(target) }

  Dialog(
    onDismissRequest = onDismiss,
    properties =
      DialogProperties(
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        usePlatformDefaultWidth = true,
      ),
  ) {
    Surface(
      modifier = modifier,
      shape = MaterialTheme.shapes.extraSmall,
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 8.dp,
    ) {
      Column(
        modifier =
          Modifier
            .padding(16.dp)
            .wrapContentWidth()
            .wrapContentHeight(),
      ) {
        Text(
          text = stringResource(Res.string.title_edit_target),
          style = MaterialTheme.typography.titleLarge,
          modifier = Modifier.padding(bottom = 8.dp),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = stringResource(Res.string.label_target_ein),
            modifier = Modifier.requiredWidth(64.dp),
          )
          SlimTextField(
            value = current.ein,
            onValueChange = {
              if (it.matches(pattern)) {
                current = current.copy(ein = it)
              }
            },
            modifier = Modifier.requiredWidth(240.dp),
            readOnly = current.source == Target.TargetSource.Managed,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(
            text = stringResource(Res.string.label_target_note),
            modifier = Modifier.requiredWidth(64.dp),
          )
          SlimTextField(
            value = current.note ?: "",
            onValueChange = {
              current = current.copy(note = it)
            },
            modifier = Modifier.weight(1.0f),
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(onClick = onDismiss) {
            Text(text = stringResource(Res.string.action_abort))
          }
          Spacer(modifier = Modifier.width(8.dp))
          TextButton(
            onClick = {
              onConfirm(current)
            },
            enabled = target != current,
          ) {
            Text(text = stringResource(Res.string.action_save))
          }
        }
      }
    }
  }
}
