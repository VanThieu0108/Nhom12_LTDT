package com.example.englishapp.model

data class User(
    val explorerName: String,
    val level: Int = 1,
    val experience: Int = 0,
    val coins: Int = 150,
    val stamina: Int = 5,
    val streakDays: Int = 0,
    val wordsLearned: Int = 0,
    val perfectScores: Int = 0,
    val rank: Int = 1,
    val trophyPoints: Int = 0,
    val maxStamina: Int = 5,
    val id: String = ""
)
