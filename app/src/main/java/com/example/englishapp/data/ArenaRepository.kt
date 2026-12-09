package com.example.englishapp.data

import com.example.englishapp.model.BattleQuestion
import com.example.englishapp.model.LeaderboardPlayer
import com.example.englishapp.model.LeaderboardSnapshot
import com.example.englishapp.model.QuickMatchResult
import org.json.JSONObject
import java.util.concurrent.Executors

object ArenaRepository {
    private val executor = Executors.newSingleThreadExecutor()

    fun fetchLeaderboard(limit: Int = 20, callback: (Result<LeaderboardSnapshot>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/leaderboard?limit=$limit")
                val arr = json.getJSONArray("players")
                val players = (0 until arr.length()).map { i ->
                    val row = arr.getJSONObject(i)
                    LeaderboardPlayer(
                        id = row.getString("id"),
                        explorerName = row.getString("explorerName"),
                        level = row.optInt("level", 1),
                        experience = row.optInt("experience", 0),
                        trophyPoints = row.optInt("trophyPoints", 0),
                        wordsLearned = row.optInt("wordsLearned", 0),
                        streakDays = row.optInt("streakDays", 0),
                        rank = row.optInt("rank", i + 1)
                    )
                }
                val myRank = if (json.isNull("rank")) null else json.optInt("rank")
                val myTrophies = if (json.isNull("trophyPoints")) null else json.optInt("trophyPoints")
                LeaderboardSnapshot(players = players, myRank = myRank, myTrophyPoints = myTrophies)
            })
        }
    }

    fun quickMatch(
        correctCount: Int? = null,
        totalQuestions: Int? = null,
        callback: (Result<QuickMatchResult>) -> Unit
    ) {
        val body = JSONObject().apply {
            if (correctCount != null) put("correctCount", correctCount)
            if (totalQuestions != null) put("totalQuestions", totalQuestions)
        }
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/battles/quick-match", body)
                val player = json.getJSONObject("player")
                val opponent = json.getJSONObject("opponent")
                val rewards = json.getJSONObject("rewards")
                val questionsArr = json.optJSONArray("questions")
                val questions = buildList {
                    if (questionsArr != null) {
                        for (i in 0 until questionsArr.length()) {
                            val q = questionsArr.getJSONObject(i)
                            add(
                                BattleQuestion(
                                    id = q.optString("id", ""),
                                    wordEn = q.getString("word_en"),
                                    meaningVi = q.getString("meaning_vi"),
                                    phonetic = q.optString("phonetic").takeIf { it.isNotBlank() && it != "null" },
                                    level = q.optInt("level", 1),
                                    category = q.optString("category", "General")
                                )
                            )
                        }
                    }
                }
                QuickMatchResult(
                    matchId = json.getString("matchId"),
                    result = json.getString("result"),
                    playerName = player.getString("explorerName"),
                    playerScore = player.getInt("score"),
                    opponentName = opponent.getString("explorerName"),
                    opponentScore = opponent.getInt("score"),
                    opponentIsBot = opponent.optBoolean("isBot", false),
                    coinsReward = rewards.optInt("coins", 0),
                    trophyReward = rewards.optInt("trophyPoints", 0),
                    experienceReward = rewards.optInt("experience", 0),
                    questions = questions,
                    user = json.optJSONObject("user")?.let(UserProgressRepository::parseUser)
                )
            })
        }
    }
}
