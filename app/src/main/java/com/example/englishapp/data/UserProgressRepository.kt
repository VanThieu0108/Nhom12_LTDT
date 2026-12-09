package com.example.englishapp.data

import com.example.englishapp.model.CloudProgressSnapshot
import com.example.englishapp.model.CompleteProgressResult
import com.example.englishapp.model.User
import com.example.englishapp.model.ZoneProgressSnapshot
import org.json.JSONObject
import java.util.concurrent.Executors

object UserProgressRepository {
    private val executor = Executors.newSingleThreadExecutor()

    fun fetchMe(callback: (Result<User>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/users/me")
                parseUser(json.getJSONObject("user"))
            })
        }
    }

    fun fetchProgress(callback: (Result<CloudProgressSnapshot>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/progress")
                val zonesObj = json.getJSONObject("zones")
                val zones = mutableMapOf<String, ZoneProgressSnapshot>()
                val keys = zonesObj.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    val zoneJson = zonesObj.getJSONObject(key)
                    val completedArr = zoneJson.getJSONArray("completedLevels")
                    val completed = (0 until completedArr.length())
                        .map { completedArr.getInt(it) }
                        .toSet()
                    zones[key] = ZoneProgressSnapshot(
                        unlockedLevel = zoneJson.getInt("unlockedLevel"),
                        completedLevels = completed
                    )
                }
                val user = json.optJSONObject("user")?.let(::parseUser)
                CloudProgressSnapshot(zones = zones, user = user)
            })
        }
    }

    fun completeProgress(
        zone: String,
        level: Int,
        correctCount: Int,
        totalQuestions: Int,
        callback: (Result<CompleteProgressResult>) -> Unit
    ) {
        val body = JSONObject()
            .put("zone", zone)
            .put("level", level)
            .put("correctCount", correctCount)
            .put("totalQuestions", totalQuestions)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/progress/complete", body)
                val rewards = json.optJSONObject("rewards")
                CompleteProgressResult(
                    passed = json.getBoolean("passed"),
                    alreadyCompleted = json.optBoolean("alreadyCompleted", false),
                    zone = json.getString("zone"),
                    level = json.getInt("level"),
                    unlockedLevel = json.getInt("unlockedLevel"),
                    coinsEarned = rewards?.optInt("coins", 0) ?: 0,
                    xpEarned = rewards?.optInt("experience", 0) ?: 0,
                    user = json.optJSONObject("user")?.let(::parseUser)
                )
            })
        }
    }

    internal fun parseUser(json: JSONObject): User = User(
        id = json.optString("id", ""),
        explorerName = json.optString("explorerName", "Explorer"),
        level = json.optInt("level", 1),
        experience = json.optInt("experience", 0),
        coins = json.optInt("coins", 150),
        stamina = json.optInt("stamina", 5),
        maxStamina = json.optInt("maxStamina", 5),
        streakDays = json.optInt("streakDays", 0),
        wordsLearned = json.optInt("wordsLearned", 0),
        perfectScores = json.optInt("perfectScores", 0),
        rank = json.optInt("rank", 1).coerceAtLeast(1),
        trophyPoints = json.optInt("trophyPoints", 0)
    )
}
