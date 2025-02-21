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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_history_criteria
import com.wanontech.dimo.resources.prompt_purge_metrics
import com.wanontech.dimo.resources.title_history
import com.wanontech.dimo.resources.title_history_criteria
import com.wanontech.dimo.resources.title_purge_metrics
import com.wanontech.dimo.ui.LocalMission
import com.wanontech.dimo.ui.components.ScreenModal
import com.wanontech.dimo.ui.shared.BackpressHandler
import com.wanontech.dimo.ui.subjects.SubjectActions
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import com.wanontech.dimo.ui.theme.Colors.Dark
import com.wanontech.dimo.ui.theme.Colors.background
import com.wanontech.dimo.ui.theme.Colors.container
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Sizes.dialogBarHeight
import com.wanontech.helper.time
import dev.tireless.meh.CheckOption
import dev.tireless.meh.ConfirmationModal
import dev.tireless.meh.FormModal
import dev.tireless.meh.GapSize
import dev.tireless.meh.MonoIconButton
import dev.tireless.meh.Text
import dev.tireless.meh.theme.Colors
import dev.tireless.meh.theme.ControlSize
import dev.tireless.meh.theme.Spacing
import dev.tireless.meh.theme.Typography
import dev.tireless.meh.theme.sizeModalFit
import org.jetbrains.compose.resources.stringResource

@Composable
fun HistoryScreen(
  currentOnly: Boolean,
  historyViewModel: HistoryViewModel,
  subjectViewModel: SubjectViewModel,
  onBack: () -> Unit,
) {
  BackpressHandler(onBack)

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

  LaunchedEffect(criteria) {
    snapshotCriteria = criteria
  }

  ScreenModal(modifier = Modifier.fillMaxSize()) {
    Column(
      verticalArrangement = Arrangement.SpaceBetween,
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Row(
        modifier =
          Modifier
            .fillMaxWidth()
            .background(color = Dark.background)
            .requiredHeight(dialogBarHeight)
            .padding(horizontal = Spacing.spacing05.dp)
            .semantics {
              contentDescription = "history title bar"
            },
        verticalAlignment = Alignment.CenterVertically,
      ) {
//        Icon(
//          imageVector = TablerIcons.Notebook,
//          contentDescription = null,
//          tint = Dark.active,
//          modifier = Modifier.padding(Sizes.colGutter).size(Sizes.icon),
//        )
        Text(
          text = stringResource(Res.string.title_history),
          style = Typography.heading03,
//          modifier = Modifier.padding(Sizes.colGutter),
        )

        Spacer(Modifier.weight(1.0f))

        if (!currentOnly) {
//          SlimIconButton(
//            onClick = {
//              snapshotMissions = historyViewModel.missionSummariesStream.value
//              showDialog.targetState = true
//            },
//            icon = TablerIcons.Filter,
//            tint = Dark.idle,
//          )

          MonoIconButton(
            onClick = {
              snapshotMissions = historyViewModel.missionSummariesStream.value
              showDialog.targetState = true
            },
            icon = "filter",
            size = ControlSize.Medium,
            gap = GapSize.Compact,
          )
        }

        VacuumInvoker {
          historyViewModel.vacuum().invokeOnCompletion {
          }
        }

        MonoIconButton(
          onClick = {
            onBack()
          },
          icon = "close",
          size = ControlSize.Medium,
          gap = GapSize.Compact,
        )

//        SlimIconButton(
//          onClick = {
//            onBack()
//          },
//          icon = TablerIcons.X,
//          tint = Dark.idle,
//          tooltip = stringResource(Res.string.action_close),
//        )
      }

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

      Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier =
          Modifier
            .weight(1f)
            .background(color = background)
            .padding(Sizes.containerPadding),
      ) {
        SubjectsPane(
          viewModel = subjectViewModel,
          actions = subjectActions,
          onItemSelect = historyViewModel::updateCurrentEin,
          currentEin = currentEin,
          modifier =
            Modifier
              .weight(0.6f)
              .fillMaxHeight()
              .background(
                color = container,
                shape = MaterialTheme.shapes.extraSmall,
              ),
        )

        MetricsPane(
          vm = historyViewModel,
          currentOnly = currentOnly,
          saveAsSubject = subjectViewModel::saveAsSubject,
          onMetricSelect = historyViewModel::updateCurrentEin,
          currentEin = currentEin,
          modifier =
            Modifier
              .weight(1.0f)
              .fillMaxHeight()
              .background(
                color = container,
                shape = MaterialTheme.shapes.extraSmall,
              ),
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
      innerScroll = true,
      modifier = Modifier.width(sizeModalFit),
    ) {
      LazyColumn(
//        state = rememberLazyListState(),
        modifier = Modifier.requiredHeightIn(min = 120.dp, max = 160.dp).fillMaxWidth(),
//        verticalArrangement = Arrangement.spacedBy(Spacing.spacing03.dp),
      ) {
        items(snapshotMissions) { mission ->
          Row(
            modifier = Modifier.height(ControlSize.Small.dp).background(color = Colors.layer02),
            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.spacedBy(4.dp),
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
              color = Colors.iconSecondary,
              modifier = Modifier.padding(horizontal = Spacing.spacing04.dp),
            )

            Text(
              text = mission.tMin.time,
              color = Colors.textSecondary,
              style = Typography.body01,
              modifier = Modifier.weight(1.0f),
            )
            Text(
              text = mission.tMax.time,
              color = Colors.textSecondary,
              style = Typography.body01,
              modifier = Modifier.weight(1.0f),
            )
            Text(
              text = mission.total.toString(),
              color = Colors.textSecondary,
              style = Typography.body01,
              modifier = Modifier.width(40.dp),
            )
          }
          Box(modifier = Modifier.height(1.dp).background(color = Colors.borderSubtle02))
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
    size = ControlSize.Medium,
    gap = GapSize.Compact,
  )
}
