package com.wanontech.dimo.ui

@Suppress("ktlint:standard:property-naming")
object NavRoutes {
  const val Root = "root"
  const val Prefs = "prefs"
  const val Subjects = "subjects"
  const val History = "history"
  const val ArgCurrentOnly = "currentOnly"
  const val ArgPopup = "popup"
  const val HistoryRoute = "$History/{$ArgCurrentOnly}/{$ArgPopup}"

  fun history(
    currentOnly: Boolean,
    popup: Boolean,
  ) = "$History/$currentOnly/$popup"
}

data class AppNavigator(
  val openPrefs: () -> Unit,
  val openSubjects: () -> Unit,
  val openHistory: (Boolean, Boolean) -> Unit,
  val closeOverlays: () -> Unit,
)
