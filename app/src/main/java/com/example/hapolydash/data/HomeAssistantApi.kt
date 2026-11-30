package com.example.hapolydash.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.SocketTimeoutException
import java.net.URI
import java.security.SecureRandom
import java.security.cert.X509Certificate
import java.util.concurrent.TimeUnit
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

private const val TAG = "HA_API"
private const val USER_AGENT = "Mozilla/5.0 (Linux; Android 15; HaPolydash) AppleWebKit/537.36"

data class EntityStateResult(
    val entityId: String,
    val state: String,
    val unitOfMeasurement: String? = null,
    val friendlyName: String? = null
)

sealed class ConnectionResult {
    object Success : ConnectionResult()
    data class Timeout(val url: String, val suggestedUrl: String? = null) : ConnectionResult()
    data class Unauthorized(val code: Int) : ConnectionResult()
    data class Error(val message: String, val suggestedUrl: String? = null) : ConnectionResult()
}

class HomeAssistantApi(
    private val prefs: HaPreferences,
    context: Context? = null
) {
    init {
        context?.let { NetworkUtils.bindProcessToLocalNetwork(it) }
    }

    private val client: OkHttpClient by lazy { createOkHttpClient() }

    private fun createOkHttpClient(): OkHttpClient {
        return try {
            val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun checkServerTrusted(chain: Array<out X509Certificate>?, authType: String?) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            })
            val sslContext = SSLContext.getInstance("TLS").apply {
                init(null, trustAllCerts, SecureRandom())
            }

            OkHttpClient.Builder()
                .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
                .hostnameVerifier { _, _ -> true }
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .connectionPool(ConnectionPool(0, 1, TimeUnit.NANOSECONDS))
                .build()
        } catch (e: Exception) {
            Log.e(TAG, "Error building OkHttpClient: ${e.localizedMessage}")
            OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()
        }
    }

    private fun buildUrl(path: String): String {
        val serverUrl = prefs.serverUrl.trim().trimEnd('/')
        if (serverUrl.isBlank()) return ""
        val formattedPath = when {
            path.startsWith("http") -> return path
            path.startsWith("/") -> path
            else -> "/$path"
        }
        return "$serverUrl$formattedPath"
    }

    private fun executeCallOkHttp(
        path: String,
        isPost: Boolean = false,
        jsonBodyStr: String? = null
    ): Pair<Int, String?> {
        val fullUrl = buildUrl(path)
        val token = prefs.token.trim()
        if (fullUrl.isBlank() || token.isBlank()) return Pair(-1, null)

        val maxRetries = 2
        for (attempt in 1..maxRetries) {
            try {
                val requestBuilder = Request.Builder()
                    .url(fullUrl)
                    .header("Authorization", "Bearer $token")
                    .header("Accept", "application/json, text/plain, */*")
                    .header("User-Agent", USER_AGENT)

                if (isPost) {
                    val mediaType = "application/json; charset=utf-8".toMediaType()
                    requestBuilder.post((jsonBodyStr ?: "{}").toRequestBody(mediaType))
                } else {
                    requestBuilder.get()
                }

                client.newCall(requestBuilder.build()).execute().use { response ->
                    val code = response.code
                    val bodyStr = response.body?.string()
                    return Pair(code, bodyStr)
                }
            } catch (_: SocketTimeoutException) {
                Log.w(TAG, "SocketTimeoutException attempt $attempt/$maxRetries for $fullUrl")
                if (attempt >= maxRetries) return Pair(-1, null)
                try { Thread.sleep(300) } catch (_: Exception) {}
            } catch (e: Exception) {
                Log.e(TAG, "Exception for $fullUrl: ${e.localizedMessage}")
                return Pair(-1, null)
            }
        }
        return Pair(-1, null)
    }

    suspend fun fetchAllStatesMap(): Map<String, EntityStateResult> = withContext(Dispatchers.IO) {
        try {
            val (code, bodyStr) = executeCallOkHttp("/api/states")
            if (code !in 200..299 || bodyStr == null) return@withContext emptyMap()

            val resultMap = mutableMapOf<String, EntityStateResult>()
            val jsonArray = JSONArray(bodyStr)
            for (i in 0 until jsonArray.length()) {
                val json = jsonArray.optJSONObject(i) ?: continue
                val entityId = json.optString("entity_id", "")
                if (entityId.isBlank()) continue

                val state = json.optString("state", "N/A")
                val attributes = json.optJSONObject("attributes")
                val unit = attributes?.optString("unit_of_measurement")?.takeIf { it.isNotBlank() }
                val friendlyName = attributes?.optString("friendly_name")?.takeIf { it.isNotBlank() }

                resultMap[entityId] = EntityStateResult(
                    entityId = entityId,
                    state = state,
                    unitOfMeasurement = unit,
                    friendlyName = friendlyName
                )
            }
            resultMap
        } catch (e: Exception) {
            Log.e(TAG, "Exception in fetchAllStatesMap: ${e.localizedMessage}")
            emptyMap()
        }
    }

    suspend fun callEntityService(rawEntityId: String, actionService: String = "toggle"): Boolean = withContext(Dispatchers.IO) {
        val trimmed = rawEntityId.trim()
        if (trimmed.isBlank()) return@withContext false
        val entityId = if (!trimmed.contains(".")) "switch.$trimmed" else trimmed

        try {
            val parts = entityId.split(".", limit = 2)
            if (parts.size < 2) return@withContext false
            val domain = parts[0]
            val entityName = parts[1]

            val jsonStr = JSONObject().put("entity_id", entityId).toString()

            val actualService = if (actionService == "toggle") {
                when (domain) {
                    "script" -> "turn_on"
                    "automation" -> "trigger"
                    "scene" -> "turn_on"
                    "button", "input_button" -> "press"
                    else -> "toggle"
                }
            } else actionService

            val serviceEndpoints = listOf(
                "/api/services/$domain/$actualService",
                "/api/services/homeassistant/turn_on"
            ) + if (domain == "script") listOf("/api/services/script/$entityName") else emptyList()

            for (endpoint in serviceEndpoints) {
                val (code, _) = executeCallOkHttp(endpoint, isPost = true, jsonBodyStr = jsonStr)
                if (code in 200..299) return@withContext true
            }

            false
        } catch (e: Exception) {
            Log.e(TAG, "Exception in callEntityService($entityId): ${e.localizedMessage}")
            false
        }
    }

    suspend fun fetchCameraSnapshot(rawCameraEntityId: String): Bitmap? = withContext(Dispatchers.IO) {
        val cameraEntityId = rawCameraEntityId.trim().let {
            if (it.isNotBlank() && !it.contains(".")) "camera.$it" else it
        }
        if (cameraEntityId.isBlank()) return@withContext null

        downloadImageFromPath("/api/camera_proxy/$cameraEntityId")?.let { return@withContext it }

        try {
            val (code, bodyStr) = executeCallOkHttp("/api/states/$cameraEntityId")
            if (code in 200..299 && bodyStr != null) {
                val entityPicture = JSONObject(bodyStr)
                    .optJSONObject("attributes")
                    ?.optString("entity_picture")
                if (!entityPicture.isNullOrBlank()) {
                    return@withContext downloadImageFromPath(entityPicture)
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Exception in fetchCameraSnapshot($cameraEntityId): ${e.localizedMessage}")
        }
        null
    }

    private fun downloadImageFromPath(path: String): Bitmap? {
        val fullUrl = buildUrl(path)
        val token = prefs.token.trim()
        if (fullUrl.isBlank() || token.isBlank()) return null

        val maxRetries = 2
        for (attempt in 1..maxRetries) {
            try {
                val request = Request.Builder()
                    .url(fullUrl)
                    .header("Authorization", "Bearer $token")
                    .header("User-Agent", USER_AGENT)
                    .get()
                    .build()

                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) return null
                    val bytes = response.body?.bytes() ?: return null
                    if (bytes.isEmpty()) return null

                    val rawBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null

                    val maxWidth = 400
                    val maxHeight = 250
                    return if (rawBitmap.width > maxWidth || rawBitmap.height > maxHeight) {
                        val scale = minOf(maxWidth.toFloat() / rawBitmap.width, maxHeight.toFloat() / rawBitmap.height)
                        val scaledW = (rawBitmap.width * scale).toInt().coerceAtLeast(1)
                        val scaledH = (rawBitmap.height * scale).toInt().coerceAtLeast(1)
                        Bitmap.createScaledBitmap(rawBitmap, scaledW, scaledH, true)
                    } else {
                        rawBitmap
                    }
                }
            } catch (e: Exception) {
                if (attempt >= maxRetries) return null
                try { Thread.sleep(300) } catch (_: Exception) {}
            }
        }
        return null
    }

    private fun probeUrl(urlStr: String): Boolean {
        return try {
            val token = prefs.token.trim()
            if (token.isBlank()) return false
            val request = Request.Builder()
                .url(urlStr)
                .header("Authorization", "Bearer $token")
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful || response.code == 401
            }
        } catch (_: Exception) {
            false
        }
    }

    suspend fun testConnectionDetails(): ConnectionResult = withContext(Dispatchers.IO) {
        val mainResult = try {
            val (code, _) = executeCallOkHttp("/api/")
            when (code) {
                in 200..299 -> ConnectionResult.Success
                401 -> ConnectionResult.Unauthorized(code)
                else -> ConnectionResult.Error("HTTP $code")
            }
        } catch (_: Exception) {
            ConnectionResult.Timeout(prefs.serverUrl)
        }

        if (mainResult is ConnectionResult.Timeout || mainResult is ConnectionResult.Error) {
            val host = try { URI(prefs.serverUrl).host } catch (_: Exception) { null }
            if (!host.isNullOrBlank()) {
                val candidatePorts = listOf(8123, 18888, 80, 443, 8443, 30103)
                val currentPort = try { URI(prefs.serverUrl).port.let { if (it != -1) it else 80 } } catch (_: Exception) { 80 }
                for (port in candidatePorts) {
                    if (port == currentPort) continue
                    val scheme = if (port == 443 || port == 8443) "https" else "http"
                    val testUrl = "$scheme://$host:$port/api/"
                    if (probeUrl(testUrl)) {
                        return@withContext ConnectionResult.Timeout(prefs.serverUrl, suggestedUrl = "$scheme://$host:$port")
                    }
                }
            }
        }
        mainResult
    }
}
