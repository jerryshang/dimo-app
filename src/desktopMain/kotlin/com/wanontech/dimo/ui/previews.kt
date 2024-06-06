@file:Suppress("ktlint:standard:filename")

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.ui.FormDialog
import com.wanontech.dimo.ui.beta.DuplexModeDialog
import kotlinx.datetime.Clock

@Composable
@Preview
fun PreviewFormDialog() {
  FormDialog("title", "old", {}, { }) {
    Text("row")
  }
}

@Composable
@Preview
fun PreviewServingCellCfgInfoDialog() {
  CellConfigInvoker(
    module = Module.ModuleBeta(active = false, lastSeen = Clock.System.now()),
    enqueue = {},
    prefs = UserPreferences(),
    updatePrefs = {},
    rotation = true,
    updateRotation = {},
  )
}

@Composable
@Preview
fun PreviewDuplexModeDialog() {
  DuplexModeDialog(mode = SysMode.TDD)
}
