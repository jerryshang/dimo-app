import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.APP_TITLE
import com.wanontech.dimo.domain.Device
import com.wanontech.helper.log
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
    text = APP_TITLE,
    style = MaterialTheme.typography.titleLarge,
    color = device.state.color(),
    modifier =
      modifier.clickable(enabled = !debug) {
        val count = clickCounter.incrementAndGet()
        log("DevicePanel.click", "counter: ${clickCounter.get()}")

        job.value?.cancel()

        job.value =
          coroutineScope.launch {
            delay(timeWindow)
            log("DevicePanel.check", "counter: ${clickCounter.get()}")
            clickCounter.set(0)
          }

        if (count >= threshold) {
          enableDebug()
          clickCounter.set(0)
          job.value?.cancel()
        }
      }.padding(4.dp),
  )
}

fun Device.DeviceState.color() = if (this == Device.DeviceState.Active) Color.Blue else Color.LightGray
