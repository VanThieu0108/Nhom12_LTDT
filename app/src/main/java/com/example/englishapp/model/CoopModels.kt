package com.example.englishapp.model

data class CoopAssistWord(
    val id: String,
    val wordEn: String,
    val meaningVi: String,
    val phonetic: String?,
    val distractors: List<String>
)

data class CoopRoom(
    val id: Int,
    val roomCode: String,
    val hostUserId: String,
    val hostName: String,
    val guestUserId: String?,
    val guestName: String?,
    val bossMaxHp: Int,
    val bossCurrentHp: Int,
    val sharedScore: Int,
    val comboCount: Int,
    val assistWordId: String?,
    val assistFromUserId: String?,
    val assistFromName: String?,
    val assistWord: CoopAssistWord?,
    val status: String,
    val rewardClaimedHost: Boolean,
    val rewardClaimedGuest: Boolean
)

data class CoopAttackResult(
    val room: CoopRoom,
    val damage: Int,
    val scoreAdded: Int
)

data class CoopClaimResult(
    val coinsEarned: Int,
    val xpEarned: Int,
    val room: CoopRoom,
    val user: User?
)
