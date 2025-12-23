package com.wanontech.dimo.ui.history

import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_history_criteria
import com.wanontech.dimo.resources.prompt_purge_metrics
import com.wanontech.dimo.resources.title_history
import com.wanontech.dimo.resources.title_history_criteria
import com.wanontech.dimo.resources.title_purge_metrics
import com.wanontech.dimo.ui.LocalMission
import com.wanontech.dimo.ui.subjects.SubjectActions
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import com.wanontech.dimo.ui.topBarHeight
import com.wanontech.helper.dummyEin
import com.wanontech.helper.time
import dev.tireless.meh.CheckOption
import dev.tireless.meh.ConfirmationModal
import dev.tireless.meh.FormModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.SvgIcon
import dev.tireless.meh.Text
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.IconSize
import dev.tireless.meh.theme.MehTheme
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import dev.tireless.meh.theme.sizeModalFit
import org.jetbrains.compose.resources.stringResource
import kotlin.time.ExperimentalTime

@OptIn(ExperimentalTime::class)
@Composable
fun HistoryScreen(
  currentOnly: Boolean,
  historyViewModel: HistoryViewModel,
  subjectViewModel: SubjectViewModel,
  onBack: () -> Unit,
  popup: Boolean = false,
) {
  val currentEin by historyViewModel.currentEinStream.collectAsState()

  val mission = LocalMission.current
  LaunchedEffect(currentOnly) {
    if (currentOnly) {
      historyViewModel.updateCriteria(MetricCriteria(missionIds = listOf(mission.id)))
    } else {
      historyViewModel.updateCriteria(MetricCriteria(missionIds = listOf()))
    }
  }

  var snapshotMissions by remember { mutableStateOf(listOf<MissionSummary>()) }

  val showDialog = remember { MutableTransitionState(false) }

  val criteria by historyViewModel.criteriaStream.collectAsState(MetricCriteria())
  var snapshotCriteria by remember { mutableStateOf(criteria) }

  val subjectActions =
    remember {
      SubjectActions(
        saveSubject = subjectViewModel::saveSubject,
        saveAsSubject = subjectViewModel::saveAsSubject,
        deleteSubject = subjectViewModel::removeSubject,
        downloadSubjects = subjectViewModel::downloadSubjects,
        uploadSubjects = subjectViewModel::uploadSubjects,
      )
    }

  LaunchedEffect(criteria) {
    snapshotCriteria = criteria
  }

  val scrimColor =
    if (popup) {
      MehTheme.colors.background.copy(alpha = 0.76f)
    } else {
      MehTheme.colors.background
    }

  Box(
    modifier =
      Modifier
        .fillMaxSize()
        .background(scrimColor)
        .padding(if (popup) Spacing.spacing04 else 0.dp),
  ) {
    Column(
      modifier =
        Modifier
          .align(Alignment.Center)
          .fillMaxSize()
          .background(if (popup) MehTheme.colors.layer01 else MehTheme.colors.background),
      verticalArrangement = Arrangement.Top,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      // header
      Row(
        modifier =
          MehTheme.outline then
            Modifier
              .fillMaxWidth()
              .background(color = MehTheme.colors.layer01)
              .requiredHeight(topBarHeight),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Spacer(Modifier.width(Spacing.spacing03))
        SvgIcon(
          name = "data--base--alt",
          size = IconSize.Expressive,
        )
        Spacer(Modifier.width(Spacing.spacing03))
        Text(
          text = stringResource(Res.string.title_history),
          style = Typography.heading02,
          color = MehTheme.colors.textPrimary,
        )

        Spacer(Modifier.weight(1.0f))

        VacuumInvoker {
          historyViewModel.vacuum()
        }

        if (!currentOnly) {
          MonoIconButton(
            onClick = {
              snapshotMissions = historyViewModel.missionSummariesStream.value
              showDialog.targetState = true
            },
            icon = "filter",
            iconSize = IconSize.Expressive,
            size = ControlSize.Medium,
            gap = GapSize.Compact,
          )
        }

        MonoIconButton(
          onClick = {
            historyViewModel.updateCurrentEin(dummyEin)
            onBack()
          },
          icon = "close",
          size = ControlSize.Large,
          gap = GapSize.Default,
        )
      }
      // header end

      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(Spacing.spacing03),
        modifier =
          Modifier
            .weight(1f)
            .background(color = Color.Transparent)
            .padding(Spacing.spacing03),
      ) {
        SubjectsPane(
          viewModel = subjectViewModel,
          actions = subjectActions,
          onItemSelect = historyViewModel::updateCurrentEin,
          currentEin = currentEin,
          modifier =
            Modifier
              .weight(2.0f)
              .fillMaxHeight()
              .background(color = MehTheme.colors.layer01),
        )

        MetricsPane(
          vm = historyViewModel,
          currentOnly = currentOnly,
          saveAsSubject = subjectViewModel::saveAsSubject,
          onMetricSelect = historyViewModel::updateCurrentEin,
          currentEin = currentEin,
          modifier =
            Modifier
              .weight(3.0f)
              .fillMaxHeight()
              .background(color = MehTheme.colors.layer01),
        )
      }
    }

    FormModal(
      visible = showDialog.targetState,
      title = stringResource(Res.string.title_history_criteria),
      onDismiss = {
        showDialog.targetState = false
        historyViewModel.updateCriteria(snapshotCriteria)
      },
      onConfirm = {
        showDialog.targetState = false
        snapshotCriteria = criteria
      },
      label = stringResource(Res.string.prompt_history_criteria),
      scroll = false,
      modifier = Modifier.width(sizeModalFit),
    ) {
      LazyColumn(
        modifier = Modifier.requiredHeightIn(min = 120.dp, max = 160.dp).fillMaxWidth(),
      ) {
        items(snapshotMissions) { mission ->
          Row(
            modifier =
              Modifier
                .height(ControlSize.Small.dp)
                .background(color = MehTheme.colors.layer02),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            val selected = mission.id in snapshotCriteria.missionIds
            CheckOption(
              isSelected = selected,
              onClick = {
                snapshotCriteria =
                  if (!selected) {
                    snapshotCriteria.copy(missionIds = snapshotCriteria.missionIds + mission.id)
                  } else {
                    snapshotCriteria.copy(missionIds = snapshotCriteria.missionIds - mission.id)
                  }
              },
              color = MehTheme.colors.iconSecondary,
              modifier = Modifier.padding(horizontal = Spacing.spacing04),
            )

            Text(
              text = mission.tMin.time,
              color = MehTheme.colors.textSecondary,
              style = Typography.body01,
              modifier = Modifier.weight(1.0f),
            )
            Text(
              text = mission.tMax.time,
              color = MehTheme.colors.textSecondary,
              style = Typography.body01,
              modifier = Modifier.weight(1.0f),
            )
            Text(
              text = mission.total.toString(),
              color = MehTheme.colors.textSecondary,
              style = Typography.body01,
              modifier = Modifier.width(40.dp),
            )
          }
          Box(modifier = Modifier.height(1.dp).background(color = MehTheme.colors.borderSubtle02))
        }
      }
    }
  }
}

@Composable
private fun VacuumInvoker(onConfirm: () -> Unit) {
  val showConfirm = remember { MutableTransitionState(false) }
  ConfirmationModal(
    visible = showConfirm.targetState,
    title = stringResource(Res.string.title_purge_metrics),
    content = stringResource(Res.string.prompt_purge_metrics),
    onDismiss = { showConfirm.targetState = false },
    onConfirm = onConfirm,
    danger = true,
  )
  MonoIconButton(
    onClick = { showConfirm.targetState = true },
    icon = "clean",
    iconSize = IconSize.Expressive,
    size = ControlSize.Medium,
    gap = GapSize.Compact,
  )
}
