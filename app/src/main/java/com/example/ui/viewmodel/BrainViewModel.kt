package com.example.ui.viewmodel

import android.app.Application
import android.util.Base64
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BrainDatabase
import com.example.data.model.BrainEntry
import com.example.data.model.Flashcard
import com.example.data.repository.BrainRepository
import com.example.service.GeminiService
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

class BrainViewModel(
    application: Application,
    private val repository: BrainRepository
) : AndroidViewModel(application) {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing = _isAnalyzing.asStateFlow()

    private val _analysisError = MutableStateFlow<String?>(null)
    val analysisError = _analysisError.asStateFlow()

    // Reactively filter items based on search query
    @OptIn(ExperimentalCoroutinesApi::class)
    val allEntries: StateFlow<List<BrainEntry>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.allEntries
            } else {
                repository.searchEntries(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Reactively track due items for flashcards/revision
    val dueEntries: StateFlow<List<BrainEntry>> = repository.getDueEntries(System.currentTimeMillis())
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Active Chat Bot Session
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage(
                content = "Hi! I am your SecondBrain Assistant. Ask me anything from your stored knowledge base, lecture notes, or textbooks!",
                isUser = false
            )
        )
    )
    val chatMessages = _chatMessages.asStateFlow()

    private val _isChatLoading = MutableStateFlow(false)
    val isChatLoading = _isChatLoading.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearAnalysisError() {
        _analysisError.value = null
    }

    /**
     * AI-Powered content ingestion. Sends to Gemini for tags, summary, extractedPoints, flashcards
     */
    fun addBrainEntry(
        title: String,
        rawContent: String,
        type: String,
        base64Image: String? = null,
        sourceUrl: String? = null,
        localFilePath: String? = null,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isAnalyzing.value = true
            _analysisError.value = null
            try {
                // Call Gemini Service for summary evaluation
                val result = GeminiService.analyzeContent(
                    title = title,
                    rawContent = rawContent,
                    type = type,
                    base64Image = base64Image
                )

                // Split tags into comma string
                val tagsString = result.tags.joinToString(",")
                
                // Format points separated by newline
                val pointsString = result.points.joinToString("\n")

                val newEntry = BrainEntry(
                    title = title,
                    rawContent = rawContent,
                    type = type,
                    summary = result.summary,
                    extractedPoints = pointsString,
                    sourceUrl = sourceUrl,
                    localFilePath = localFilePath,
                    tags = tagsString,
                    flashcards = result.flashcards,
                    nextReviewDate = System.currentTimeMillis() + (1 * 24 * 60 * 60 * 1000L), // Next day
                    intervalDays = 1,
                    repetitionCount = 0
                )

                repository.insertEntry(newEntry)
                onSuccess()
            } catch (e: Exception) {
                Log.e("BrainViewModel", "Failed to analyze brain entry: ${e.message}", e)
                _analysisError.value = "Failed to evaluate via AI. Check your connections or configured API Key."
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    /**
     * Ask dynamic questions based on aggregated database knowledge.
     */
    fun askNotes(question: String) {
        if (question.isBlank()) return
        
        // Add User message
        _chatMessages.value = _chatMessages.value + ChatMessage(content = question, isUser = true)
        _isChatLoading.value = true

        viewModelScope.launch {
            try {
                // Gather database context
                val entries = allEntries.value
                val contextBuilder = StringBuilder()
                
                if (entries.isEmpty()) {
                    contextBuilder.append("The user hasn't saved or imported any notes yet. The database is empty.")
                } else {
                    entries.take(15).forEach { entry ->
                        contextBuilder.append("NOTE TITLE: ${entry.title} (${entry.type})\n")
                        contextBuilder.append("CONTENT: ${entry.rawContent}\n")
                        if (entry.summary.isNotBlank()) {
                            contextBuilder.append("EXECUTIVE SUMMARY: ${entry.summary}\n")
                        }
                        if (entry.tags.isNotBlank()) {
                            contextBuilder.append("TAGS: ${entry.tags}\n")
                        }
                        contextBuilder.append("----------------------------\n\n")
                    }
                }

                val notesContext = contextBuilder.toString()
                val response = GeminiService.askNotes(question, notesContext)

                _chatMessages.value = _chatMessages.value + ChatMessage(content = response, isUser = false)
            } catch (e: Exception) {
                _chatMessages.value = _chatMessages.value + ChatMessage(
                    content = "Unable to process context: ${e.message}",
                    isUser = false
                )
            } finally {
                _isChatLoading.value = false
            }
        }
    }

    fun clearChat() {
        _chatMessages.value = listOf(
            ChatMessage(
                content = "SecondBrain database index refreshed! Ask me anything about your stored knowledge notes.",
                isUser = false
            )
        )
    }

    /**
     * Spaced Repetition sm2 action
     */
    fun reviewEntry(entry: BrainEntry, wasSuccessful: Boolean) {
        viewModelScope.launch {
            val nextInterval = if (wasSuccessful) {
                when (entry.intervalDays) {
                    1 -> 3
                    3 -> 7
                    7 -> 14
                    14 -> 30
                    else -> 60
                }
            } else {
                1 // Reset on memory failure
            }

            val nextRep = if (wasSuccessful) entry.repetitionCount + 1 else 0
            val nextReview = System.currentTimeMillis() + (nextInterval * 24 * 60 * 60 * 1000L) // in Ms

            val updatedEntry = entry.copy(
                intervalDays = nextInterval,
                repetitionCount = nextRep,
                nextReviewDate = nextReview
            )
            repository.updateEntry(updatedEntry)
        }
    }

    fun deleteEntry(entry: BrainEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }

    fun deleteById(id: Int) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    fun toggleFavorite(entry: BrainEntry) {
        viewModelScope.launch {
            repository.updateEntry(entry.copy(isFavorite = !entry.isFavorite))
        }
    }
}

class BrainViewModelFactory(
    private val application: Application,
    private val repository: BrainRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BrainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BrainViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
