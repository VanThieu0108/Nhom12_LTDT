package com.example.englishapp.data

import com.example.englishapp.model.CoopAssistWord
import com.example.englishapp.model.CoopAttackResult
import com.example.englishapp.model.CoopClaimResult
import com.example.englishapp.model.CoopRoom
import org.json.JSONObject
import java.util.concurrent.Executors

object CoopRepository {
    private val executor = Executors.newSingleThreadExecutor()

    fun createRoom(callback: (Result<CoopRoom>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/coop/rooms", JSONObject())
                parseRoom(json.getJSONObject("room"))
            })
        }
    }

    fun joinRoom(roomCode: String, callback: (Result<CoopRoom>) -> Unit) {
        val body = JSONObject().put("roomCode", roomCode.trim())
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/coop/rooms/join", body)
                parseRoom(json.getJSONObject("room"))
            })
        }
    }

    fun getRoom(roomCode: String, callback: (Result<CoopRoom>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.get("/api/v1/coop/rooms/${roomCode.trim()}")
                parseRoom(json.getJSONObject("room"))
            })
        }
    }

    fun attackBoss(
        roomCode: String,
        isAssistAnswer: Boolean,
        callback: (Result<CoopAttackResult>) -> Unit
    ) {
        val body = JSONObject().put("isAssistAnswer", isAssistAnswer)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/coop/rooms/${roomCode.trim()}/attack", body)
                CoopAttackResult(
                    room = parseRoom(json.getJSONObject("room")),
                    damage = json.optInt("damage", 0),
                    scoreAdded = json.optInt("scoreAdded", 0)
                )
            })
        }
    }

    fun requestAssist(
        roomCode: String,
        wordEn: String,
        callback: (Result<CoopRoom>) -> Unit
    ) {
        val body = JSONObject().put("wordEn", wordEn)
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/coop/rooms/${roomCode.trim()}/assist", body)
                parseRoom(json.getJSONObject("room"))
            })
        }
    }

    fun claimReward(roomCode: String, callback: (Result<CoopClaimResult>) -> Unit) {
        executor.execute {
            callback(runCatching {
                val json = ApiClient.post("/api/v1/coop/rooms/${roomCode.trim()}/claim", JSONObject())
                CoopClaimResult(
                    coinsEarned = json.optInt("coinsEarned", 150),
                    xpEarned = json.optInt("xpEarned", 100),
                    room = parseRoom(json.getJSONObject("room")),
                    user = json.optJSONObject("user")?.let(UserProgressRepository::parseUser)
                )
            })
        }
    }

    private fun parseRoom(json: JSONObject): CoopRoom {
        val assistObj = json.optJSONObject("assistWord")
        val assistWord = if (assistObj != null) {
            val distArr = assistObj.optJSONArray("distractors")
            val distractors = buildList {
                if (distArr != null) {
                    for (i in 0 until distArr.length()) {
                        add(distArr.getString(i))
                    }
                }
            }
            CoopAssistWord(
                id = assistObj.optString("id", ""),
                wordEn = assistObj.getString("wordEn"),
                meaningVi = assistObj.getString("meaningVi"),
                phonetic = assistObj.optString("phonetic").takeIf { it.isNotBlank() && it != "null" },
                distractors = distractors
            )
        } else {
            null
        }

        return CoopRoom(
            id = json.getInt("id"),
            roomCode = json.getString("roomCode"),
            hostUserId = json.getString("hostUserId"),
            hostName = json.optString("hostName", "Host"),
            guestUserId = json.optString("guestUserId").takeIf { it.isNotBlank() && it != "null" },
            guestName = json.optString("guestName").takeIf { it.isNotBlank() && it != "null" },
            bossMaxHp = json.optInt("bossMaxHp", 300),
            bossCurrentHp = json.optInt("bossCurrentHp", 300),
            sharedScore = json.optInt("sharedScore", 0),
            comboCount = json.optInt("comboCount", 0),
            assistWordId = json.optString("assistWordId").takeIf { it.isNotBlank() && it != "null" },
            assistFromUserId = json.optString("assistFromUserId").takeIf { it.isNotBlank() && it != "null" },
            assistFromName = json.optString("assistFromName").takeIf { it.isNotBlank() && it != "null" },
            assistWord = assistWord,
            status = json.optString("status", "waiting"),
            rewardClaimedHost = json.optBoolean("rewardClaimedHost", false),
            rewardClaimedGuest = json.optBoolean("rewardClaimedGuest", false)
        )
    }
}
