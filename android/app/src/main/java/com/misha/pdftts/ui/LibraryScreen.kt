package com.misha.pdftts.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LibraryScreen() {
  Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
    Text("Library (MVP)")
    Text("TODO: import .fb2/.pdf via SAF, upload to backend, save to Room")
    Text("TODO: open player and speak chunks via Android TTS")
  }
}
