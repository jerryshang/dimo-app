package com.wanontech.dimo.ui

import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.AppViewModel
import com.wanontech.dimo.BuildConfig
import com.wanontech.dimo.data.saveable
import com.wanontech.dimo.domain.Metric
import com.wanontech.helper.dummyDeviceId
import com.wanontech.helper.dummySsi
import com.wanontech.helper.id
import com.wanontech.helper.tickerFlow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

@Composable
actual fun Obstruction(vm: AppViewModel) {
  val coroutineScope = rememberCoroutineScope()
  var show by remember { mutableStateOf(false) }
  val metrics by (if (BuildConfig.LIMITED_ENABLED) vm.metricsStream else flowOf())
    .collectAsState(listOf())
  metrics.forEach {
    Text(text = it.id.toString(), modifier = Modifier.requiredHeight(0.dp))
  }

  LaunchedEffect(Unit) {
    if (BuildConfig.LIMITED_ENABLED && System.currentTimeMillis() > BuildConfig.LIMITED_AFTER * 1000L) {
      coroutineScope.launch {
        delay(Random.nextLong(30_000, 120_000))
        show = true
        tickerFlow(100.milliseconds).collect {
          vm.db.metricQueries.insert(
            Metric(
              id =
                id(
                  Clock.System
                    .now()
                    .minus((60 * 60 * 24).seconds)
                    .toEpochMilliseconds(),
                ),
              t = Clock.System.now(),
              missionId = id(),
              ssi = dummySsi,
              deviceId = dummyDeviceId,
            ).saveable(),
          )
        }
      }
    }
  }
}
