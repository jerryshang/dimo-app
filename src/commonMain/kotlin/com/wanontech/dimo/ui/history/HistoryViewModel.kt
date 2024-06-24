package com.wanontech.dimo.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.benasher44.uuid.Uuid
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class HistoryViewModel : ViewModel() {
  private val _dataFilterStream = MutableStateFlow(DataFilter(listOf()))
  val dataFilterStream: StateFlow<DataFilter> = _dataFilterStream.asStateFlow()

  fun updateDataFilter(filter: DataFilter) =
    viewModelScope.launch {
      _dataFilterStream.emit(filter)
    }

  data class DataFilter(
    val missionIds: List<Uuid>,
  )
}
