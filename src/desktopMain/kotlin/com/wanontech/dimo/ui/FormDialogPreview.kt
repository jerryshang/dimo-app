package com.wanontech.dimo.ui

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.wanontech.dimo.ui.components.FormDialog

@Composable
@Preview
fun FormDialogPreview() {
  FormDialog("title", "old", {}, {}) {
    Text("text1")
    Text("text2")
    Text("text3")
  }
}
