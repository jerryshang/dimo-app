@file:Suppress("ktlint:standard:filename")

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.domain.ArfcnState
import com.wanontech.dimo.domain.Module
import com.wanontech.dimo.module.PollingState
import com.wanontech.dimo.ui.beta.CellConfigInvoker
import com.wanontech.dimo.ui.beta.DuplexModeDialog
import com.wanontech.dimo.ui.components.FormDialog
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
    module =
      Module.ModuleBeta(
        active = false,
        lastSeen = Clock.System.now(),
        arfcnState = ArfcnState.None,
      ),
    enqueue = {},
    prefs = UserPreferences(),
    updatePrefs = {},
    pollingState = PollingState.None,
    updatePollingState = {},
  )
}

@Composable
@Preview
fun PreviewDuplexModeDialog() {
  DuplexModeDialog(module = Module.ModuleBeta.None)
}
