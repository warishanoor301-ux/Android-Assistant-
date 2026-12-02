package com.androidassistant.ai

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

data class GeminiPart(val text: String? = null, val thought: Boolean? = null)
data class GeminiContent(val role: String? = null, val parts: List<GeminiPart> = emptyList())
data class GeminiGenerationConfig(val maxOutputTokens: Int = 1024)
data class GeminiRequest(val contents: List<GeminiContent>, val generationConfig: GeminiGenerationConfig = GeminiGenerationConfig())
data class GeminiCandidate(val content: GeminiContent? = null)
data class GeminiResponse(val candidates: List<GeminiCandidate>? = null)

interface GeminiService {
    @POST("v1beta/models/gemini-3.5-flash-lite:generateContent")
    suspend fun generate(@Header("x-goog-api-key") key: String, @Body request: GeminiRequest): GeminiResponse
}

fun createGeminiService(): GeminiService {
    // Fixed HTTPS origin, no redirect forwarding of the API-key header, no HTTP logging.
    val client = OkHttpClient.Builder()
        .followRedirects(false)
        .followSslRedirects(false)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .build()
    return Retrofit.Builder().baseUrl("https://generativelanguage.googleapis.com/")
        .client(client).addConverterFactory(GsonConverterFactory.create()).build()
        .create(GeminiService::class.java)
}

/** Ignore non-user-facing reasoning parts, if the provider returns any. */
fun extractGeminiText(response: GeminiResponse): String? = response.candidates?.firstOrNull()?.content?.parts
    ?.filter { it.thought != true }
    ?.mapNotNull { it.text }
    ?.joinToString("\n")
    ?.trim()
    ?.takeIf { it.isNotEmpty() }
