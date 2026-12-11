package com.example.englishapp.data

import com.example.englishapp.model.LeaderboardCategory
import com.example.englishapp.model.LeaderboardPlayer
import com.example.englishapp.model.LeaderboardSnapshot
import org.json.JSONObject
import java.util.concurrent.Executors

object LeaderboardRepository {
    private val executor = Executors.newSingleThreadExecutor()

    fun fetchLeaderboard(
        category: LeaderboardCategory = LeaderboardCategory.STREAK,
        limit: Int = 10,
        callback: (Result<LeaderboardSnapshot>) -> Unit
    ) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/leaderboard?category=${category.key}&limit=$limit")
                val arr = json.optJSONArray("topUsers")
                    ?: json.optJSONArray("data")
                    ?: json.optJSONArray("leaderboard")
                    ?: json.optJSONArray("players")

                val topUsers = if (arr != null) {
                    (0 until arr.length()).map { i ->
                        parsePlayer(arr.getJSONObject(i), i + 1, category)
                    }.take(limit)
                } else {
                    emptyList()
                }

                val currentObj = json.optJSONObject("currentUserRank")
                val currentUserRank = if (currentObj != null) {
                    parsePlayer(currentObj, currentObj.optInt("rank", 0), category)
                } else if (!json.isNull("rank") && json.optInt("rank", 0) > 0) {
                    LeaderboardPlayer(
                        id = "",
                        explorerName = "Bạn",
                        value = json.optInt("trophyPoints", 0),
                        rank = json.optInt("rank", 0)
                    )
                } else {
                    null
                }

                LeaderboardSnapshot(
                    category = category,
                    topUsers = topUsers,
                    currentUserRank = currentUserRank
                )
            })
        }
    }

    private fun parsePlayer(
        row: JSONObject,
        fallbackRank: Int,
        category: LeaderboardCategory
    ): LeaderboardPlayer {
        val userId = row.optString("userId", row.optString("id", ""))
        val rawName = listOf(
            row.optString("username", ""),
            row.optString("displayName", ""),
            row.optString("explorerName", "")
        ).firstOrNull { it.isNotBlank() && it != "null" }
        val displayName = rawName ?: if (userId.isNotBlank()) "Người chơi #$userId" else "Người chơi"

        val avatarUrl = if (row.isNull("avatarUrl")) {
            null
        } else {
            row.optString("avatarUrl", "").takeIf { it.isNotBlank() && it != "null" }
        }

        val value = if (row.has("value") && !row.isNull("value")) {
            row.optInt("value", 0)
        } else {
            when (category) {
                LeaderboardCategory.STREAK -> row.optInt("streakDays", row.optInt("streak", 0))
                LeaderboardCategory.XP -> row.optInt("experience", row.optInt("xp", 0))
                LeaderboardCategory.WORDS -> row.optInt("wordsLearned", row.optInt("words", 0))
            }
        }

        return LeaderboardPlayer(
            id = userId,
            explorerName = displayName,
            avatarUrl = avatarUrl,
            value = value,
            rank = row.optInt("rank", fallbackRank),
            level = row.optInt("level", 1),
            experience = row.optInt("experience", 0),
            trophyPoints = row.optInt("trophyPoints", 0),
            wordsLearned = row.optInt("wordsLearned", 0),
            streakDays = row.optInt("streakDays", 0)
        )
    }
}
