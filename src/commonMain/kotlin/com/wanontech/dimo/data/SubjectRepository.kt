package com.wanontech.dimo.data

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.wanontech.dimo.domain.Subject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map

class SubjectRepository(
  val db: Database,
) {
  fun subjects() =
    db.subjectQueries
      .selectAll()
      .asFlow()
      .mapToList(Dispatchers.IO)
      .map { rows -> rows.map { Subject.from(it) } }

  fun allSubjects() =
    db.subjectQueries
      .selectAll()
      .executeAsList()
      .map { Subject.from(it) }

  fun createOrUpdateSubject(subject: Subject) =
    db.subjectQueries.upsert(
      id = subject.id.toString(),
      ein = subject.ein,
      note = subject.note ?: "",
      active = if (subject.active) 1 else 0,
      source = subject.source.name,
    )

  fun removeSubjects(vararg ids: String) = db.subjectQueries.delete(ids.toList())
}
