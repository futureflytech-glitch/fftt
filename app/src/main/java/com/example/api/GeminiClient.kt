package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    val service: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    /**
     * Checks if the Gemini API key is valid or a placeholder
     */
    fun isApiKeyAvailable(): Boolean {
        val key = BuildConfig.GEMINI_API_KEY
        return !key.isNullOrBlank() && 
               key != "MY_GEMINI_API_KEY" && 
               key != "placeholder" && 
               !key.startsWith("YOUR_")
    }

    /**
     * Call the Gemini REST API to request study assistance
     */
    suspend fun getTutorResponse(prompt: String, context: String = ""): Result<String> {
        if (!isApiKeyAvailable()) {
            return Result.failure(Exception("API_KEY_MISSING"))
        }

        val fullSystemInstruction = "You are AERO-AI, a helpful, highly knowledgeable academic tutor at Future Fly Academy specializing in drone engineering, aerospace technology, and autonomous pilot systems. Keep your explanations concise, visually structured with bullet points where appropriate, and tailored to students."

        val finalPrompt = if (context.isNotEmpty()) {
            "Course/Topic Context: $context\n\nStudent Query: $prompt"
        } else {
            prompt
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = finalPrompt)))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(GeminiPart(text = fullSystemInstruction))
            )
        )

        return try {
            val response = service.generateContent(BuildConfig.GEMINI_API_KEY, request)
            val generatedText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (!generatedText.isNullOrBlank()) {
                Result.success(generatedText)
            } else {
                Result.failure(Exception("EMPTY_RESPONSE"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
