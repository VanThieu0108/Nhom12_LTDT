package com.example.englishapp.viewmodel

import android.content.Context
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.ViewModel
import com.example.englishapp.data.ApiClient
import com.example.englishapp.data.AuthRepository

class AuthViewModel : ViewModel() {
    fun register(context: Context, name: String, pin: String, confirmPin: String, callback: (String?) -> Unit) {
        ApiClient.init(context)
        val trimmedName = name.trim()
        if (trimmedName.length < 2) { callback("Explorer name must be at least 2 characters."); return }
        if (pin.length < 4 || !pin.all(Char::isDigit)) { callback("PIN must contain at least 4 numbers."); return }
        if (pin != confirmPin) { callback("Your PINs don't match."); return }

        AuthRepository.register(trimmedName, pin) { result ->
            Handler(Looper.getMainLooper()).post {
                result.fold(
                    onSuccess = { token ->
                        saveSession(context, trimmedName, pin, token)
                        callback(null)
                    },
                    onFailure = { callback(it.message ?: "Không thể tạo tài khoản.") }
                )
            }
        }
    }

    fun login(context: Context, name: String, pin: String, callback: (String?) -> Unit) {
        ApiClient.init(context)
        val trimmedName = name.trim()
        if (trimmedName.isBlank() || pin.isBlank()) { callback("Enter your explorer name and PIN."); return }

        AuthRepository.login(trimmedName, pin) { result ->
            Handler(Looper.getMainLooper()).post {
                result.fold(
                    onSuccess = { token ->
                        saveSession(context, trimmedName, pin, token)
                        callback(null)
                    },
                    onFailure = { error ->
                        if (error is AuthRepository.AccountLockedException) {
                            callback(ACCOUNT_LOCKED_SIGNAL)
                        } else {
                            callback(error.message ?: "Đăng nhập không thành công.")
                        }
                    }
                )
            }
        }
    }

    fun savedExplorerName(context: Context): String? {
        ApiClient.init(context)
        val preferences = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE)
        if (!preferences.getBoolean(KEY_SIGNED_IN, false)) return null
        val token = preferences.getString(KEY_TOKEN, null)
        if (token.isNullOrBlank()) return null
        ApiClient.setToken(token)
        return preferences.getString(KEY_NAME, null)
    }

    fun logout(context: Context) {
        ApiClient.init(context)
        ApiClient.clearToken()
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
            .putBoolean(KEY_SIGNED_IN, false)
            .remove(KEY_TOKEN)
            .apply()
    }

    private fun saveSession(context: Context, name: String, pin: String, token: String) {
        ApiClient.init(context)
        ApiClient.setToken(token)
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
            .putString(KEY_NAME, name)
            .putString(KEY_PIN, pin)
            .putString(KEY_TOKEN, token)
            .putBoolean(KEY_SIGNED_IN, true)
            .apply()
    }

    companion object {
        const val ACCOUNT_LOCKED_SIGNAL = "ACCOUNT_LOCKED"
        private const val PREFERENCES = "kids_english_auth"
        private const val KEY_NAME = "explorer_name"
        private const val KEY_PIN = "explorer_pin"
        private const val KEY_TOKEN = "access_token"
        private const val KEY_SIGNED_IN = "signed_in"
    }
}
