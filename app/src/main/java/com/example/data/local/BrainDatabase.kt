package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.BrainEntry
import com.example.data.model.FlashcardConverters

@Database(entities = [BrainEntry::class], version = 2, exportSchema = false)
@TypeConverters(FlashcardConverters::class)
abstract class BrainDatabase : RoomDatabase() {
    abstract fun brainDao(): BrainDao

    companion object {
        @Volatile
        private var INSTANCE: BrainDatabase? = null

        fun getDatabase(context: Context): BrainDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BrainDatabase::class.java,
                    "second_brain_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
