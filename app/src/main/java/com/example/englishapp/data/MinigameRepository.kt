package com.example.englishapp.data

import com.example.englishapp.model.MinigameRecord
import com.example.englishapp.model.MinigameScoreResult
import org.json.JSONObject
import java.util.concurrent.Executors

object MinigameRepository {
    private val executor = Executors.newSingleThreadExecutor()

    fun submitScore(
        gameType: String,
        score: Int,
        distance: Int = 0,
        metadata: JSONObject = JSONObject(),
        callback: (Result<MinigameScoreResult>) -> Unit
    ) {
        val body = JSONObject()
            .put("gameType", gameType)
            .put("score", score.coerceAtLeast(0))
            .put("distance", distance.coerceAtLeast(0))
            .put("metadata", metadata)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/minigames/score", body)
                val saved = json.getJSONObject("saved")
                MinigameScoreResult(
                    gameType = saved.getString("gameType"),
                    score = saved.getInt("score"),
                    distance = saved.optInt("distance", 0),
                    isNewHighScore = json.optBoolean("isNewHighScore", false)
                )
            })
        }
    }

    fun fetchRecords(callback: (Result<Map<String, MinigameRecord>>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/minigames/records")
                val arr = json.getJSONArray("records")
                val map = mutableMapOf<String, MinigameRecord>()
                for (i in 0 until arr.length()) {
                    val row = arr.getJSONObject(i)
                    val type = row.getString("gameType")
                    map[type] = MinigameRecord(
                        gameType = type,
                        bestScore = row.optInt("bestScore", 0),
                        bestDistance = row.optInt("bestDistance", 0),
                        plays = row.optInt("plays", 0)
                    )
                }
                map
            })
        }
    }
}
