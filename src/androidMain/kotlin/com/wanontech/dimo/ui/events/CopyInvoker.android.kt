package com.wanontech.dimo.ui.events

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.ui.theme.Colors
import compose.icons.TablerIcons
import compose.icons.tablericons.Copy
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@Composable
actual fun CopyInvoker(
  events: List<Event>,
  modifier: Modifier,
) {
  val context = LocalContext.current
  val clipboardManager =
    remember { context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager }

  Icon(
    imageVector = TablerIcons.Copy,
    contentDescription = null,
    tint = Colors.Neutral.elementActive,
    modifier =
      Modifier
        .size(24.dp)
        .clickable {
          val clip =
            ClipData.newPlainText(
              "label",
              events.joinToString("\n") {
                "${it.t.toLocalDateTime(TimeZone.currentSystemDefault())}: ${it.message}"
              },
            )
          clipboardManager.setPrimaryClip(clip)
          Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
        }.padding(2.dp),
  )
}
