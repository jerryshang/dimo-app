package com.wanontech.dimo.ui.home.widget

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.wanontech.dimo.Event
import com.wanontech.dimo.domain.SubjectSummary
import com.wanontech.dimo.module.RfStatus
import com.wanontech.dimo.ui.LocalActions
import com.wanontech.dimo.ui.LocalEventsHolder
import com.wanontech.dimo.ui.LocalModule
import com.wanontech.dimo.ui.LocalUpdateUiState
import com.wanontech.dimo.ui.Screen
import com.wanontech.dimo.ui.theme.Colors
import com.wanontech.dimo.ui.theme.Sizes
import compose.icons.TablerIcons
import compose.icons.tablericons.AccessPoint
import compose.icons.tablericons.AccessPointOff
import compose.icons.tablericons.ChartArcs
import compose.icons.tablericons.RotateClockwise
import compose.icons.tablericons.Target

@Composable
fun MissionActionsBar(
  subjectSummaries: List<SubjectSummary>,
  modifier: Modifier = Modifier,
) {
  val module = LocalModule.current
  val updateUiState = LocalUpdateUiState.current
  val actions = LocalActions.current
  val eventsHolder = LocalEventsHolder.current

  var detecting by remember(subjectSummaries, module) {
    mutableStateOf(
//      module.functionMode == FunctionMode.Detect ||
      subjectSummaries.isNotEmpty(),
    )
  }

  var working by remember { mutableStateOf(false) }

  Column(
    modifier =
      modifier
        .background(
          color = Colors.container,
          shape = MaterialTheme.shapes.extraSmall,
        ).border(
          width = 1.dp,
          color = Colors.background,
          shape = MaterialTheme.shapes.extraSmall,
        ),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.SpaceAround,
  ) {
    IconButton(
      onClick = {
        actions.newMission()
      },
      modifier = Modifier.size(Sizes.buttonBigger),
    ) {
      Icon(
        imageVector = TablerIcons.RotateClockwise,
        contentDescription = null,
        tint = Colors.active,
        modifier = Modifier.size(Sizes.iconBigger),
      )
    }

    if (false) {
      IconButton(
        onClick = {
          working = !working
          if (working) {
            eventsHolder.notify(Event.Level.Warning, message = "Not implemented yet.")
          } else {
            eventsHolder.notify(Event.Level.Warning, message = "Not implemented yet.")
          }
        },
        modifier =
          Modifier
            .size(Sizes.buttonBigger)
            .background(
              color = if (working) Colors.background else Color.Unspecified,
              shape = MaterialTheme.shapes.extraSmall,
            ),
      ) {
        Crossfade(targetState = working) { working ->
          if (!working) {
            Icon(
              imageVector = TablerIcons.AccessPointOff,
              contentDescription = null,
              tint = Colors.active,
              modifier = Modifier.size(Sizes.iconBigger),
            )
          } else {
            Icon(
              imageVector = TablerIcons.AccessPoint,
              contentDescription = null,
              tint = Colors.idle,
              modifier = Modifier.size(Sizes.iconBigger),
            )
          }
        }
      }
    }

    IconButton(
      enabled = module.active,
      onClick = {
        detecting = !detecting
        if (detecting) {
          updateUiState(Screen.History(currentOnly = true, popup = true))
        } else {
          actions.deactivateSubjects()
          actions.deliverSubjects(listOf())
        }
      },
      modifier =
        Modifier
          .size(Sizes.buttonBigger)
          .background(
            color =
              if (module.active) {
                if (module.rfStatus == RfStatus.Off) {
                  Color.Unspecified
                } else {
                  Colors.background
                }
              } else {
                Colors.locked
              },
            shape = MaterialTheme.shapes.extraSmall,
          ),
    ) {
      Crossfade(targetState = detecting) { detecting ->
        if (detecting) {
          Icon(
            imageVector = TablerIcons.Target,
            contentDescription = null,
            tint = Colors.active,
            modifier = Modifier.size(Sizes.iconBigger),
          )
        } else {
          Icon(
            imageVector = TablerIcons.ChartArcs,
            contentDescription = null,
            tint = Colors.active,
            modifier = Modifier.size(Sizes.iconBigger),
          )
        }
      }
    }
  }
}
