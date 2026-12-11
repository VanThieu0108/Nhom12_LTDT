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

enum class LeaderboardCategory(
    val key: String,
    val label: String,
    val icon: String,
    val unit: String
) {
    STREAK("streak", "Chuỗi học", "🔥", "Ngày"),
    XP("xp", "Kinh nghiệm", "⚡", "XP"),
    WORDS("words", "Từ vựng", "📚", "Từ")
}

data class LeaderboardPlayer(
    val id: String,
    val explorerName: String,
    val avatarUrl: String? = null,
    val value: Int = 0,
    val rank: Int,
    val level: Int = 1,
    val experience: Int = 0,
    val trophyPoints: Int = 0,
    val wordsLearned: Int = 0,
    val streakDays: Int = 0
)

data class LeaderboardSnapshot(
    val category: LeaderboardCategory,
    val topUsers: List<LeaderboardPlayer>,
    val currentUserRank: LeaderboardPlayer?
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
