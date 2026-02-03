package com.misha.pdftts.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
  entities = [BookEntity::class, ChunkEntity::class, ProgressEntity::class],
  version = 1,
  exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
  abstract fun bookDao(): BookDao
  abstract fun chunkDao(): ChunkDao
  abstract fun progressDao(): ProgressDao
}
