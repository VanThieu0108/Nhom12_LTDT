package com.example.englishapp.data

import android.content.Context
import android.content.SharedPreferences
import com.example.englishapp.BuildConfig
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class ApiException(
    val statusCode: Int,
    val errorCode: String?,
    override val message: String
) : IOException(message)

object ApiClient {
    private const val PREFERENCES = "kids_english_auth"
    private const val KEY_TOKEN = "access_token"
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 30_000

    private val baseUrl = BuildConfig.VOCABULARY_API_BASE_URL.trimEnd('/')

    @Volatile
    private var prefs: SharedPreferences? = null

    @Volatile
    private var accessToken: String? = null

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        }
        if (accessToken == null) {
            accessToken = prefs?.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }
        }
    }

    fun setToken(token: String?) {
        val cleaned = token?.takeIf { it.isNotBlank() }
        accessToken = cleaned
        prefs?.edit()?.apply {
            if (cleaned == null) remove(KEY_TOKEN) else putString(KEY_TOKEN, cleaned)
            apply()
        }
    }

    fun clearToken() {
        setToken(null)
    }

    fun getToken(): String? {
        val current = accessToken
        if (!current.isNullOrBlank()) return current
        val stored = prefs?.getString(KEY_TOKEN, null)?.takeIf { it.isNotBlank() }
        accessToken = stored
        return stored
    }

    fun hasToken(): Boolean = !getToken().isNullOrBlank()

    fun get(path: String): JSONObject = request("GET", path, null)

    fun post(path: String, body: JSONObject = JSONObject()): JSONObject = request("POST", path, body)

    private fun request(method: String, path: String, body: JSONObject?): JSONObject {
        val normalizedPath = if (path.startsWith("/")) path else "/$path"
        val connection = URL("$baseUrl$normalizedPath").openConnection() as HttpURLConnection
        connection.requestMethod = method
        connection.useCaches = false
        connection.connectTimeout = CONNECT_TIMEOUT_MS
        connection.readTimeout = READ_TIMEOUT_MS
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("Cache-Control", "no-cache")

        val token = getToken()
        if (!token.isNullOrBlank()) {
            connection.setRequestProperty("Authorization", "Bearer $token")
        }

        if (body != null) {
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/json")
            val bytes = body.toString().toByteArray(Charsets.UTF_8)
            connection.outputStream.use { it.write(bytes) }
        }

        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val responseBody = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()

            if (status !in 200..299) {
                val errorJson = runCatching { JSONObject(responseBody).optJSONObject("error") }.getOrNull()
                val errorCode = errorJson?.optString("code")?.takeIf { it.isNotBlank() }
                val message = errorJson?.optString("message")?.takeIf { it.isNotBlank() }
                    ?: "Không thể kết nối tới máy chủ (HTTP $status)."
                throw ApiException(status, errorCode, message)
            }

            if (responseBody.isBlank()) JSONObject() else JSONObject(responseBody)
        } finally {
            connection.disconnect()
        }
    }
}
