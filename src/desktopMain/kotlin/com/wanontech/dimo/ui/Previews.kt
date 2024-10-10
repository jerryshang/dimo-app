import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.ui.beta.DuplexModeDialog
import com.wanontech.dimo.ui.components.FormDialog

@Composable
@Preview
fun PreviewFormDialog() {
  FormDialog("title", "old", {}, { }) {
    Text("row")
  }
}

@Composable
@Preview
fun PreviewDuplexModeDialog() {
  DuplexModeDialog(board = Board.BoardBeta.None)
}
