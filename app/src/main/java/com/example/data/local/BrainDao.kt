package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.BrainEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface BrainDao {
    @Query("SELECT * FROM brain_entries ORDER BY createdAt DESC")
    fun getAllEntries(): Flow<List<BrainEntry>>

    @Query("SELECT * FROM brain_entries WHERE id = :id")
    fun getEntryById(id: Int): Flow<BrainEntry?>

    @Query("SELECT * FROM brain_entries WHERE id = :id")
    suspend fun getEntryByIdSync(id: Int): BrainEntry?

    @Query("""
        SELECT * FROM brain_entries 
        WHERE title LIKE '%' || :query || '%' 
        OR rawContent LIKE '%' || :query || '%' 
        OR tags LIKE '%' || :query || '%' 
        OR summary LIKE '%' || :query || '%'
        ORDER BY createdAt DESC
    """)
    fun searchEntries(query: String): Flow<List<BrainEntry>>

    @Query("SELECT * FROM brain_entries WHERE nextReviewDate <= :currentTime ORDER BY nextReviewDate ASC")
    fun getDueEntries(currentTime: Long): Flow<List<BrainEntry>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: BrainEntry): Long

    @Update
    suspend fun updateEntry(entry: BrainEntry)

    @Delete
    suspend fun deleteEntry(entry: BrainEntry)

    @Query("DELETE FROM brain_entries WHERE id = :id")
    suspend fun deleteById(id: Int)
}
