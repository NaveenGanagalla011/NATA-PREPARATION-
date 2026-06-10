package com.example.network

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun generateContent(
        prompt: String,
        systemInstruction: String? = null,
        isJsonResponse: Boolean = false,
        model: String = "gemini-3.5-flash"
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY ?: ""
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder!")
            return@withContext "Error: API Key is missing. Configure it in the Secrets panel in AI Studio."
        }

        val url = "$BASE_URL$model:generateContent?key=$apiKey"

        try {
            val requestJson = JSONObject()
            
            // Contents and Parts
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            val partObj = JSONObject()
            partObj.put("text", prompt)
            partsArray.put(partObj)
            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            requestJson.put("contents", contentsArray)

            // System Instruction
            if (!systemInstruction.isNullOrEmpty()) {
                val sysInstructionObj = JSONObject()
                val sysPartsArray = JSONArray()
                val sysPartObj = JSONObject()
                sysPartObj.put("text", systemInstruction)
                sysPartsArray.put(sysPartObj)
                sysInstructionObj.put("parts", sysPartsArray)
                requestJson.put("systemInstruction", sysInstructionObj)
            }

            // Generation Config
            val generationConfig = JSONObject()
            if (isJsonResponse) {
                generationConfig.put("responseMimeType", "application/json")
            }
            generationConfig.put("temperature", 0.7)
            requestJson.put("generationConfig", generationConfig)

            Log.d(TAG, "Sending prompt to model: $model")
            val body = requestJson.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    val errText = "API call failed with code ${response.code}: $bodyString"
                    Log.e(TAG, errText)
                    return@withContext "Error code ${response.code}: Failed to communicate with AI engine."
                }

                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "")
                        }
                    }
                }
                
                return@withContext "Error: Received empty response from AI engine."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during generation", e)
            return@withContext "Error: ${e.localizedMessage ?: "Please check internet connection"}"
        }
    }

    suspend fun generateContentWithImage(
        prompt: String,
        base64Image: String,
        systemInstruction: String? = null,
        isJsonResponse: Boolean = false,
        model: String = "gemini-3.5-flash"
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY ?: ""
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e(TAG, "API Key is missing or default placeholder!")
            return@withContext "Error: API Key is missing. Configure it in the Secrets panel in AI Studio."
        }

        val url = "$BASE_URL$model:generateContent?key=$apiKey"

        try {
            val requestJson = JSONObject()
            
            // Contents and Parts
            val contentsArray = JSONArray()
            val contentObj = JSONObject()
            val partsArray = JSONArray()
            
            // Part 1: Text Prompt
            val partTextObj = JSONObject()
            partTextObj.put("text", prompt)
            partsArray.put(partTextObj)
            
            // Part 2: Base64 Image
            val partImageObj = JSONObject()
            val inlineDataObj = JSONObject()
            inlineDataObj.put("mimeType", "image/png")
            inlineDataObj.put("data", base64Image)
            partImageObj.put("inlineData", inlineDataObj)
            partsArray.put(partImageObj)

            contentObj.put("parts", partsArray)
            contentsArray.put(contentObj)
            requestJson.put("contents", contentsArray)

            // System Instruction
            if (!systemInstruction.isNullOrEmpty()) {
                val sysInstructionObj = JSONObject()
                val sysPartsArray = JSONArray()
                val sysPartObj = JSONObject()
                sysPartObj.put("text", systemInstruction)
                sysPartsArray.put(sysPartObj)
                sysInstructionObj.put("parts", sysPartsArray)
                requestJson.put("systemInstruction", sysInstructionObj)
            }

            // Generation Config
            val generationConfig = JSONObject()
            if (isJsonResponse) {
                generationConfig.put("responseMimeType", "application/json")
            }
            generationConfig.put("temperature", 0.4)
            requestJson.put("generationConfig", generationConfig)

            Log.d(TAG, "Sending multimodal prompt to model: $model")
            val body = requestJson.toString().toRequestBody(jsonMediaType)
            val request = Request.Builder()
                .url(url)
                .post(body)
                .build()

            client.newCall(request).execute().use { response ->
                val bodyString = response.body?.string() ?: ""
                if (!response.isSuccessful) {
                    val errText = "Multimodal API call failed with code ${response.code}: $bodyString"
                    Log.e(TAG, errText)
                    return@withContext "Error code ${response.code}: Drawing evaluation failed."
                }

                val responseJson = JSONObject(bodyString)
                val candidates = responseJson.optJSONArray("candidates")
                if (candidates != null && candidates.length() > 0) {
                    val candidate = candidates.getJSONObject(0)
                    val content = candidate.optJSONObject("content")
                    if (content != null) {
                        val parts = content.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            return@withContext parts.getJSONObject(0).optString("text", "")
                        }
                    }
                }
                
                return@withContext "Error: Received empty response from drawing evaluation engine."
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception during multimodal generation", e)
            return@withContext "Error Evaluating Drawing: ${e.localizedMessage ?: "Unknown network error"}"
        }
    }
}
