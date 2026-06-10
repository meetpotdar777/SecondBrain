package com.example.data.repository

import com.example.data.local.BrainDao
import com.example.data.model.BrainEntry
import kotlinx.coroutines.flow.Flow

class BrainRepository(private val brainDao: BrainDao) {
    val allEntries: Flow<List<BrainEntry>> = brainDao.getAllEntries()

    fun getEntryById(id: Int): Flow<BrainEntry?> = brainDao.getEntryById(id)

    suspend fun getEntryByIdSync(id: Int): BrainEntry? = brainDao.getEntryByIdSync(id)

    fun searchEntries(query: String): Flow<List<BrainEntry>> = brainDao.searchEntries(query)

    fun getDueEntries(currentTime: Long): Flow<List<BrainEntry>> = brainDao.getDueEntries(currentTime)

    suspend fun insertEntry(entry: BrainEntry): Long = brainDao.insertEntry(entry)

    suspend fun updateEntry(entry: BrainEntry) = brainDao.updateEntry(entry)

    suspend fun deleteEntry(entry: BrainEntry) = brainDao.deleteEntry(entry)

    suspend fun deleteById(id: Int) = brainDao.deleteById(id)
}
