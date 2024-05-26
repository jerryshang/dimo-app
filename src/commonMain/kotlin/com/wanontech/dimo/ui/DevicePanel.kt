import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.domain.Device
import dev.icerock.moko.resources.compose.stringResource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicInteger

@Composable
fun DevicePanel(
  device: Device,
  debug: Boolean,
  enableDebug: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val threshold = 5
  val timeWindow = 2000L
  val clickCounter = remember { AtomicInteger(0) }
  val coroutineScope = rememberCoroutineScope()
  val job = remember { mutableStateOf<Job?>(null) }

  Text(
    text = stringResource(MR.strings.title_app),
    style = MaterialTheme.typography.headlineSmall,
    fontWeight = FontWeight.ExtraBold,
    fontFamily = FontFamily.Serif,
    color =
      if (device.state == Device.DeviceState.Active) {
        MaterialTheme.colorScheme.onPrimary
      } else {
        MaterialTheme.colorScheme.outlineVariant
      },
    modifier =
      modifier.clickable(enabled = !debug) {
        val count = clickCounter.incrementAndGet()

        job.value?.cancel()

        job.value =
          coroutineScope.launch {
            delay(timeWindow)
            clickCounter.set(0)
          }

        if (count >= threshold) {
          enableDebug()
          clickCounter.set(0)
          job.value?.cancel()
        }
      }.padding(horizontal = 8.dp, vertical = 4.dp),
  )
}
