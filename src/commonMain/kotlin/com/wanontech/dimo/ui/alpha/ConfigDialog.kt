package com.wanontech.dimo.ui.alpha

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.domain.Board
import com.wanontech.dimo.domain.MessageContent
import com.wanontech.dimo.module.Band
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
import com.wanontech.dimo.module.alpha.queryAlphaParas
import com.wanontech.dimo.module.alpha.toFrameStructureType
import com.wanontech.dimo.module.alpha.toPowerLevel
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.label_operator
import com.wanontech.dimo.resources.label_power
import com.wanontech.dimo.resources.label_power_high
import com.wanontech.dimo.resources.label_power_low
import com.wanontech.dimo.resources.title_config
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.components.FormDialog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfigDialog(
  board: Board.BoardAlpha,
  enqueue: (MessageContent) -> Unit,
  modifier: Modifier = Modifier,
) {
  val eventHolder = LocalEventsHolder.current
  val postEvent: (String) -> Unit = { eventHolder.log(message = it) }
  val showDialog = remember { MutableTransitionState(false) }

  TextButton({
    if (board.active) showDialog.targetState = true
  }, modifier = modifier) {
    Text(
      text = board.type.name,
      color =
        if (board.active) {
          MaterialTheme.colorScheme.onPrimaryContainer
        } else {
          MaterialTheme.colorScheme.outline
        },
      style = MaterialTheme.typography.titleLarge,
      fontFamily = FontFamily.SansSerif,
    )
  }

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

  AnimatedVisibility(showDialog) {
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

          // 0xd4
          // keep current sync mode
//          enqueue(
//            MessageAlpha(
//              RecvPktType.RecvWorkModeConfig,
//              module.workMode?.copy(syncMode = SyncMode.Gps)
//                ?: MessageRecvWorkModeConfig(syncMode = SyncMode.Gps),
//            ),
//          )
//          postEvent("0xd4 sent.")

          // 0x12
          // keep current rf state
//          enqueue(
//            MessageAlpha(
//              RecvPktType.RecvStartRf,
//              MessageRecvStartRf(rfEnable = true),
//            ),
//          )
//          postEvent("0x12 sent.")

          queryAlphaParas(100, enqueue)
        }
        showDialog.targetState = false
      },
      cancel = {
        showDialog.targetState = false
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
      Column(modifier = Modifier.fillMaxWidth()) {
        currentBands.forEachIndexed { index, bandConfig ->
          BandConfigInput(
            bandConfig,
            { currentBands[index] = it },
            operator = currentOperator,
            modifier = Modifier.padding(4.dp),
            main = index == 0,
          )
        }
      }
    }
  }
}
