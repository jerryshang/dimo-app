package com.wanontech.dimo.ui.subjects

import com.wanontech.dimo.domain.Subject

data class SubjectActions(
  val saveSubject: (Subject) -> Unit,
  val saveAsSubject: (String) -> Unit,
  val deleteSubject: (Subject) -> Unit,
  val downloadSubjects: () -> Unit,
  val uploadSubjects: () -> Unit,
)
