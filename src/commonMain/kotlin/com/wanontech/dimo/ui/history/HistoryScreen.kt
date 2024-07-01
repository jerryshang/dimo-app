package com.wanontech.dimo.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.LocalPrefs
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.aria_back
import com.wanontech.dimo.resources.title_history
import com.wanontech.dimo.ui.Actions
import com.wanontech.dimo.ui.shared.BackpressHandler
import compose.icons.TablerIcons
import compose.icons.tablericons.ChevronLeft
import compose.icons.tablericons.Rocket
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistoryScreen(
  currentOnly: Boolean,
  vm: HistoryViewModel,
  onBack: () -> Unit,
  actions: Actions,
  modifier: Modifier = Modifier,
) {
  BackpressHandler(onBack)
  val prefs = LocalPrefs.current
  val currentEin by vm.currentEinStream.collectAsState()
  val currentMission by vm.missionStream.collectAsState()

  val currentSummaries by vm.metricSummariesStreamByCurrent.collectAsState(listOf())
  val selectedSummaries by vm.metricSummariesStreamByFilter.collectAsState(listOf())
  val summaries = if (currentOnly) currentSummaries else selectedSummaries

  val currentTargetSummaries by vm.targetSummariesStreamByCurrent.collectAsState(listOf())
  val selectedTargetSummaries by vm.targetSummariesStreamByFilter.collectAsState(listOf())
  val targetSummaries = if (currentOnly) currentTargetSummaries else selectedTargetSummaries

  Column(modifier = modifier.fillMaxSize()) {
    // header
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier =
        Modifier.requiredHeight(48.dp).background(
          color = MaterialTheme.colorScheme.primaryContainer,
          shape = RectangleShape,
        ),
    ) {
      IconButton(
        onClick = {
          actions.deliverTargets(currentTargetSummaries.map { it.target }.filter { it.active })
          onBack()
        },
      ) {
        Icon(
          imageVector = TablerIcons.ChevronLeft,
          contentDescription = stringResource(Res.string.aria_back),
          modifier = Modifier.size(24.dp),
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
      Text(
        text = stringResource(Res.string.title_history),
        style = MaterialTheme.typography.headlineSmall,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
      )

      Spacer(Modifier.weight(1.0f))

      if (prefs.experimental.enableEngineering) {
        IconButton(
          onClick = {
            vm.vacuum()
          },
        ) {
          Icon(
            imageVector = TablerIcons.Rocket,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.size(24.dp),
          )
        }
      }
    }

    Row(
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier.weight(1f).padding(8.dp),
    ) {
      TargetsPane(
        targetSummaries = targetSummaries,
        saveTarget = vm::saveTarget,
        deleteTarget = vm::removeTarget,
        onItemSelect = vm::updateCurrentEin,
        currentEin = currentEin,
        modifier =
          Modifier
            .weight(0.6f)
            .fillMaxHeight()
            .background(
              color = MaterialTheme.colorScheme.surfaceContainer,
              shape = MaterialTheme.shapes.extraSmall,
            ),
      )

      MetricsPane(
        metricSummaries = summaries,
        addToTarget = vm::saveTarget,
        onItemSelect = vm::updateCurrentEin,
        currentEin = currentEin,
        currentMission = currentMission,
        actions = actions,
        modifier =
          Modifier
            .weight(1.0f)
            .fillMaxHeight()
            .background(
              color = MaterialTheme.colorScheme.surfaceContainer,
              shape = MaterialTheme.shapes.extraSmall,
            ),
      )
    }
  }
}
