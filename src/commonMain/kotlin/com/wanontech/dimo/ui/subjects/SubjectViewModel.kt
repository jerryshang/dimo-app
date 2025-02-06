package com.wanontech.dimo.ui.subjects

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.wanontech.dimo.Event
import com.wanontech.dimo.EventManager
import com.wanontech.dimo.Preset
import com.wanontech.dimo.UserPreferences
import com.wanontech.dimo.cloud.HttpCloudDataService
import com.wanontech.dimo.data.SubjectRepository
import com.wanontech.dimo.domain.Subject
import com.wanontech.dimo.jsonSerde
import com.wanontech.dimo.readJsonFile
import com.wanontech.dimo.resources.Res
import com.wanontech.dimo.resources.prompt_error_download_subjects
import com.wanontech.helper.id
import io.github.aakira.napier.Napier
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SubjectViewModel(
  private val subjectRepo: SubjectRepository,
  private val prefsStream: StateFlow<UserPreferences>,
  private val eventsHolder: EventManager,
) : ViewModel() {
  private val _syncState = MutableStateFlow(SubjectSyncState.Idle)
  val syncState: StateFlow<SubjectSyncState> get() = _syncState.asStateFlow()

  val subjects = subjectRepo.subjects()

  fun downloadSubjects() {
    viewModelScope.launch {
      _syncState.emit(SubjectSyncState.Downloading)
      try {
        // FIXME: move it to cloud ctrl service
        val remoteSubjects =
          HttpCloudDataService
            .instance(prefsStream.value.cloudData.credential, "")
            .client
            .get("${prefsStream.value.cloudData.endpoint}/cloud/subjects")
            .body<List<Subject>>()
        val localSubjects = subjectRepo.allSubjects()

        val subjects = mutableListOf<Subject>()
        remoteSubjects.forEach { remoteSubject ->
          val localSubject = localSubjects.find { it.id == remoteSubject.id }
          if (localSubject == null) {
            val noEinConflict = localSubjects.none { it.ein == remoteSubject.ein }
            if (noEinConflict) {
              subjects.add(remoteSubject.copy(source = Subject.Source.Cloud))
            }
          } else {
            subjects.add(remoteSubject.copy(note = localSubject.note))
          }
        }
        subjects.forEach {
          subjectRepo.createOrUpdateSubject(it)
        }
      } catch (e: Exception) {
        eventsHolder.post(
          Event.Level.Error,
          Res.string.prompt_error_download_subjects,
          detail = "${e.message}",
        )
        Napier.e("download subject error", e)
      } finally {
        _syncState.emit(SubjectSyncState.Idle)
      }
    }
  }

  fun uploadSubjects() {
    viewModelScope.launch {
    }
  }

  fun loadSubjects() =
    viewModelScope.launch(Dispatchers.IO) {
      val preset = jsonSerde.decodeFromString<Preset>(readJsonFile("preset"))
      preset.subjects.forEach { subject ->
        subjectRepo.createOrUpdateSubject(subject)
      }
    }

  fun saveSubject(subject: Subject) =
    viewModelScope.launch(Dispatchers.IO) {
      subjectRepo.createOrUpdateSubject(subject)
    }

  fun saveAsSubject(ein: String) =
    viewModelScope.launch(Dispatchers.IO) {
      subjectRepo.createOrUpdateSubject(
        Subject(
          id = id(),
          ein = ein,
          note = ein.takeLast(4),
          active = false,
          source = Subject.Source.Local,
        ),
      )
    }

  fun removeSubject(subject: Subject) =
    viewModelScope.launch(Dispatchers.IO) {
      subjectRepo.removeSubjects(subject.id.toString())
    }
}
