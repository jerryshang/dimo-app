package com.wanontech.dimo.ui.metric

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.MR
import com.wanontech.dimo.ModalState
import com.wanontech.dimo.domain.EinSummary
import com.wanontech.dimo.domain.Mission
import com.wanontech.dimo.ui.MissionActions
import compose.icons.TablerIcons
import compose.icons.tablericons.CaretRight
import compose.icons.tablericons.CaretUp
import compose.icons.tablericons.Download
import compose.icons.tablericons.RotateRectangle
import dev.icerock.moko.resources.compose.stringResource

@Composable
fun CapturesPanel(
  captures: List<EinSummary>,
  showDetails: Boolean,
  updateShowDetails: (Boolean) -> Unit,
  updateModalState: (ModalState) -> Unit,
  mission: Mission,
  missionActions: MissionActions,
  modifier: Modifier = Modifier,
) {
  val listState = rememberLazyListState()
  val autoScroll by remember { mutableStateOf(true) }

  LaunchedEffect(captures) {
    if (captures.isNotEmpty() && autoScroll) {
      listState.animateScrollToItem(captures.size - 1)
    }
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.Bottom,
  ) {
    AnimatedVisibility(
      visible = showDetails,
    ) {
      if (captures.isNotEmpty()) {
        LazyColumn(
          state = listState,
          modifier =
            Modifier.fillMaxWidth()
              .verticalScroll(rememberScrollState())
              .weight(1.0f, fill = false)
              .heightIn(min = 0.dp, max = 88.dp),
//              .padding(8.dp),
        ) {
          items(captures) { summary ->
            CapturingItem(
              summary,
              action = { updateModalState(ModalState.TargetsAdd(it.ein)) },
              modifier = Modifier.fillMaxWidth(), // .padding(8.dp),
            )
          }
        }
      } else {
        Text(
          text = stringResource(MR.strings.prompt_no_data),
          color = Color.DarkGray,
        )
      }
    }

    Row(
      horizontalArrangement = Arrangement.Start,
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier.requiredHeight(32.dp),
    ) {
      IconButton(
        onClick = { updateShowDetails(!showDetails) },
        modifier = Modifier.requiredSize(24.dp),
      ) {
        Icon(
          imageVector = if (showDetails) TablerIcons.CaretUp else TablerIcons.CaretRight,
          contentDescription = null,
        )
      }
      Text(
        text = captures.size.toString(),
        style = MaterialTheme.typography.titleSmall,
        fontFamily = FontFamily.SansSerif,
      )
      Text("/")
      Text(
        text = captures.fold(0) { acc, s -> acc + s.total }.toString(),
        style = MaterialTheme.typography.titleSmall,
        fontFamily = FontFamily.SansSerif,
      )
      Spacer(modifier = Modifier.weight(1.0f))

      // start a new mission
      IconButton(
        onClick = { missionActions.newMission() },
        modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
      ) {
        Icon(
          imageVector = TablerIcons.RotateRectangle,
          contentDescription = null,
          modifier = Modifier.size(24.dp),
        )
      }

      // export current mission
      IconButton(
        onClick = {
          val metrics = missionActions.metrics(mission.id)
//          export(metrics)
        },
        modifier = Modifier.padding(end = 12.dp).requiredSize(24.dp),
      ) {
        Icon(
          imageVector = TablerIcons.Download,
          contentDescription = null,
          modifier = Modifier.size(24.dp),
        )
      }
    }
  }
}
