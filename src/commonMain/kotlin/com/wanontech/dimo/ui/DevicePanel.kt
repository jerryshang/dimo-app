import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.wanontech.dimo.domain.Device

@Composable
fun DevicePanel(
  device: Device,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier,
    horizontalArrangement = Arrangement.Start,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    when (device) {
      Device.Dummy -> {
        Text("Waiting for device")
      }

      else -> {
        Text(text = device.type.name)
        if (device.state != Device.DeviceState.Unknown) {
          Text(text = device.state.name)
        }
      }
    }
  }
}
