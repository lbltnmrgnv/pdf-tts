package com.misha.pdftts.data

import android.content.ContentResolver
import android.net.Uri
import com.misha.pdftts.data.db.BookDao
import com.misha.pdftts.data.db.BookEntity
import com.misha.pdftts.data.db.ChunkDao
import com.misha.pdftts.data.db.ChunkEntity
import com.misha.pdftts.data.db.ProgressDao
import com.misha.pdftts.data.db.ProgressEntity
import com.misha.pdftts.data.net.ApiClient
import kotlinx.coroutines.flow.Flow
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

class BooksRepository(
  private val contentResolver: ContentResolver,
  private val bookDao: BookDao,
  private val chunkDao: ChunkDao,
  private val progressDao: ProgressDao,
) {

  fun observeBooks(): Flow<List<BookEntity>> = bookDao.observeBooks()

  suspend fun importBook(localUri: Uri, fileName: String, mimeType: String): Long {
    val bookId = bookDao.insertBook(
      BookEntity(
        title = fileName.substringBeforeLast('.', missingDelimiterValue = fileName),
        localUri = localUri.toString(),
        fileName = fileName,
        mimeType = mimeType,
      )
    )
    progressDao.upsert(ProgressEntity(bookId = bookId, chunkIndex = 0))
    return bookId
  }

  suspend fun extractAndSave(book: BookEntity): Int {
    val uri = Uri.parse(book.localUri)
    val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() }
      ?: throw IllegalStateException("Cannot read file")

    val mt = (book.mimeType.ifBlank { "application/octet-stream" }).toMediaType()
    val body = bytes.toRequestBody(mt)
    val part = MultipartBody.Part.createFormData("file", book.fileName, body)

    val resp = ApiClient.extractApi.extract(part)

    val chunks = resp.chunks.mapIndexed { idx, text ->
      ChunkEntity(bookId = book.id, idx = idx, text = text)
    }
    chunkDao.deleteChunks(book.id)
    chunkDao.insertChunks(chunks)

    // update title from backend if we got a better one
    // (simple approach: delete+insert not ideal; we skip for MVP)

    return chunks.size
  }

  suspend fun getProgress(bookId: Long): ProgressEntity? = progressDao.get(bookId)

  suspend fun saveProgress(bookId: Long, chunkIndex: Int) {
    progressDao.upsert(ProgressEntity(bookId = bookId, chunkIndex = chunkIndex))
  }
}
