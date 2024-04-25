package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.ui.FormDialog
import compose.icons.FontAwesomeIcons
import compose.icons.fontawesomeicons.Solid
import compose.icons.fontawesomeicons.solid.AngleDoubleDown

@Composable
fun RfPara(
  para: MessageRecvRfPara,
  modifier: Modifier = Modifier,
  enqueue: (MessageContent) -> Unit = {},
) {
  val showDialog = remember { MutableTransitionState(false) }
  IconButton({
    showDialog.targetState = true
  }) {
    Icon(
      imageVector = FontAwesomeIcons.Solid.AngleDoubleDown,
      "fetch settings",
      modifier = Modifier.size(24.dp),
    )
  }

  AnimatedVisibility(showDialog) {
    FormDialog(
      "Cell Config",
      para,
      toggle = { showDialog.targetState = it },
      action = {},
      cancel = {},
      modifier = modifier,
    ) { oldValue, updateValue ->
      var dirty by remember { mutableStateOf(oldValue) }
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          //              text = stringResource(R.string.label_records_criteria_imsi),
          text = "Band",
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        TextField(
          value = oldValue.eutraBand.note,
          onValueChange = {
//            dirty = dirty.copy(eutraBand = Band.B1)
          },
        )
      }
      Row {
        Text(
          text =
            "Attention: The device will reboot if the sysmode successful changed. " +
              "You might need to re-configure station work mode, and/or the blacklist. ",
        )
      }
    }
  }
}
