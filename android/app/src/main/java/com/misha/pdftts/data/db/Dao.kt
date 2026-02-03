package com.misha.pdftts.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
  @Query("SELECT * FROM books ORDER BY createdAt DESC")
  fun observeBooks(): Flow<List<BookEntity>>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertBook(book: BookEntity): Long

  @Query("SELECT * FROM books WHERE id = :bookId")
  suspend fun getBook(bookId: Long): BookEntity?

  @Query("DELETE FROM books WHERE id = :bookId")
  suspend fun deleteBook(bookId: Long)
}

@Dao
interface ChunkDao {
  @Query("SELECT * FROM chunks WHERE bookId = :bookId ORDER BY idx ASC")
  fun observeChunks(bookId: Long): Flow<List<ChunkEntity>>

  @Query("SELECT * FROM chunks WHERE bookId = :bookId ORDER BY idx ASC")
  suspend fun getChunks(bookId: Long): List<ChunkEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertChunks(chunks: List<ChunkEntity>)

  @Query("DELETE FROM chunks WHERE bookId = :bookId")
  suspend fun deleteChunks(bookId: Long)
}

@Dao
interface ProgressDao {
  @Query("SELECT * FROM progress WHERE bookId = :bookId")
  suspend fun get(bookId: Long): ProgressEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsert(progress: ProgressEntity)
}
