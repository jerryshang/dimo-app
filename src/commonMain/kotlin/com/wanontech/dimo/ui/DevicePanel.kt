import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
  Column(
    modifier = modifier,
    horizontalAlignment = Alignment.Start,
    verticalArrangement = Arrangement.Center,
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
