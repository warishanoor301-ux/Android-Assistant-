package com.androidassistant.ai

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class GeminiServiceTest {
    @Test fun requestSendsTextAndKeyInHeaderNotUrl() = runBlocking {
        val server = MockWebServer()
        try {
            server.enqueue(MockResponse().setBody("""{"candidates":[{"content":{"parts":[{"text":"Hello"}]}}]}""").setHeader("Content-Type", "application/json"))
            server.start()
            val service = Retrofit.Builder().baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create()).build().create(GeminiService::class.java)
            val response = service.generate("test-key", GeminiRequest(listOf(GeminiContent("user", listOf(GeminiPart(text = "Hi"))))))
            val request = server.takeRequest()
            assertEquals("POST", request.method)
            assertEquals("/v1beta/models/gemini-3.5-flash-lite:generateContent", request.path)
            assertEquals("test-key", request.getHeader("x-goog-api-key"))
            assertEquals(true, request.body.readUtf8().contains("Hi"))
            assertEquals("Hello", extractGeminiText(response))
        } finally {
            server.shutdown()
        }
    }
    @Test fun ignoresThoughtPartsAndEmptyResponses() {
        val response = GeminiResponse(listOf(GeminiCandidate(GeminiContent(parts = listOf(GeminiPart("hidden", true), GeminiPart("answer"))))))
        assertEquals("answer", extractGeminiText(response))
        assertNull(extractGeminiText(GeminiResponse()))
    }
}
