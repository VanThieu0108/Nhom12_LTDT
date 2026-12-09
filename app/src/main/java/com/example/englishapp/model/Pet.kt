package com.example.englishapp.model

data class Pet(
    val id: String,
    val name: String,
    val emoji: String,
    val rarity: String,
    val unlocked: Boolean,
    val title: String = name,
    val species: String = "",
    val description: String = "",
    val imageData: String? = null,
    val unlockCost: Int = 50,
    val quantity: Int = if (unlocked) 1 else 0
) {
    val isUnlocked: Boolean get() = unlocked
}

data class ShopEgg(
    val eggType: String,
    val name: String,
    val price: Int,
    val hatchDurationSeconds: Int,
    val dropRates: Map<String, Int>,
    val description: String
)

data class ActiveIncubator(
    val id: String,
    val eggType: String,
    val startTime: String,
    val hatchDurationSeconds: Int,
    val elapsedSeconds: Int,
    val remainingSeconds: Int,
    val readyToHatch: Boolean,
    val syncedAtElapsedRealtimeMs: Long
) {
    fun currentRemainingSeconds(nowElapsedMs: Long): Int {
        val localElapsed = ((nowElapsedMs - syncedAtElapsedRealtimeMs) / 1000L).toInt().coerceAtLeast(0)
        return (remainingSeconds - localElapsed).coerceAtLeast(0)
    }

    fun progressFraction(nowElapsedMs: Long): Float {
        if (hatchDurationSeconds <= 0) return 1f
        val rem = currentRemainingSeconds(nowElapsedMs)
        return ((hatchDurationSeconds - rem).toFloat() / hatchDurationSeconds.toFloat()).coerceIn(0f, 1f)
    }

    fun isReadyNow(nowElapsedMs: Long): Boolean = readyToHatch || currentRemainingSeconds(nowElapsedMs) == 0
}

data class PetStateSnapshot(
    val coins: Int,
    val shopEggs: List<ShopEgg>,
    val activeIncubators: List<ActiveIncubator>,
    val catalog: List<Pet>
)

data class BuyEggResult(
    val eggType: String,
    val eggName: String,
    val coins: Int,
    val activeIncubators: List<ActiveIncubator>
)

data class HatchPetResult(
    val incubatorId: String,
    val eggType: String,
    val coins: Int,
    val newlyUnlocked: Boolean,
    val activeIncubators: List<ActiveIncubator>,
    val pet: Pet
)
