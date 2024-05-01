import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Device

@Composable
fun DevicePanel(
  device: Device,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.padding(horizontal = 4.dp),
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("DIMO", color = device.state.color(), fontWeight = FontWeight.Bold)
  }
}

fun Device.DeviceState.color() = if (this == Device.DeviceState.Active) Color.Blue else Color.LightGray
