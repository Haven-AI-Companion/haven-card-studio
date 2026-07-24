package xyz.ssfdre38.haven.cardstudio.data.network

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import xyz.ssfdre38.haven.cardstudio.data.model.TavernCardV2
import java.io.File

object HavenApiClient {

    private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, java.util.concurrent.TimeUnit.SECONDS)
        .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
        .build()

    suspend fun checkHealth(serverUrl: String): Boolean = withContext(Dispatchers.IO) {
        try {
            val url = "${serverUrl.trimEnd('/')}/api/health"
            val request = Request.Builder().url(url).get().build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun generatePrompt(
        serverUrl: String,
        token: String,
        promptInstruction: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "${serverUrl.trimEnd('/')}/api/cardstudio/draft"
            val requestBodyJson = JSONObject().apply {
                put("field", "content")
                put("concept", promptInstruction)
            }.toString()

            val reqBuilder = Request.Builder()
                .url(url)
                .post(requestBodyJson.toRequestBody(JSON_MEDIA_TYPE))
            if (token.isNotBlank()) reqBuilder.addHeader("Authorization", "Bearer $token")

            client.newCall(reqBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}"))
                val text = response.body?.string() ?: ""
                val jsonObj = JSONObject(text)
                val cleanText = jsonObj.optString("text", text).replace("<\\s*thought\\s*>(.*?)<\\s*/\\s*thought\\s*>".toRegex(RegexOption.DOT_MATCHES_ALL), "").trim()
                Result.success(cleanText)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun generateAvatarArtwork(
        serverUrl: String,
        token: String,
        description: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val url = "${serverUrl.trimEnd('/')}/api/cardstudio/portrait"
            val argsObj = JSONObject().apply {
                put("description", description)
            }
            val requestBodyJson = JSONObject().apply {
                put("tool", "generate_portrait")
                put("arguments", argsObj)
            }.toString()

            val reqBuilder = Request.Builder()
                .url(url)
                .post(requestBodyJson.toRequestBody(JSON_MEDIA_TYPE))
            if (token.isNotBlank()) reqBuilder.addHeader("Authorization", "Bearer $token")

            client.newCall(reqBuilder.build()).execute().use { response ->
                if (!response.isSuccessful) return@withContext Result.failure(Exception("HTTP ${response.code}"))
                val respStr = response.body?.string() ?: ""
                val jsonResp = JSONObject(respStr)
                val relativeUrl = jsonResp.optString("result", "")
                if (relativeUrl.isNotBlank()) {
                    val fullUrl = if (relativeUrl.startsWith("/")) "${serverUrl.trimEnd('/')}$relativeUrl" else relativeUrl
                    Result.success(fullUrl)
                } else {
                    Result.failure(Exception("No result URL returned"))
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deployCompanion(
        serverUrl: String,
        token: String,
        card: TavernCardV2,
        cardJsonStr: String
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val url = "${serverUrl.trimEnd('/')}/api/companions/card"
            val requestBodyJson = JSONObject().apply {
                put("name", card.name)
                put("description", card.description)
                put("personality", card.personality)
                put("scenario", card.scenario)
                put("firstMessage", card.firstMessage)
                put("systemPrompt", card.systemPrompt)
                put("outfit", card.extensions.outfit)
                put("location", card.extensions.location)
                put("mood", card.extensions.mood)
                put("clothingState", card.extensions.clothingState)
                put("bodyType", card.extensions.bodyType)
                put("card_json", cardJsonStr)
            }.toString()

            val request = Request.Builder()
                .url(url)
                .post(requestBodyJson.toRequestBody(JSON_MEDIA_TYPE))
                .addHeader("Authorization", "Bearer $token")
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) Result.success(true)
                else Result.failure(Exception("HTTP ${response.code}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
