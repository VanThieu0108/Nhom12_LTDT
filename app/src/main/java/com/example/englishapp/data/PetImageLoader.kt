package com.example.englishapp.data

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Handler
import android.os.Looper
import android.util.Base64
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.example.englishapp.BuildConfig
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.concurrent.Executors

object PetImageLoader {
    private val executor = Executors.newFixedThreadPool(4)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val baseUrl = BuildConfig.VOCABULARY_API_BASE_URL.trimEnd('/')

    @Volatile
    private var generation = 0L

    fun invalidate() {
        generation += 1L
    }

    fun bind(
        imageSource: String?,
        imageView: ImageView,
        fallbackView: TextView
    ) {
        val trimmed = imageSource?.trim()?.takeIf { it.isNotBlank() && it != "null" }
        if (trimmed == null) {
            imageView.tag = null
            imageView.setImageDrawable(null)
            imageView.visibility = View.GONE
            fallbackView.visibility = View.VISIBLE
            return
        }

        val bindKey = "${generation}:${hashKey(trimmed)}"
        imageView.tag = bindKey
        imageView.setImageDrawable(null)
        imageView.visibility = View.GONE
        fallbackView.visibility = View.VISIBLE

        executor.execute {
            val bitmap = runCatching { decodeBitmap(trimmed) }.getOrNull()
            mainHandler.post {
                if (imageView.tag != bindKey) return@post
                if (bitmap != null) {
                    imageView.setImageBitmap(bitmap)
                    imageView.visibility = View.VISIBLE
                    fallbackView.visibility = View.GONE
                } else {
                    imageView.visibility = View.GONE
                    fallbackView.visibility = View.VISIBLE
                }
            }
        }
    }

    private fun decodeBitmap(source: String): Bitmap? {
        if (source.startsWith("data:image", ignoreCase = true)) {
            val base64Part = source.substringAfter("base64,", "").trim()
            if (base64Part.isBlank()) return null
            val bytes = Base64.decode(base64Part, Base64.DEFAULT)
            return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        }
        val resolvedUrl = if (source.startsWith("/")) "$baseUrl$source" else source
        val connection = (URL(resolvedUrl).openConnection() as HttpURLConnection).apply {
            useCaches = false
            connectTimeout = 10_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            setRequestProperty("Cache-Control", "no-cache")
        }
        return try {
            if (connection.responseCode !in 200..299) return null
            connection.inputStream.use { stream -> BitmapFactory.decodeStream(stream) }
        } finally {
            connection.disconnect()
        }
    }

    private fun hashKey(value: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(value.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
