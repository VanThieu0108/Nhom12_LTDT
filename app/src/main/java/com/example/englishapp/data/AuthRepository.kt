package com.example.englishapp.data

import com.example.englishapp.BuildConfig
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors

object AuthRepository {
    private val executor = Executors.newSingleThreadExecutor()
    private val baseUrl = BuildConfig.VOCABULARY_API_BASE_URL.trimEnd('/')

    fun register(
        explorerName: String,
        pin: String,
        callback: (Result<String>) -> Unit
    ) {
        val body = JSONObject()
            .put("explorerName", explorerName)
            .put("pin", pin)
        executor.execute { callback(post("/api/auth/register", body)) }
    }

    fun login(
        explorerName: String,
        pin: String,
        callback: (Result<String>) -> Unit
    ) {
        val body = JSONObject()
            .put("explorerName", explorerName)
            .put("pin", pin)
        executor.execute { callback(post("/api/auth/login", body)) }
    }

    private fun post(path: String, body: JSONObject): Result<String> = runCatching {
        val connection = URL("$baseUrl$path").openConnection() as HttpURLConnection
        connection.requestMethod = "POST"
        connection.connectTimeout = 8_000
        connection.readTimeout = 8_000
        connection.doOutput = true
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("Content-Type", "application/json")
        val bytes = body.toString().toByteArray(Charsets.UTF_8)
        connection.outputStream.use { it.write(bytes) }

        val status = connection.responseCode
        val stream = if (status in 200..299) connection.inputStream else connection.errorStream
        val responseBody = stream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
        try {
            if (status !in 200..299) {
                val message = runCatching {
                    JSONObject(responseBody).getJSONObject("error").getString("message")
                }.getOrNull()
                throw IOException(message ?: "Tài khoản không thể kết nối tới máy chủ (HTTP $status).")
            }
            JSONObject(responseBody).getString("accessToken")
        } finally {
            connection.disconnect()
        }
    }
}
