package com.example.englishapp.data

import org.json.JSONObject
import java.util.concurrent.Executors

object AuthRepository {
    class AccountLockedException(message: String) : Exception(message)

    private val executor = Executors.newSingleThreadExecutor()

    fun register(
        explorerName: String,
        pin: String,
        callback: (Result<String>) -> Unit
    ) {
        val body = JSONObject()
            .put("explorerName", explorerName)
            .put("pin", pin)
        executor.execute {
            val result = runCatching {
                val json = ApiClient.post("/api/auth/register", body)
                json.getString("accessToken")
            }
            callback(result)
        }
    }

    fun login(
        explorerName: String,
        pin: String,
        callback: (Result<String>) -> Unit
    ) {
        val body = JSONObject()
            .put("explorerName", explorerName)
            .put("pin", pin)
        executor.execute {
            val result = runCatching {
                val json = ApiClient.post("/api/auth/login", body)
                json.getString("accessToken")
            }.recoverCatching { error ->
                if (error is ApiException && (error.statusCode == 403 || error.errorCode.equals("ACCOUNT_LOCKED", ignoreCase = true))) {
                    throw AccountLockedException(error.message)
                }
                throw error
            }
            callback(result)
        }
    }
}
