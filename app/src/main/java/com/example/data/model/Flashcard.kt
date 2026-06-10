package com.example.data.model

import androidx.room.TypeConverter
import org.json.JSONArray
import org.json.JSONObject

data class Flashcard(
    val question: String,
    val answer: String
)

class FlashcardConverters {
    @TypeConverter
    fun fromFlashcardList(value: List<Flashcard>?): String {
        if (value == null) return "[]"
        val array = JSONArray()
        for (fc in value) {
            val obj = JSONObject()
            obj.put("question", fc.question)
            obj.put("answer", fc.answer)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toFlashcardList(value: String?): List<Flashcard> {
        if (value.isNullOrBlank()) return emptyList()
        val list = mutableListOf<Flashcard>()
        try {
            val array = JSONArray(value)
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                list.add(
                    Flashcard(
                        question = obj.optString("question", ""),
                        answer = obj.optString("answer", "")
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return list
    }
}
