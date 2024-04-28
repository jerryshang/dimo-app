@file:Suppress("ktlint:standard:filename")

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wanontech.dimo.module.beta.ServingCellCfgInfo
import com.wanontech.dimo.module.beta.SysMode
import com.wanontech.dimo.ui.FormDialog
import com.wanontech.dimo.ui.beta.DuplexModeDialog
import com.wanontech.dimo.ui.beta.TrackingTargetDialog

@Composable
@Preview
fun PreviewFormDialog() {
  FormDialog("title", "old", {}, {}, { println(it) }) { _, _ ->
    Text("row")
  }
}

@Composable
@Preview
fun PreviewServingCellCfgInfoDialog() {
  ServingCellCfgInfoDialog(ServingCellCfgInfo(), {})
}

@Composable
@Preview
fun PreviewTrackingTargetDialog() {
  TrackingTargetDialog("460000060783501", {}, {}, {})
}

@Composable
@Preview
fun PreviewDuplexModeDialog() {
  DuplexModeDialog(mode = SysMode.TDD)
}
