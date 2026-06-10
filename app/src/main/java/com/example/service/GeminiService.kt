package com.example.service

import android.util.Base64
import android.util.Log
import com.example.BuildConfig
import com.example.data.model.Flashcard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

data class AnalysisResult(
    val summary: String,
    val tags: List<String>,
    val points: List<String>,
    val flashcards: List<Flashcard>
)

object GeminiService {
    private const val TAG = "GeminiService"
    private const val MODEL_NAME = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL_NAME:generateContent"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Call the Gemini API to analyze any content and return a structured JSON response.
     */
    suspend fun analyzeContent(
        title: String,
        rawContent: String,
        type: String,
        base64Image: String? = null
    ): AnalysisResult = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "Gemini API key is missing or is the placeholder!")
            return@withContext getFallbackResult(title, rawContent, type)
        }

        val requestPrompt = """
            You are "SecondBrain AI", a expert study assistant and knowledge manager.
            Under all circumstances, analyze the following input of type: $type.
            
            Input Details:
            Title: $title
            Content: $rawContent
            
            Based on this information, perform the following tasks:
            1. Generate a concise, study-focused executive summary (2-3 paragraphs max).
            2. Extract 4-8 core educational bulletin points, formulas, or key concepts.
            3. Generate 3-5 high-quality flashcards (questions and answers) for studying this content.
            4. Assign 3-5 smart hierarchical tags (e.g. "Physics", "Thermodynamics", "CheatSheet").
            
            Format your response STRICTLY as a single raw JSON object without markdown syntax, no backticks, and no wrapper text. Ensure it is valid JSON.
            The JSON structure MUST look EXACTLY like this:
            {
               "summary": "Your detailed summary text...",
               "tags": ["tag1", "tag2", "tag3"],
               "points": ["Point 1...", "Point 2...", "Formula 3..."],
               "flashcards": [
                  {"question": "Q1...", "answer": "A1..."},
                  {"question": "Q2...", "answer": "A2..."},
                  {"question": "Q3...", "answer": "A3..."}
               ]
            }
        """.trimIndent()

        try {
            // Construct the parts array
            val partsArray = JSONArray()
            partsArray.put(JSONObject().put("text", requestPrompt))

            // Add multimodal data if present
            if (base64Image != null) {
                val inlineData = JSONObject()
                    .put("mimeType", "image/jpeg")
                    .put("data", base64Image)
                partsArray.put(JSONObject().put("inlineData", inlineData))
            }

            // Create contents object
            val contentObj = JSONObject().put("parts", partsArray)
            val contentsArray = JSONArray().put(contentObj)

            // Optional: Specify JSON format constraint in generation config for Gemini
            val generationConfig = JSONObject()
                .put("responseMimeType", "application/json")

            val rootRequest = JSONObject()
                .put("contents", contentsArray)
                .put("generationConfig", generationConfig)

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = rootRequest.toString().toRequestBody(mediaType)

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: ""
                    Log.e(TAG, "Request failed code: ${response.code}, body: $errorBody")
                    throw Exception("API call returned unsuccessful code: ${response.code}")
                }

                val responseBody = response.body?.string() ?: throw Exception("Empty response body")
                val jsonResponse = JSONObject(responseBody)
                
                // Parse standard Gemini structure
                val candidates = jsonResponse.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val retContent = firstCandidate.getJSONObject("content")
                val parts = retContent.getJSONArray("parts")
                val rawText = parts.getJSONObject(0).getString("text")

                // RawText contains our requested JSON block
                val infoObj = JSONObject(rawText)

                val summary = infoObj.optString("summary", "No summary generated.")
                
                val tagsList = mutableListOf<String>()
                val tagsArr = infoObj.optJSONArray("tags")
                if (tagsArr != null) {
                    for (i in 0 until tagsArr.length()) {
                        tagsList.add(tagsArr.getString(i))
                    }
                }

                val pointsList = mutableListOf<String>()
                val pointsArr = infoObj.optJSONArray("points")
                if (pointsArr != null) {
                    for (i in 0 until pointsArr.length()) {
                        pointsList.add(pointsArr.getString(i))
                    }
                }

                val fcList = mutableListOf<Flashcard>()
                val fcArr = infoObj.optJSONArray("flashcards")
                if (fcArr != null) {
                    for (i in 0 until fcArr.length()) {
                        val fcObj = fcArr.getJSONObject(i)
                        fcList.add(
                            Flashcard(
                                question = fcObj.optString("question", ""),
                                answer = fcObj.optString("answer", "")
                            )
                        )
                    }
                }

                return@withContext AnalysisResult(
                    summary = summary,
                    tags = tagsList,
                    points = pointsList,
                    flashcards = fcList
                )
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error in analyzeContent: ${e.message}", e)
            return@withContext getFallbackResult(title, rawContent, type)
        }
    }

    /**
     * Ask a structured question against all note summaries (acting as local Vector DB context)
     */
    suspend fun askNotes(
        userQuestion: String,
        notesContext: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "You are currently running in Offline Prototype Mode. Provide your Gemini API key in the AI Studio Secrets panel to activate full capabilities.\n\nOffline answer: Make sure to review your key concepts!"
        }

        val requestPrompt = """
            You are "SecondBrain AI", the user's ultimate study helper.
            You have access ONLY to the following stored notes from their personal knowledge base:
            
            === NOTES CONTEXT ===
            $notesContext
            =====================
            
            User's Question: "$userQuestion"
            
            Answer the user's question clearly, concisely, and with educational depth using only or primarily the notes context provided.
            If the context does not contain the answer, politely mention that it is not explicitly in their saved notes, but offer a helpful educational response.
        """.trimIndent()

        try {
            val partsArray = JSONArray().put(JSONObject().put("text", requestPrompt))
            val contentObj = JSONObject().put("parts", partsArray)
            val jsonRequest = JSONObject().put("contents", JSONArray().put(contentObj))

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonRequest.toString().toRequestBody(mediaType)

            val url = "$BASE_URL?key=$apiKey"
            val request = Request.Builder()
                .url(url)
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return@withContext "Chat failed: ${response.code}"
                val responseBody = response.body?.string() ?: return@withContext "Quiet response"
                val jsonResponse = JSONObject(responseBody)
                val rawText = jsonResponse.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                return@withContext rawText
            }
        } catch (e: Exception) {
            return@withContext "Error fetching AI response: ${e.message}"
        }
    }

    /**
     * Robust Offline Fallback if Gemini is not accessible
     */
    private fun getFallbackResult(title: String, rawContent: String, type: String): AnalysisResult {
        val summary = "Offline summary created for '$title' [$type].\nThis is a simulated knowledge assistant response since the system is offline or keys are unconfigured. To enjoy actual deep learning power, connect your Gemini API Key in the AI Studio environment."
        
        val tags = listOf(type.lowercase().replaceFirstChar { it.uppercase() }, "StudyShelf", "SecondBrain")
        
        val points = listOf(
            "Captured concept: '$title'",
            "Format: Identified as $type",
            "Auto-tagged as knowledge repository material",
            "Next review is scheduled under Spaced Repetition SM2 algorithm",
            "Keep studying for continuous progress!"
        )
        
        val flashcards = listOf(
            Flashcard("What is the core subject of this card?", title),
            Flashcard("What media format was used to save this entry?", type),
            Flashcard("How does SecondBrain track when to study this again?", "Through the integrated spaced repetition system!")
        )

        return AnalysisResult(summary, tags, points, flashcards)
    }
}
