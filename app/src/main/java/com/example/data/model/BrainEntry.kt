package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters

@Entity(tableName = "brain_entries")
@TypeConverters(FlashcardConverters::class)
data class BrainEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val rawContent: String,
    val type: String, // TEXT, PDF, YOUTUBE, IMAGE, VOICE
    val createdAt: Long = System.currentTimeMillis(),
    val summary: String = "",
    val extractedPoints: String = "", // Newline-separated bullet points or key formulas
    val sourceUrl: String? = null,
    val localFilePath: String? = null, // Path to local images or simulated voice memos
    val tags: String = "", // Comma-separated smart tags
    val flashcards: List<Flashcard> = emptyList(),
    val nextReviewDate: Long = System.currentTimeMillis(), // For Spaced Repetition (SM2 inspired)
    val intervalDays: Int = 1, // Days before next review (1, 3, 7, 14, 30)
    val repetitionCount: Int = 0,
    val isFavorite: Boolean = false
)
