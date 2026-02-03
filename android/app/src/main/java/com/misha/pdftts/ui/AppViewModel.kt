package com.misha.pdftts.ui

import android.app.Application
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.misha.pdftts.data.BooksRepository
import com.misha.pdftts.data.db.AppDatabase
import com.misha.pdftts.data.db.BookEntity
import com.misha.pdftts.tts.TtsPlayer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class UiState {
  data object Library : UiState()
  data class Player(val book: BookEntity) : UiState()
}

class AppViewModel(app: Application) : AndroidViewModel(app) {
  private val db: AppDatabase = Room.databaseBuilder(app, AppDatabase::class.java, "pdf_tts.db").build()

  private val repo = BooksRepository(
    contentResolver = app.contentResolver,
    bookDao = db.bookDao(),
    chunkDao = db.chunkDao(),
    progressDao = db.progressDao(),
  )

  val books = repo.observeBooks()

  private val _uiState = MutableStateFlow<UiState>(UiState.Library)
  val uiState: StateFlow<UiState> = _uiState.asStateFlow()

  private val tts = TtsPlayer(app)

  private val _status = MutableStateFlow<String?>(null)
  val status: StateFlow<String?> = _status.asStateFlow()

  fun importAndExtract(uri: Uri, fileName: String, mimeType: String) {
    // Persist permission (best effort)
    try {
      getApplication<Application>().contentResolver.takePersistableUriPermission(
        uri,
        Intent.FLAG_GRANT_READ_URI_PERMISSION,
      )
    } catch (_: Throwable) {
      // ignore (some providers don't allow)
    }

    viewModelScope.launch {
      _status.value = "Importing…"
      val bookId = repo.importBook(uri, fileName, mimeType)
      val toExtract = db.bookDao().getBook(bookId) ?: run {
        _status.value = "Imported, but book not found in DB"
        return@launch
      }

      _status.value = "Extracting…"
      val count = repo.extractAndSave(toExtract)
      _status.value = "Ready ($count chunks)"
    }
  }

  fun openPlayer(book: BookEntity) {
    _uiState.value = UiState.Player(book)
  }

  fun backToLibrary() {
    tts.stop()
    _uiState.value = UiState.Library
  }

  fun speakBook(book: BookEntity, rate: Float = 1.0f) {
    viewModelScope.launch {
      _status.value = "TTS init…"
      tts.init()
      tts.setRate(rate)

      val chunks = db.chunkDao().getChunks(book.id)
      if (chunks.isEmpty()) {
        _status.value = "No chunks yet"
        return@launch
      }
      val progress = repo.getProgress(book.id)
      val idx = (progress?.chunkIndex ?: 0).coerceIn(0, chunks.size - 1)
      _status.value = "Speaking chunk ${idx + 1}/${chunks.size}"
      tts.speak(chunks[idx].text)
      repo.saveProgress(book.id, idx)
    }
  }

  override fun onCleared() {
    super.onCleared()
    tts.shutdown()
  }
}
