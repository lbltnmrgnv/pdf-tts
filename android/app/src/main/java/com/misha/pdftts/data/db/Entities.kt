package com.misha.pdftts.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val title: String,
  val localUri: String,
  val fileName: String,
  val mimeType: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "chunks")
data class ChunkEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val bookId: Long,
  val idx: Int,
  val text: String,
)

@Entity(tableName = "progress")
data class ProgressEntity(
  @PrimaryKey val bookId: Long,
  val chunkIndex: Int,
  val updatedAt: Long = System.currentTimeMillis(),
)
