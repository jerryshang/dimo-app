import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.defaults
import com.wanontech.dimo.device.DeviceLicenseStateRequest
import com.wanontech.dimo.device.DeviceLicenseUpdate
import com.wanontech.dimo.domain.Device
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_device_id
import com.wanontech.dimo.resources.label_license
import com.wanontech.dimo.resources.label_update_license
import com.wanontech.dimo.resources.title_app
import com.wanontech.dimo.resources.title_device
import com.wanontech.dimo.ui.components.FormDialog
import com.wanontech.dimo.ui.components.SlimTextField
import com.wanontech.dimo.ui.device.stringRes
import compose.icons.TablerIcons
import compose.icons.tablericons.AlertOctagon
import compose.icons.tablericons.Checks
import org.jetbrains.compose.resources.stringResource

@Composable
fun DevicePanel(
  device: Device,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val showDialog = remember { MutableTransitionState(false) }

  Row(
    modifier =
      modifier
        .clickable(enabled = device.state == Device.DeviceState.Active) {
          enqueue(DeviceLicenseStateRequest())
          showDialog.targetState = true
        }.padding(horizontal = 4.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(
      text = defaults.appTitle ?: stringResource(Res.string.title_app),
      style = MaterialTheme.typography.headlineSmall,
      fontWeight = FontWeight.ExtraBold,
      fontFamily = FontFamily.SansSerif,
      color =
        if (device.state == Device.DeviceState.Active) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.outline
        },
    )
    if (device.state == Device.DeviceState.Active &&
      device.licenseState != Device.LicenseState.Valid
    ) {
      Icon(
        imageVector = TablerIcons.AlertOctagon,
        contentDescription = null,
        modifier = Modifier.padding(4.dp).size(16.dp),
        tint = MaterialTheme.colorScheme.outlineVariant,
      )
    }
  }

  AnimatedVisibility(showDialog) {
    FormDialog(
      title = stringResource(Res.string.title_device),
      initial = device,
      action = {
        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
      },
      instantly = true,
      modifier = Modifier,
    ) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_device_id),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        Text(text = device.id.encodeToByteArray().fmtHex(chunkSize = 2, separator = ":"))
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = stringResource(Res.string.label_license),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        Text(text = stringResource(device.licenseState.stringRes()))
        Spacer(modifier = Modifier.width(8.dp))
        Text(text = device.expiredAt.toString())
      }

      Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        var code by remember { mutableStateOf("") }
        Text(
          text = stringResource(Res.string.label_update_license),
          modifier = Modifier.requiredWidth(120.dp),
          style = MaterialTheme.typography.titleMedium,
        )
        SlimTextField(value = code, onValueChange = { code = it }, modifier = Modifier.weight(1.0f))
        IconButton(
          onClick = {
            enqueue(DeviceLicenseUpdate(code))
          },
          modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
          enabled = code.isNotBlank(),
        ) {
          Icon(
            imageVector = TablerIcons.Checks,
            contentDescription = null,
            modifier = Modifier.size(24.dp),
            tint = MaterialTheme.colorScheme.onSurface,
          )
        }
      }
    }
  }
}
