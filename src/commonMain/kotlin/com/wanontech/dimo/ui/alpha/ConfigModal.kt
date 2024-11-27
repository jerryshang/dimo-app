package com.wanontech.dimo.ui.alpha

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.board.alpha.queryAlphaParas
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.module.Band
import com.wanontech.dimo.module.alpha.ALPHA_BANDS
import com.wanontech.dimo.module.alpha.BandConfig
import com.wanontech.dimo.module.alpha.ChinaOperator
import com.wanontech.dimo.module.alpha.MessageAlpha
import com.wanontech.dimo.module.alpha.RecvPktType
import com.wanontech.dimo.module.alpha.ap.MessageRecvAlignGps
import com.wanontech.dimo.module.alpha.ap.MessageRecvFunctionPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPlmnPara
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand
import com.wanontech.dimo.module.alpha.ap.MessageRecvPollBand.Companion.TOTAL_INTER_BANDS
import com.wanontech.dimo.module.alpha.ap.MessageRecvRfPara
import com.wanontech.dimo.module.alpha.duplexMode
import com.wanontech.dimo.module.alpha.powerLevels
import com.wanontech.dimo.module.alpha.toFrameStructureType
import com.wanontech.dimo.module.alpha.toPowerLevel
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_band
import com.wanontech.dimo.resources.label_operator
import com.wanontech.dimo.resources.label_power
import com.wanontech.dimo.resources.label_power_high
import com.wanontech.dimo.resources.label_power_low
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.ArfcnInput
import com.wanontech.dimo.ui.LocalEnqueue
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Modal
import com.wanontech.dimo.ui.components.FormDialog
import com.wanontech.dimo.ui.toArfcn
import com.wanontech.dimo.ui.toBandConfig
import io.github.aakira.napier.Napier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Composable
fun ConfigModal(
  board: Board.BoardAlpha,
  modifier: Modifier = Modifier,
) {
  val eventHolder = LocalEventsHolder.current
  val enqueue = LocalEnqueue.current
  val updateUi = LocalUpdateUiState.current

  val postEvent: (String) -> Unit = { eventHolder.log(message = it) }

  var currentOperator by remember(board.funcPara) {
    mutableStateOf(ChinaOperator.ofMnc(board.funcPara?.mnc))
  }

  val currentBands =
    remember(board.rfPara, board.bandsPara, currentOperator) {
      mutableStateListOf<BandConfig>().apply {
        if (board.bandsPara?.boolPoll == true) {
          board.bandsPara!!
            .interBandPollCfgs
            .filter { it.dlEarfcns.isNotEmpty() }
            .map { cfg ->
              BandConfig(
                cfg.band,
                cfg.dlEarfcns[0],
                currentOperator.gpsOffset?.let { cfg.gpsOffset },
              )
            }.forEach { add(it) }
        } else {
          board.rfPara?.let {
            add(BandConfig(it.eutraBand, it.dlEarfcn, currentOperator.gpsOffset))
          }
        }
        (0 until (TOTAL_INTER_BANDS - size)).forEach { _ ->
          add(BandConfig(Band.Unspecified, 0, currentOperator.gpsOffset))
        }
      }
    }
  var currentPowerLevel by remember(board.rfPara) {
    mutableStateOf(
      board.rfPara?.tx1PowerAttenuation?.toPowerLevel() ?: 10,
    )
  }
  val currentRfPara by remember(board.rfPara) { mutableStateOf(board.rfPara) }
  val currentFunPara by remember(board.funcPara) { mutableStateOf(board.funcPara) }

  FormDialog(
    stringResource(Res.string.title_config),
    board.rfPara ?: MessageRecvRfPara.Default,
    action = {
      val main = currentBands[0]

      CoroutineScope(Job()).launch {
        // 0x11 func
        enqueue(
          MessageAlpha(
            RecvPktType.RecvFunctionPara,
            MessageRecvFunctionPara(
              mnc = currentOperator.mnc,
              controlRange =
                currentFunPara?.controlRange
                  ?: MessageRecvFunctionPara.ControlRange.All,
              controlMode =
                currentFunPara?.controlMode
                  ?: MessageRecvFunctionPara.ControlMode.Repeatedly,
            ),
          ),
        )
        postEvent("0x11 sent.")

        // 0x15 plmn
        enqueue(
          MessageAlpha(
            RecvPktType.RecvPlmnPara,
            MessageRecvPlmnPara(
              plmns =
                currentOperator.mncs.map {
                  MessageRecvPlmnPara.Plmn(
                    currentOperator.mcc,
                    it,
                  )
                },
            ),
          ),
        )
        postEvent("0x15 sent.")

        // 0xb2 poll band
        enqueue(
          MessageAlpha(
            RecvPktType.RecvPollBand,
            MessageRecvPollBand(
              boolPoll = currentBands.count { it.band != Band.Unknown && it.band != Band.Unspecified } > 1,
              interBandPollCfgs =
                currentBands.filter { it.band != Band.Unknown && it.band != Band.Unspecified }.map {
                  Napier.i("band: ${it.band}, ${it.earfcn}")
                  MessageRecvPollBand.InterBandPollCfg(
                    band = it.band,
                    dlEarfcns = listOf(it.earfcn ?: 0),
                    gpsOffset = it.gpsOffset ?: it.band.defaultGpsOffset,
                  )
                },
            ),
          ),
        )
        postEvent("0xb2 sent.")

        // 0xe0 gps
        enqueue(
          MessageAlpha(
            RecvPktType.RecvAlignGps,
            MessageRecvAlignGps(offset = main.gpsOffset ?: main.band.defaultGpsOffset),
          ),
        )

        currentRfPara?.let {
          // 0x07 rf
          enqueue(
            MessageAlpha(
              RecvPktType.RecvRfPara,
              it.copy(
                eutraBand = main.band,
                dlEarfcn = main.earfcn ?: 0,
                ulEarfcn = main.ulEarfcn ?: 0,
                frameStructureType = currentOperator.duplexMode.toFrameStructureType(),
                tx1PowerAttenuation = powerLevels[currentPowerLevel] ?: 0,
                tx2PowerAttenuation = powerLevels[currentPowerLevel] ?: 0,
              ),
            ),
          )
          postEvent("0x07 sent.")
        }

        delay(1000)

        queryAlphaParas(100, enqueue)
      }
      updateUi(Modal.None)
    },
    cancel = {
      updateUi(Modal.None)
    },
    modifier = modifier.padding(horizontal = 12.dp),
  ) {
    // power level
    Row(
      modifier = Modifier.padding(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        stringResource(Res.string.label_power),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleMedium,
      )
      Text(
        text = stringResource(Res.string.label_power_low),
        color = MaterialTheme.colorScheme.outline,
      )
      Slider(
        value = currentPowerLevel.toFloat(),
        onValueChange = { currentPowerLevel = it.toInt() },
        valueRange = 0f..10f,
        onValueChangeFinished = {},
        steps = 9,
        modifier = Modifier.weight(1.0f).padding(horizontal = 16.dp),
      )
      Text(
        text = stringResource(Res.string.label_power_high),
        color = MaterialTheme.colorScheme.outline,
      )
    }

    Row(
      modifier = Modifier.padding(4.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        stringResource(Res.string.label_operator),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleMedium,
      )
      val options =
        ChinaOperator.entries
          .filterNot { it == ChinaOperator.Unknown }
          .filter { it.duplexMode == board.duplexMode() }
      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, selected ->
          SegmentedButton(
            shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
            onClick = { currentOperator = selected },
            selected = currentOperator == selected,
          ) {
            Text(text = selected.note)
          }
        }
      }
    }

    // bands
    Row(
      modifier = Modifier.padding(4.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Text(
        stringResource(Res.string.label_band),
        modifier = Modifier.requiredWidth(120.dp),
        style = MaterialTheme.typography.titleMedium,
      )
      Column(modifier = Modifier.fillMaxWidth()) {
        currentBands.forEachIndexed { index, bandConfig ->
          ArfcnInput(
            arfcn = bandConfig.toArfcn(),
            updateArfcn = { currentBands[index] = it.toBandConfig() },
            bands = ALPHA_BANDS.toList(),
            modifier = Modifier,
          )
        }
      }
    }
  }
}
