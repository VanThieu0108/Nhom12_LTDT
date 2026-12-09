package com.example.englishapp.model

data class ZoneProgressSnapshot(
    val unlockedLevel: Int,
    val completedLevels: Set<Int>
)

data class CloudProgressSnapshot(
    val zones: Map<String, ZoneProgressSnapshot>,
    val user: User?
)

data class CompleteProgressResult(
    val passed: Boolean,
    val alreadyCompleted: Boolean,
    val zone: String,
    val level: Int,
    val unlockedLevel: Int,
    val coinsEarned: Int,
    val xpEarned: Int,
    val user: User?
)

data class MinigameRecord(
    val gameType: String,
    val bestScore: Int,
    val bestDistance: Int,
    val plays: Int
)

data class MinigameScoreResult(
    val gameType: String,
    val score: Int,
    val distance: Int,
    val isNewHighScore: Boolean
)

data class LeaderboardPlayer(
    val id: String,
    val explorerName: String,
    val level: Int,
    val experience: Int,
    val trophyPoints: Int,
    val wordsLearned: Int,
    val streakDays: Int,
    val rank: Int
)

data class LeaderboardSnapshot(
    val players: List<LeaderboardPlayer>,
    val myRank: Int?,
    val myTrophyPoints: Int?
)

data class BattleQuestion(
    val id: String,
    val wordEn: String,
    val meaningVi: String,
    val phonetic: String?,
    val level: Int,
    val category: String
)

data class QuickMatchResult(
    val matchId: String,
    val result: String,
    val playerName: String,
    val playerScore: Int,
    val opponentName: String,
    val opponentScore: Int,
    val opponentIsBot: Boolean,
    val coinsReward: Int,
    val trophyReward: Int,
    val experienceReward: Int,
    val questions: List<BattleQuestion>,
    val user: User?
)
