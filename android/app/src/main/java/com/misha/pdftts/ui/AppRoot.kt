package com.misha.pdftts.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun AppRoot(vm: AppViewModel) {
  val state by vm.uiState.collectAsState()

  when (val s = state) {
    is UiState.Library -> LibraryScreen(vm)
    is UiState.Player -> PlayerScreen(vm, s.book)
  }
}

@Composable
private fun LibraryScreen(vm: AppViewModel) {
  val books by vm.books.collectAsState(initial = emptyList())
  val status by vm.status.collectAsState()

  val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
    if (uri != null) {
      // Best-effort filename/type from uri
      val name = uri.lastPathSegment?.substringAfterLast('/') ?: "book"
      val mime = "application/octet-stream"
      vm.importAndExtract(uri, name, mime)
    }
  }

  Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Button(onClick = {
        picker.launch(arrayOf("application/pdf", "application/xml", "text/xml", "application/octet-stream"))
      }) {
        Text("Import FB2/PDF")
      }
    }

    if (status != null) {
      Text("Status: $status")
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      items(books) { b ->
        Column(modifier = Modifier
          .clickable { vm.openPlayer(b) }
          .padding(8.dp)) {
          Text(b.title)
          Text("${b.fileName} • ${b.mimeType}")
        }
      }
    }
  }
}

@Composable
private fun PlayerScreen(vm: AppViewModel, book: com.misha.pdftts.data.db.BookEntity) {
  val status by vm.status.collectAsState()

  Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Text("Player")
    Text(book.title)

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
      Button(onClick = { vm.speakBook(book, rate = 1.0f) }) { Text("Play") }
      Button(onClick = { vm.backToLibrary() }) { Text("Back") }
    }

    if (status != null) {
      Text("Status: $status")
    }
  }
}
