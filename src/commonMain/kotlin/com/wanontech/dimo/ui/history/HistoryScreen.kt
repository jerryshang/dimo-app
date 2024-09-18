package com.wanontech.dimo.ui.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.wanontech.dimo.domain.Metric
import com.wanontech.dimo.domain.MetricWithSubjectSummary
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.action_abort
import com.wanontech.dimo.resources.action_apply
import com.wanontech.dimo.resources.action_close
import com.wanontech.dimo.resources.action_confirm
import com.wanontech.dimo.resources.prompt_purge_metrics
import com.wanontech.dimo.resources.title_history
import com.wanontech.dimo.resources.title_history_criteria
import com.wanontech.dimo.resources.title_purge_metrics
import com.wanontech.dimo.ui.Actions
import com.wanontech.dimo.ui.components.ScreenModal
import com.wanontech.dimo.ui.components.SlimIconButton
import com.wanontech.dimo.ui.shared.BackpressHandler
import com.wanontech.dimo.ui.subjects.SubjectActions
import com.wanontech.dimo.ui.subjects.SubjectViewModel
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import com.wanontech.dimo.ui.theme.Sizes.dialogBarHeight
import com.wanontech.dimo.ui.theme.Types
import com.wanontech.helper.log
import com.wanontech.helper.time
import compose.icons.TablerIcons
import compose.icons.tablericons.ClearAll
import compose.icons.tablericons.Filter
import compose.icons.tablericons.Notebook
import compose.icons.tablericons.Refresh
import compose.icons.tablericons.X
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import kotlin.time.measureTime

@Composable
fun HistoryScreen(
  currentOnly: Boolean,
  historyViewModel: HistoryViewModel,
  subjectViewModel: SubjectViewModel,
  onBack: () -> Unit,
  actions: Actions,
) {
  BackpressHandler(onBack)

  val currentEin by historyViewModel.currentEinStream.collectAsState()
  var metrics: List<Metric> by remember { mutableStateOf(listOf()) }
  var summaries: List<MetricWithSubjectSummary> by remember { mutableStateOf(listOf()) }

  val lifecycleOwner = LocalLifecycleOwner.current
  val coroutineScope = rememberCoroutineScope()
  DisposableEffect(lifecycleOwner) {
    val observer =
      LifecycleEventObserver { _, event ->
        when (event) {
          Lifecycle.Event.ON_START -> {
            coroutineScope.launch(Dispatchers.IO) {
              val timeMetrics =
                measureTime { metrics = historyViewModel.metricsStreamByCriteria.first() }
              log("HistoryScreen", "metrics, total: ${metrics.size}, time: $timeMetrics")

              val timeSummaries =
                measureTime {
                  summaries =
                    if (currentOnly) {
                      historyViewModel.metricSummariesStreamOfCurrent.first()
                    } else {
                      historyViewModel.metricSummariesStreamByCriteria
                        .first()
                    }
                }
              log("HistoryScreen", "summaries, total: ${summaries.size}, time: $timeSummaries")
            }
          }

          else -> Unit
        }
      }

    lifecycleOwner.lifecycle.addObserver(observer)

    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val currentSubjectSummaries by historyViewModel.subjectSummariesStreamOfCurrent.collectAsState(
    listOf(),
  )
  val selectedSubjectSummaries by historyViewModel.subjectSummariesStreamByCriteria.collectAsState(
    listOf(),
  )
  val subjectSummaries = if (currentOnly) currentSubjectSummaries else selectedSubjectSummaries

  var snapshotMissions by remember { mutableStateOf(listOf<MissionSummary>()) }

  val showDialog = remember { MutableTransitionState(false) }

  val criteria by historyViewModel.criteriaStream.collectAsState(MetricCriteria())
  var snapshotCriteria by remember { mutableStateOf(criteria) }

  LaunchedEffect(criteria) {
    snapshotCriteria = criteria
  }

  LaunchedEffect(criteria) {
    if (!currentOnly) {
      coroutineScope.launch(Dispatchers.IO) {
        summaries = historyViewModel.metricSummariesStreamByCriteria.first()
      }
    }
  }

  var shouldRefresh by remember { mutableStateOf(false) }
  LaunchedEffect(shouldRefresh) {
    if (shouldRefresh) {
      metrics = historyViewModel.metricsStreamByCriteria.first()
      summaries =
        if (currentOnly) {
          historyViewModel.metricSummariesStreamOfCurrent.first()
        } else {
          historyViewModel.metricSummariesStreamByCriteria
            .first()
        }
      shouldRefresh = false
    }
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
            .background(color = Colors.Dark.background)
            .requiredHeight(dialogBarHeight)
            .semantics {
              contentDescription = "history title bar"
            },
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Icon(
          imageVector = TablerIcons.Notebook,
          contentDescription = null,
          tint = Colors.Dark.active,
          modifier = Modifier.padding(Sizes.colGutter).size(Sizes.icon),
        )
        Text(
          text = stringResource(Res.string.title_history),
          style = Types.dialog,
          color = Colors.Dark.active,
          modifier = Modifier.padding(Sizes.colGutter),
        )

        Spacer(Modifier.weight(1.0f))

        SlimIconButton(
          onClick = { shouldRefresh = true },
          icon = TablerIcons.Refresh,
          tint = Colors.Dark.idle,
        )

        if (!currentOnly) {
          SlimIconButton(
            onClick = {
              snapshotMissions = historyViewModel.missionSummariesStream.value
              showDialog.targetState = true
            },
            icon = TablerIcons.Filter,
            tint = Colors.Dark.idle,
          )
        }

        VacuumInvoker {
          historyViewModel.vacuum().invokeOnCompletion {
            shouldRefresh = true
          }
        }

        SlimIconButton(
          onClick = {
            actions.deliverSubjects(
              currentSubjectSummaries
                .map { it.subject }
                .filter { it.active },
            )
            onBack()
          },
          icon = TablerIcons.X,
          tint = Colors.Dark.idle,
          tooltip = stringResource(Res.string.action_close),
        )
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
        modifier = Modifier.weight(1f).background(color = Colors.background).padding(Sizes.containerPadding),
      ) {
        SubjectsPane(
          viewModel = subjectViewModel,
          summaries = subjectSummaries,
          actions = subjectActions,
          onItemSelect = historyViewModel::updateCurrentEin,
          currentEin = currentEin,
          modifier =
            Modifier
              .weight(0.6f)
              .fillMaxHeight()
              .background(
                color = Colors.container,
                shape = MaterialTheme.shapes.extraSmall,
              ),
        )

        MetricsPane(
          currentOnly = currentOnly,
          metrics = metrics,
          metricSummaries = summaries,
          saveAsSubject = subjectViewModel::saveAsSubject,
          onMetricSelect = historyViewModel::updateCurrentEin,
          currentEin = currentEin,
          modifier =
            Modifier
              .weight(1.0f)
              .fillMaxHeight()
              .background(
                color = Colors.container,
                shape = MaterialTheme.shapes.extraSmall,
              ),
        )
      }
    }

    AnimatedVisibility(showDialog) {
      Dialog(
        onDismissRequest = { showDialog.targetState = false },
        properties =
          DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true,
          ),
      ) {
        Surface(
          shape = MaterialTheme.shapes.extraSmall,
          color = Colors.dialog,
        ) {
          Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .requiredHeight(48.dp)
                  .padding(vertical = 8.dp)
                  .semantics {
                    contentDescription = "criteria"
                  },
              horizontalArrangement = Arrangement.Start,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Text(
                text = stringResource(Res.string.title_history_criteria),
                style = MaterialTheme.typography.titleLarge,
              )
            }

            LazyColumn(
              state = rememberLazyListState(),
              modifier = Modifier.fillMaxWidth().weight(1f),
            ) {
              items(snapshotMissions) { mission ->
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Checkbox(
                    checked = mission.id in snapshotCriteria.missionIds,
                    onCheckedChange = {
                      snapshotCriteria =
                        if (it) {
                          snapshotCriteria.copy(missionIds = snapshotCriteria.missionIds + mission.id)
                        } else {
                          snapshotCriteria.copy(missionIds = snapshotCriteria.missionIds - mission.id)
                        }
                    },
                  )
                  Text(text = mission.tMin.time)
                  Text(text = mission.tMax.time)
                  Text(text = mission.total.toString())
                }
              }
            }

            Row(
              modifier =
                Modifier
                  .fillMaxWidth()
                  .requiredHeight(60.dp)
                  .padding(vertical = 8.dp),
              horizontalArrangement = Arrangement.End,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Spacer(modifier = Modifier.weight(1.0f))
              TextButton(
                onClick = {
                  showDialog.targetState = false
                  snapshotCriteria = criteria
                },
                shape = MaterialTheme.shapes.extraSmall,
              ) {
                Text(text = stringResource(Res.string.action_abort))
              }
              TextButton(
                onClick = {
                  showDialog.targetState = false
                  historyViewModel.updateCriteria(snapshotCriteria)
                  shouldRefresh = true
                },
                shape = MaterialTheme.shapes.extraSmall,
              ) {
                Text(text = stringResource(Res.string.action_apply))
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun VacuumInvoker(onConfirm: () -> Unit) {
  val showConfirm = remember { MutableTransitionState(false) }
  AnimatedVisibility(showConfirm) {
    Dialog(
      onDismissRequest = {
        showConfirm.targetState = false
      },
      properties =
        DialogProperties(
          dismissOnBackPress = true,
          dismissOnClickOutside = false,
          usePlatformDefaultWidth = true,
        ),
    ) {
      Surface(
        shape = MaterialTheme.shapes.extraSmall,
        color = MaterialTheme.colorScheme.surfaceContainer,
      ) {
        Column(
          modifier = Modifier,
          verticalArrangement = Arrangement.SpaceBetween,
          horizontalAlignment = Alignment.CenterHorizontally,
        ) {
          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .requiredHeight(48.dp)
                .padding(horizontal = 16.dp)
                .padding(vertical = 8.dp)
                .semantics {
                  contentDescription = "confirm"
                },
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = stringResource(Res.string.title_purge_metrics),
              style = MaterialTheme.typography.titleLarge,
            )
          }

          Text(
            text = stringResource(Res.string.prompt_purge_metrics),
            style = MaterialTheme.typography.labelLarge,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
          )

          Row(
            modifier =
              Modifier
                .fillMaxWidth()
                .requiredHeight(60.dp)
                .padding(horizontal = 16.dp)
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Spacer(modifier = Modifier.weight(1.0f))
            TextButton(
              onClick = {
                showConfirm.targetState = false
              },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Text(text = stringResource(Res.string.action_abort))
            }
            TextButton(
              onClick = {
                showConfirm.targetState = false
                onConfirm()
              },
              shape = MaterialTheme.shapes.extraSmall,
            ) {
              Text(text = stringResource(Res.string.action_confirm))
            }
          }
        }
      }
    }
  }

  SlimIconButton(
    onClick = {
      showConfirm.targetState = true
    },
    icon = TablerIcons.ClearAll,
    tint = Colors.Dark.idle,
  )
}
