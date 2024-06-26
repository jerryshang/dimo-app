package com.wanontech.dimo.ui.events

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.wanontech.dimo.Event

@Composable
expect fun CopyInvoker(
  events: List<Event>,
  modifier: Modifier = Modifier,
) 
