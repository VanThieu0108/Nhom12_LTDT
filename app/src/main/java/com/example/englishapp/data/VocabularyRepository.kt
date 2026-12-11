package com.example.englishapp.data

import com.example.englishapp.model.VocabularyWord
import org.json.JSONObject
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.Executors

object VocabularyRepository {
    private const val LISTENING_DIFFICULTY_STRIDE = 20
    private const val SPEAKING_DIFFICULTY_STRIDE = 20
    private const val READING_DIFFICULTY_STRIDE = 20
    private const val WRITING_DIFFICULTY_STRIDE = 20
    private val executor = Executors.newSingleThreadExecutor()

    fun loadLevel(level: Int, callback: (Result<Pair<List<Int>, List<VocabularyWord>>>) -> Unit) {
        executor.execute {
            val result = runCatching {
                val levels = fetchLevels()
                if (level !in levels) {
                    throw IOException("Backend không có từ vựng cho cấp độ $level.")
                }
                levels to fetchWords(level)
            }
            callback(result)
        }
    }

    fun loadMatchStage(
        offset: Int,
        callback: (Result<List<VocabularyWord>>) -> Unit
    ) {
        executor.execute {
            callback(runCatching { fetchMatchWords(offset) })
        }
    }

    fun loadListeningLesson(level: Int, callback: (Result<List<VocabularyWord>>) -> Unit) {
        executor.execute {
            callback(runCatching { fetchListeningWords(level) })
        }
    }

    fun loadSpeakingLesson(level: Int, callback: (Result<List<VocabularyWord>>) -> Unit) {
        executor.execute {
            callback(runCatching { fetchSpeakingWords(level) })
        }
    }

    fun loadReadingLesson(level: Int, callback: (Result<List<VocabularyWord>>) -> Unit) {
        executor.execute {
            callback(runCatching { fetchReadingWords(level) })
        }
    }

    fun loadWritingLesson(level: Int, callback: (Result<List<VocabularyWord>>) -> Unit) {
        executor.execute {
            callback(runCatching { fetchWritingWords(level) })
        }
    }

    private fun fetchLevels(): List<Int> {
        val response = request("/api/v1/vocabulary/levels")
        val rows = response.getJSONArray("data")
        return (0 until rows.length())
            .map { rows.getJSONObject(it).getInt("level") }
            .distinct()
            .sorted()
            .also {
                if (it.isEmpty()) throw IOException("Backend chưa có cấp độ từ vựng nào.")
            }
    }

    private fun fetchWords(level: Int): List<VocabularyWord> {
        val encodedLevel = URLEncoder.encode(level.toString(), Charsets.UTF_8.name())
        val response = request("/api/v1/vocabulary?level=$encodedLevel&limit=50")
        val rows = response.getJSONArray("data")
        val words = (0 until rows.length())
            .map { index ->
                val row = rows.getJSONObject(index)
                VocabularyWord(
                    wordEn = row.getString("word_en").trim(),
                    meaningVi = row.getString("meaning_vi").trim(),
                    level = row.getInt("level"),
                    category = row.getString("category"),
                    phonetic = row.optionalString("phonetic"),
                    audioUrl = row.optionalString("audio_url"),
                    imageUrl = row.optionalString("image_url")
                )
            }
            .filter { it.wordEn.matches(Regex("[A-Za-z]{2,12}")) && it.meaningVi.isNotBlank() }
            .distinctBy { it.wordEn.lowercase() }
        if (words.size < 4) {
            throw IOException("Cấp độ $level cần ít nhất 4 từ ngắn để tạo lựa chọn trong trò chơi.")
        }
        return words
    }

    private fun fetchSpeakingWords(level: Int): List<VocabularyWord> {
        if (level !in 1..50) throw IOException("Speaking level must be between 1 and 50.")
        val offset = (level - 1) * SPEAKING_DIFFICULTY_STRIDE
        val response = request(
            "/api/v1/vocabulary?limit=10&order=speaking&offset=$offset"
        )
        val rows = response.getJSONArray("data")
        val words = (0 until rows.length())
            .map { index ->
                val row = rows.getJSONObject(index)
                VocabularyWord(
                    wordEn = row.getString("word_en").trim(),
                    meaningVi = row.getString("meaning_vi").trim(),
                    level = row.getInt("level"),
                    category = row.getString("category"),
                    phonetic = row.optionalString("phonetic"),
                    audioUrl = row.optionalString("audio_url"),
                    imageUrl = row.optionalString("image_url")
                )
            }
            .filter { it.wordEn.isNotBlank() && it.meaningVi.isNotBlank() }
            .distinctBy { it.wordEn.lowercase() }
        if (words.size != 10) {
            throw IOException("Speaking level $level needs 10 unique words or phrases; received ${words.size}.")
        }
        return words
    }

    private fun fetchReadingWords(level: Int): List<VocabularyWord> {
        if (level !in 1..50) throw IOException("Reading level must be between 1 and 50.")
        val offset = (level - 1) * READING_DIFFICULTY_STRIDE
        val response = request(
            "/api/v1/vocabulary?limit=50&order=reading&offset=$offset"
        )
        val rows = response.getJSONArray("data")
        val words = (0 until rows.length())
            .map { index ->
                val row = rows.getJSONObject(index)
                VocabularyWord(
                    wordEn = row.getString("word_en").trim(),
                    meaningVi = row.getString("meaning_vi").trim(),
                    level = row.getInt("level"),
                    category = row.getString("category"),
                    phonetic = row.optionalString("phonetic"),
                    audioUrl = row.optionalString("audio_url"),
                    imageUrl = row.optionalString("image_url")
                )
            }
            .filter { it.wordEn.isNotBlank() && it.meaningVi.isNotBlank() }
            .distinctBy { it.wordEn.lowercase() }
        if (words.size < 10) {
            throw IOException("Reading level $level needs at least 10 unique words or phrases; received ${words.size}.")
        }
        return words
    }

    private fun fetchWritingWords(level: Int): List<VocabularyWord> {
        if (level !in 1..50) throw IOException("Writing level must be between 1 and 50.")
        val offset = (level - 1) * WRITING_DIFFICULTY_STRIDE
        val response = request(
            "/api/v1/vocabulary?limit=10&order=writing&offset=$offset"
        )
        val rows = response.getJSONArray("data")
        val words = (0 until rows.length())
            .map { index ->
                val row = rows.getJSONObject(index)
                VocabularyWord(
                    wordEn = row.getString("word_en").trim(),
                    meaningVi = row.getString("meaning_vi").trim(),
                    level = row.getInt("level"),
                    category = row.getString("category"),
                    phonetic = row.optionalString("phonetic"),
                    audioUrl = row.optionalString("audio_url"),
                    imageUrl = row.optionalString("image_url")
                )
            }
            .filter { it.wordEn.isNotBlank() && it.meaningVi.isNotBlank() }
            .distinctBy { it.wordEn.lowercase() }
        if (words.size != 10) {
            throw IOException("Writing level $level needs 10 unique words or phrases; received ${words.size}.")
        }
        return words
    }

    private fun fetchMatchWords(offset: Int): List<VocabularyWord> {
        val response = request(
            "/api/v1/vocabulary?limit=8&order=difficulty&offset=$offset"
        )
        val rows = response.getJSONArray("data")
        val words = (0 until rows.length())
            .map { index ->
                val row = rows.getJSONObject(index)
                VocabularyWord(
                    wordEn = row.getString("word_en").trim(),
                    meaningVi = row.getString("meaning_vi").trim(),
                    level = row.getInt("level"),
                    category = row.getString("category"),
                    phonetic = row.optionalString("phonetic"),
                    audioUrl = row.optionalString("audio_url"),
                    imageUrl = row.optionalString("image_url")
                )
            }
            .distinctBy { it.wordEn.lowercase() }
        if (words.size != 8) {
            throw IOException("Backend cần đúng 8 từ cho màn Match này; hiện có ${words.size}.")
        }
        return words
    }

    private fun fetchListeningWords(level: Int): List<VocabularyWord> {
        if (level !in 1..50) throw IOException("Listening level phải nằm trong khoảng 1–50.")
        val offset = (level - 1) * LISTENING_DIFFICULTY_STRIDE
        val response = request(
            "/api/v1/vocabulary?limit=50&order=listening&offset=$offset"
        )
        val rows = response.getJSONArray("data")
        val words = (0 until rows.length())
            .map { index ->
                val row = rows.getJSONObject(index)
                VocabularyWord(
                    wordEn = row.getString("word_en").trim(),
                    meaningVi = row.getString("meaning_vi").trim(),
                    level = row.getInt("level"),
                    category = row.getString("category"),
                    phonetic = row.optionalString("phonetic"),
                    audioUrl = row.optionalString("audio_url"),
                    imageUrl = row.optionalString("image_url")
                )
            }
            .filter { it.wordEn.isNotBlank() && it.meaningVi.isNotBlank() }
            .distinctBy { it.wordEn.lowercase() }
        if (words.size < 10) {
            throw IOException("Level $level cần ít nhất 10 từ/cụm từ nghe; backend hiện trả ${words.size}.")
        }
        return words
    }

    private fun request(path: String): JSONObject = ApiClient.get(path)

    private fun JSONObject.optionalString(key: String): String? =
        optString(key).takeUnless { it.isBlank() || it == "null" }
}
